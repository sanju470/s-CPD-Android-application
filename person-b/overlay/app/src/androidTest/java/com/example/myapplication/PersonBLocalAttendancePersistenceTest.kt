package com.example.myapplication

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.myapplication.participations.ParticipationManager
import com.google.android.gms.tasks.Task
import com.google.android.gms.tasks.Tasks
import com.google.firebase.FirebaseApp
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import org.junit.After
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.BeforeClass
import org.junit.Test
import org.junit.runner.RunWith
import java.net.InetSocketAddress
import java.net.Socket
import java.util.Date
import java.util.UUID
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * C7 partial integration: real production transactions against a disposable local DB.
 * Run this class in its OWN invocation with -e qaLocalFirestore true and adb reverse.
 * No Firebase login, real users, deployed rules or production database are used.
 */
@RunWith(AndroidJUnit4::class)
class PersonBLocalAttendancePersistenceTest {
    companion object {
        private lateinit var db: FirebaseFirestore

        @JvmStatic @BeforeClass fun connectOnlyToLocalDemo() {
            assumeTrue(
                "Local DB tests require explicit -e qaLocalFirestore true; see local-emulator/README.md",
                InstrumentationRegistry.getArguments().getString("qaLocalFirestore") == "true"
            )
            Socket().use { it.connect(InetSocketAddress("127.0.0.1", 8085), 3000) }
            assertTrue("Use LocalFirestoreTestRunner; see local-emulator/README.md",
                InstrumentationRegistry.getInstrumentation() is LocalFirestoreTestRunner)
            // The opt-in runner configures this before FirebaseInitProvider starts.
            // Never delete/recreate FirebaseApp while background tasks may use it.
            val app = FirebaseApp.getInstance()
            assertEquals("demo-sqa-local", app.options.projectId)
            db = FirebaseFirestore.getInstance(app)
            assertEquals("127.0.0.1:8085", db.firestoreSettings.host)
            assertFalse(db.firestoreSettings.isSslEnabled)
        }
    }

    private val event = "qac7" + UUID.randomUUID().toString().replace("-", "")
    private val refs = mutableListOf<DocumentReference>()
    private val checkIn = 1_796_112_000_000L
    private val checkOut = checkIn + 25 * 60_000L

    private fun <T> await(task: Task<T>): T = Tasks.await(task, 25, TimeUnit.SECONDS)
    private fun row(uid: String, eventId: String = event): DocumentReference =
        db.collection("participations").document(ParticipationManager.participationId(eventId, uid))
            .also { refs.add(it) }

    private fun save(uid: String, start: Long?, end: Long?) {
        val latch = CountDownLatch(1)
        var success = false
        var error: String? = null
        ParticipationManager.saveAttendance(event, uid, start, end) { ok, message ->
            success = ok; error = message; latch.countDown()
        }
        assertTrue("Production save callback timed out", latch.await(30, TimeUnit.SECONDS))
        assertTrue("Production save failed: $error", success)
        assertNull(error)
    }

    @After fun removeOnlyThisTestsRows() {
        for (ref in refs.distinctBy { it.path }) await(ref.delete())
    }

    // LOCAL-PB-C7-01: existing booking survives, exact times round-trip from server.
    @Test fun updateExistingBooking_persistsTimesAndPreservesMetadata() {
        val ref = row("qa-booked")
        val registered = Timestamp(Date(checkIn - 86_400_000L))
        await(ref.set(mapOf("uid" to "qa-booked", "eventId" to event,
            "attended" to false, "registeredAt" to registered, "qaMarker" to "preserve")))
        save("qa-booked", checkIn, checkOut)
        val persisted = await(ref.get(Source.SERVER))
        assertEquals(true, persisted.getBoolean("attended"))
        assertEquals(checkIn, persisted.getTimestamp("checkIn")!!.toDate().time)
        assertEquals(checkOut, persisted.getTimestamp("checkOut")!!.toDate().time)
        assertEquals(registered, persisted.getTimestamp("registeredAt"))
        assertEquals("preserve", persisted.getString("qaMarker"))
        assertEquals("qa-booked", persisted.getString("uid"))
        assertEquals(event, persisted.getString("eventId"))
    }

    // LOCAL-PB-C7-02: adding attendance for a non-booked local person creates a row.
    @Test fun newParticipant_createsIdentifiedAttendanceWithServerTimestamp() {
        val ref = row("qa-walkin")
        assertFalse(await(ref.get(Source.SERVER)).exists())
        save("qa-walkin", checkIn, checkOut)
        val persisted = await(ref.get(Source.SERVER))
        assertEquals("qa-walkin", persisted.getString("uid"))
        assertEquals(event, persisted.getString("eventId"))
        assertEquals(true, persisted.getBoolean("attended"))
        assertNotNull(persisted.getTimestamp("registeredAt"))
        assertEquals(checkOut, persisted.getTimestamp("checkOut")!!.toDate().time)
    }

    // LOCAL-PB-C7-03: blank edit deletes the stale field instead of retaining it.
    @Test fun clearingCheckout_removesPreviouslyStoredTimestamp() {
        val ref = row("qa-clear")
        save("qa-clear", checkIn, checkOut)
        save("qa-clear", checkIn, null)
        val persisted = await(ref.get(Source.SERVER))
        assertFalse(persisted.contains("checkOut"))
        assertEquals(checkIn, persisted.getTimestamp("checkIn")!!.toDate().time)
        assertEquals(true, persisted.getBoolean("attended"))
    }

    // LOCAL-PB-C7-04: repeated edits target the same document; reload via production reader.
    @Test fun repeatedSave_hasOneRowAndReaderReturnsLatestCheckout() {
        row("qa-repeat")
        save("qa-repeat", checkIn, checkOut)
        val revised = checkOut + 5 * 60_000L
        save("qa-repeat", checkIn, revised)
        assertEquals(1, await(db.collection("participations")
            .whereEqualTo("eventId", event).get(Source.SERVER)).size())
        val latch = CountDownLatch(1)
        var loadedCheckout: Long? = null
        var count = -1
        var error: String? = "callback not received"
        ParticipationManager.getParticipationsForEvents(listOf(event)) { people, message ->
            count = people.size; loadedCheckout = people.singleOrNull()?.checkOut?.time
            error = message; latch.countDown()
        }
        assertTrue(latch.await(30, TimeUnit.SECONDS))
        assertNull(error)
        assertEquals(1, count)
        assertEquals(revised, loadedCheckout)
    }

    // LOCAL-PB-C6-01: production count query excludes no-shows and another event.
    @Test fun attendedCount_excludesOtherEventsAndUnattendedBookings() {
        save("qa-count-yes", checkIn, checkOut)
        row("qa-count-yes")
        await(row("qa-count-no").set(mapOf("uid" to "qa-count-no", "eventId" to event, "attended" to false)))
        await(row("qa-other", event + "other").set(mapOf("uid" to "qa-other", "eventId" to event + "other", "attended" to true)))
        val latch = CountDownLatch(1)
        var count = -1
        var error: String? = "callback not received"
        ParticipationManager.countAttended(event) { value, message ->
            count = value; error = message; latch.countDown()
        }
        assertTrue(latch.await(30, TimeUnit.SECONDS))
        assertNull(error)
        assertEquals(1, count)
    }
}
