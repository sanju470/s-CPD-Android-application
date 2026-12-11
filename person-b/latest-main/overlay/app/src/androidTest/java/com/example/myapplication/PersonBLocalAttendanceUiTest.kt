package com.example.myapplication

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.example.myapplication.events.properties.Event
import com.example.myapplication.events.properties.EventStatus
import com.example.myapplication.events.ParticipationManager
import com.example.myapplication.ui.events.club.EventPeoplePageFirebase
import com.example.myapplication.ui.theme.MyApplicationTheme
import com.google.android.gms.tasks.Task
import com.google.android.gms.tasks.Tasks
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.BeforeClass
import org.junit.Rule
import org.junit.Test
import java.util.Calendar
import java.util.Date
import java.util.UUID
import java.util.concurrent.TimeUnit

/** Real Firebase-connected page + production validation + local database, without login. */
class PersonBLocalAttendanceUiTest {
    companion object {
        @JvmStatic @BeforeClass fun connectOnlyToLocalDemo() =
            PersonBLocalAttendancePersistenceTest.connectOnlyToLocalDemo()
    }
    @get:Rule val compose = createComposeRule()
    private val suffix = UUID.randomUUID().toString().replace("-", "")
    private val uid = "qaui$suffix"
    private val eventId = "qauievent$suffix"
    private val clubId = "qauiclub$suffix"
    private val db get() = FirebaseFirestore.getInstance()
    private val row get() = db.collection("participants")
        .document(ParticipationManager.participationId(eventId, uid))
    private val user get() = db.collection("users").document(uid)
    private val checkIn = Calendar.getInstance().apply {
        clear(); set(2026, Calendar.DECEMBER, 1, 10, 0, 0)
    }.timeInMillis
    private fun <T> await(task: Task<T>): T = Tasks.await(task, 25, TimeUnit.SECONDS)

    @Before fun seedOnlyLocalDocuments() {
        await(user.set(mapOf("name" to "QA Local Student", "student_id" to "QA123", "course" to "qa-course")))
        await(row.set(mapOf("uid" to uid, "eventId" to eventId,
            "attended" to true, "checkIn" to Timestamp(Date(checkIn)))))
    }
    @After fun removeOnlyLocalFixtures() { await(row.delete()); await(user.delete()) }

    private fun openEditor(checkout: String) {
        val event = Event(id = eventId, clubId = clubId, title = "QA local event", status = EventStatus.APPROVED)
        compose.setContent {
            MyApplicationTheme { EventPeoplePageFirebase(event, clubId) }
        }
        compose.waitUntil(25_000) {
            compose.onAllNodesWithText("Participants (1)").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Participants (1)").performClick()
        compose.onNodeWithText("Edit").performClick()
        compose.onNode(hasSetTextAction() and hasText("Check out"))
            .performTextReplacement(checkout)
        compose.onNodeWithText("Save").performClick()
    }

    // LOCAL-PB-C7-05: actual page -> parser -> transaction -> refresh, without fake callbacks.
    @Test fun validCheckout_persistsAndReloadsOnConnectedPage() {
        openEditor("2026-12-01 10:25")
        compose.waitUntil(25_000) {
            compose.onAllNodesWithText("01/12/26 10:25").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("01/12/26 10:25").assertIsDisplayed()
        compose.onNodeWithText("Save").assertDoesNotExist()
        val saved = await(row.get(Source.SERVER))
        assertEquals(checkIn + 25 * 60_000L, saved.getTimestamp("checkOut")!!.toDate().time)
        assertEquals(true, saved.getBoolean("attended"))
    }

    // LOCAL-PB-C7-06: validation in the real connected wrapper must stop invalid writes.
    @Test fun invalidCheckout_keepsEditorAndDoesNotWriteTimestamp() {
        openEditor("not-a-date")
        compose.onNodeWithText("Check out must look like 2026-10-24 10:30").assertIsDisplayed()
        compose.onNodeWithText("Save").assertIsDisplayed()
        assertFalse(await(row.get(Source.SERVER)).contains("checkOut"))
    }

    // LOCAL-PB-C7-07: a checkout before check-in is rejected by real validation.
    @Test fun checkoutBeforeCheckin_keepsEditorAndStoredCheckin() {
        openEditor("2026-12-01 09:59")
        compose.onNodeWithText("Check out can not be before check in").assertIsDisplayed()
        compose.onNodeWithText("Save").assertIsDisplayed()
        val saved = await(row.get(Source.SERVER))
        assertFalse(saved.contains("checkOut"))
        assertEquals(checkIn, saved.getTimestamp("checkIn")!!.toDate().time)
    }
}
