package com.example.myapplication

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.work.WorkInfo
import androidx.work.WorkManager
import com.example.myapplication.notifications.EventReminders
import com.example.myapplication.notifications.ReminderRules
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.flow.first
import java.util.UUID

/**
 * COMP3033 SQA CW2 — Person A (Batch F: Event Reminders)
 * Requirement covered: S13 (Nice-to-have).
 */
@RunWith(AndroidJUnit4::class)
class PersonAReminderUatTest {

    @Test
    fun uat_S13_01_reminderRule_mustScheduleOneHourBeforeBookedEvent() {
        // Requirement S13: "Given a booked event, when it is 1 hour away or the check-out window opens, then I am notified."
        // Expected oracle: a reminder scheduled at startTime - 60 minutes (3,600,000 ms).
        // NOTE (DEF-04): Current ReminderRules.BEFORE_START_MILLIS is 30 minutes (1,800,000 ms).
        // Per SQA rule ("Never change an expected result to match a defective implementation"),
        // this test intentionally asserts the authoritative 1-hour requirement and will FAIL until MDP fixes DEF-04.
        val now = 1_000_000L
        val oneHourMs = 60 * 60 * 1000L
        val event = PersonAUatTestHelpers.futureEvent(
            id = "ev_rem_1h",
            title = "Reminder Boundary Event",
            startOffsetHours = 3L,
            now = now
        )

        val scheduled = ReminderRules.reminders(event, now)
        val expectedOneHourAt = event.startTime - oneHourMs

        assertTrue(
            "S13 requires a reminder 1 hour before start ($expectedOneHourAt), but got: ${scheduled.map { it.atMillis }}",
            scheduled.any { it.atMillis == expectedOneHourAt }
        )
    }

    @Test
    fun uat_S13_03_cancelBooking_cancelsScheduledWorkManagerReminders() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val eventId = "ev_rem_cancel_test_" + UUID.randomUUID().toString()
        val event = PersonAUatTestHelpers.futureEvent(
            id = eventId,
            title = "Cancellable Reminder Event",
            startOffsetHours = 5L
        )

        val manager = WorkManager.getInstance(context)
        EventReminders.schedule(context, event)
        // First prove jobs were created. all{} on an empty list would vacuously
        // pass, and enqueue/cancel operations are asynchronous.
        val scheduled = runBlocking {
            withTimeout(10_000L) { manager.getWorkInfosByTagFlow(eventId).first { it.isNotEmpty() } }
        }
        assertTrue("Fixture must schedule at least one reminder", scheduled.isNotEmpty())
        EventReminders.cancel(context, eventId)
        val statuses = runBlocking {
            withTimeout(10_000L) {
                manager.getWorkInfosByTagFlow(eventId).first { rows ->
                    rows.isNotEmpty() && rows.all { it.state == WorkInfo.State.CANCELLED }
                }
            }
        }
        assertTrue(
            "All reminders for $eventId must be cancelled after booking cancellation",
            statuses.all { it.state == WorkInfo.State.CANCELLED }
        )
    }
}
