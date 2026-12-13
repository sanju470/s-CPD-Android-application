package com.example.myapplication

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.work.WorkInfo
import androidx.work.WorkManager
import com.example.myapplication.notifications.EventReminders
import com.example.myapplication.notifications.properties.ReminderRules
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * COMP3033 SQA CW2 - Person A: S13 reminders (Nice-to-have) (Rev 3, 10 Dec 2026).
 *
 * Evidence level: component. Reminders are background WorkManager jobs, so there is no screen to drive.
 *  - S13-01: the reminder times come from ReminderRules.reminders (used by EventReminders.schedule).
 *    The story says 1 hour before; the code uses 30 minutes, so this test is expected to FAIL.
 *    Do not change the expected value to 30 minutes.
 *  - S13-02: there is no check-out window in the app yet (Check In is Coming Soon): NOT IMPLEMENTED.
 *  - S13-03: schedules real WorkManager jobs for a fake event, cancels them as a booking cancel does,
 *    and checks every job for that event is cancelled.
 */
@RunWith(AndroidJUnit4::class)
class PersonAReminderUatTest {

    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val eventId = "sqa_reminder_test_event"

    @After
    fun tearDown() {
        WorkManager.getInstance(context).cancelAllWorkByTag(eventId)
    }

    private fun waitForWork(workManager: WorkManager, done: (List<WorkInfo>) -> Boolean): List<WorkInfo> {
        var infos: List<WorkInfo> = workManager.getWorkInfosByTag(eventId).get()
        var waited = 0
        while (!done(infos) && waited < 10_000) {
            Thread.sleep(200)
            waited += 200
            infos = workManager.getWorkInfosByTag(eventId).get()
        }
        return infos
    }

    // UAT-S13-01: a booked event gets a reminder 1 hour before it starts
    @Test
    fun uat_S13_01_reminderScheduledOneHourBeforeStart() {
        val now = System.currentTimeMillis()
        val event = PersonAUatTestHelpers.futureEvent(id = eventId, startOffsetHours = 24L, now = now)
        val expectedAt = event.startTime - 60 * PersonAUatTestHelpers.MINUTE_MS

        val reminderTimes = ReminderRules.reminders(event, now).map { reminder -> reminder.atMillis }

        assertTrue(
            "S13 requires a reminder 1 hour (60 min) before start. Scheduled minutes before start: " +
                reminderTimes.map { at -> (event.startTime - at) / PersonAUatTestHelpers.MINUTE_MS },
            reminderTimes.contains(expectedAt)
        )
    }

    // UAT-S13-02: a notification is sent when the check-out window opens
    @Test
    fun uat_S13_02_notificationWhenCheckoutOpens() {
        PersonAUatTestHelpers.notImplemented(
            "no check-out window exists to trigger it (attendance pages are Coming Soon; owned by Person B)"
        )
    }

    // UAT-S13-03: cancelling a booking cancels its scheduled reminders
    @Test
    fun uat_S13_03_cancelBooking_cancelsScheduledReminders() {
        val workManager = WorkManager.getInstance(context)
        val event = PersonAUatTestHelpers.futureEvent(id = eventId, startOffsetHours = 24L)

        EventReminders.schedule(context, event)
        // WorkManager stores jobs in the background: wait up to 10 s for both reminders (30 min before, start)
        val scheduled = waitForWork(workManager) { infos ->
            infos.count { info -> info.state == WorkInfo.State.ENQUEUED } >= 2
        }.filter { info -> info.state == WorkInfo.State.ENQUEUED }
        assertTrue("Pre-condition: reminders were scheduled, found ${scheduled.size}", scheduled.size >= 2)

        // What EventDetailsPageFirebase does after a successful cancel
        EventReminders.cancel(context, eventId)

        val ids = scheduled.map { info -> info.id }
        var states = ids.map { id -> workManager.getWorkInfoById(id).get()?.state }
        var waited = 0
        while (states.any { state -> state != WorkInfo.State.CANCELLED } && waited < 10_000) {
            Thread.sleep(200)
            waited += 200
            states = ids.map { id -> workManager.getWorkInfoById(id).get()?.state }
        }
        assertTrue(
            "Every reminder for the event must be cancelled, states: $states",
            states.all { state -> state == WorkInfo.State.CANCELLED }
        )
    }
}
