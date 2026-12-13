package com.example.myapplication

import androidx.test.platform.app.InstrumentationRegistry
import com.example.myapplication.events.properties.Event
import com.example.myapplication.events.properties.EventSession
import com.example.myapplication.events.properties.EventStatus
import com.example.myapplication.clubs.properties.Club
import org.junit.Assume.assumeTrue
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * COMP3033 SQA CW2 - Person A shared test helpers (Rev 3, 10 Dec 2026).
 *
 * Fixtures are fake, in-memory data. Tests that use them verify the UI only (no Firestore, no login).
 * Live tests read credentials from instrumentation arguments, never from this file:
 *   -Pandroid.testInstrumentationRunnerArguments.studentEmail=...
 *   -Pandroid.testInstrumentationRunnerArguments.studentPassword=...
 *   -Pandroid.testInstrumentationRunnerArguments.committeeEmail=...
 *   -Pandroid.testInstrumentationRunnerArguments.committeePassword=...
 *
 * Skipped tests use a reason starting with "BLOCKED:" (cannot run here) or
 * "NOT IMPLEMENTED:" (the app has no such feature; reported as Failed with source evidence).
 */
object PersonAUatTestHelpers {

    const val HOUR_MS = 60 * 60 * 1000L
    const val MINUTE_MS = 60 * 1000L

    val sampleClubs: Map<String, Club> = mapOf(
        "club_css" to Club(id = "club_css", name = "Computer Science Society", category = "Academic"),
        "club_music" to Club(id = "club_music", name = "Music Society", category = "Art and Wellness")
    )

    fun futureEvent(
        id: String = "ev_001",
        clubId: String = "club_css",
        title: String = "Robotics Workshop",
        venue: String = "Block F Hall",
        description: String = "Hands-on robotics workshop for UNM students.",
        status: EventStatus = EventStatus.APPROVED,
        capacity: Int = 20,
        bookedCount: Int = 5,
        pointsRequested: Int = 5,
        startOffsetHours: Long = 24L,
        durationHours: Long = 2L,
        rejectionReason: String? = null,
        now: Long = System.currentTimeMillis()
    ): Event {
        val start = now + startOffsetHours * HOUR_MS
        val end = start + durationHours * HOUR_MS
        return Event(
            id = id,
            clubId = clubId,
            title = title,
            startTime = start,
            endTime = end,
            sessions = listOf(EventSession(start, end)),
            venue = venue,
            pointsRequested = pointsRequested,
            description = description,
            targetParticipants = 10,
            capacity = capacity,
            bookedCount = bookedCount,
            category = "Academic",
            activityType = "Workshop",
            status = status,
            rejectionReason = rejectionReason
        )
    }

    /** Reads an instrumentation argument, or null if it was not passed. */
    fun arg(name: String): String? {
        val value = InstrumentationRegistry.getArguments().getString(name)
        if (value == null || value.isBlank()) {
            return null
        }
        return value
    }

    /** Skips the test as BLOCKED unless every named argument was passed. */
    fun requireArgs(vararg names: String) {
        for (name in names) {
            assumeTrue("BLOCKED: no '$name' instrumentation argument (approved test account not supplied)", arg(name) != null)
        }
    }

    fun blocked(reason: String) {
        assumeTrue("BLOCKED: $reason", false)
    }

    fun notImplemented(reason: String) {
        assumeTrue("NOT IMPLEMENTED: $reason", false)
    }

    /** Waits for a callback-style call. Returns the (success, message) pair it reported. */
    fun awaitResult(timeoutSeconds: Long = 30, call: ((Boolean, String?) -> Unit) -> Unit): Pair<Boolean, String?> {
        val latch = CountDownLatch(1)
        var outcome: Pair<Boolean, String?> = Pair(false, "timed out")
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            call { success, message ->
                outcome = Pair(success, message)
                latch.countDown()
            }
        }
        val finished = latch.await(timeoutSeconds, TimeUnit.SECONDS)
        org.junit.Assert.assertTrue("Timed out after ${timeoutSeconds}s waiting for the result", finished)
        return outcome
    }
}
