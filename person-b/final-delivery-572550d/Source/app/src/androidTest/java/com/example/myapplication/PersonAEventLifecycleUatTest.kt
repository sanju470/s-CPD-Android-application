package com.example.myapplication

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.myapplication.events.properties.FileKind
import com.example.myapplication.events.properties.FileUpload
import com.example.myapplication.events.properties.Event
import com.example.myapplication.events.properties.EventField
import com.example.myapplication.events.properties.EventSession
import com.example.myapplication.events.properties.EventStatus
import com.example.myapplication.events.properties.NewEvent
import com.example.myapplication.ui.events.club.ClubEventReadOnlyPage
import com.example.myapplication.ui.events.club.DraftPage
import com.example.myapplication.ui.events.club.CreateEventPage
import com.example.myapplication.ui.events.club.CreateEventViewModel
import com.example.myapplication.ui.theme.MyApplicationTheme
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * COMP3033 SQA CW2 - Person A: C1 create/validate, C2 status, C3 cancel, C10 edit rules (Rev 3, 10 Dec 2026).
 *
 * Evidence levels:
 *  - C1 / C10-01: the real CreateEventViewModel and CreateEventPage; the save call to Firestore is replaced
 *    by a fake that records what would be saved. The form is filled through the view model (the date and
 *    dropdown pickers are dialogs), then Submit / Resubmit is tapped on screen and the result read from screen.
 *  - C2 / C3-01 / C10-02: the real committee pages with fake events; Resubmit / Cancel callbacks stand in
 *    for EventManager.resubmit / cancelEvent (static evidence: they set PENDING / CANCELLED).
 *  - C3-02: booked students are not notified by EventManager.cancelEvent (DEF-02): NOT IMPLEMENTED.
 *  - Persistence in Firestore is NOT verified here.
 */
@RunWith(AndroidJUnit4::class)
class PersonAEventLifecycleUatTest {

    @get:Rule
    val rule = createComposeRule()

    private val hour = PersonAUatTestHelpers.HOUR_MS
    private val epfFile = FileUpload(FileKind.EPF, "EPF_Robotics.pdf", "application/pdf", "")

    // What the fake save call received
    private var savedEvent: NewEvent? = null
    private var savedStatus: EventStatus? = null
    private var saveCalls = 0

    private fun newViewModel(): CreateEventViewModel {
        val viewModel = CreateEventViewModel { _, event, _, _ ->
            saveCalls += 1
            savedEvent = event
            "ev_created"
        }
        viewModel.dispatcher = Dispatchers.Unconfined
        viewModel.saveChangesCall = { _, _, event, _, _, status ->
            saveCalls += 1
            savedEvent = event
            savedStatus = status
            "ev_updated"
        }
        return viewModel
    }

    private fun fillValidForm(viewModel: CreateEventViewModel, start: Long, end: Long) {
        viewModel.onFieldChange(EventField.TITLE, "Robotics Workshop")
        viewModel.onFieldChange(EventField.VENUE, "Block F Hall")
        viewModel.onFieldChange(EventField.TARGET_PARTICIPANTS, "40")
        viewModel.onFieldChange(EventField.CAPACITY, "50")
        viewModel.onFieldChange(EventField.POINTS, "5")
        viewModel.onFieldChange(EventField.CATEGORY, "Academic")
        viewModel.onFieldChange(EventField.ACTIVITY_TYPE, "Workshop")
        viewModel.addSessions(listOf(EventSession(start, end)))
    }

    private fun showForm(viewModel: CreateEventViewModel, status: EventStatus? = null) {
        rule.setContent {
            MyApplicationTheme {
                CreateEventPage(
                    state = viewModel.ui,
                    onChange = { field, value -> viewModel.onFieldChange(field, value) },
                    onSubmit = { viewModel.submit("club_css") },
                    status = status
                )
            }
        }
    }

    private fun exists(text: String) =
        rule.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()

    private fun existsContaining(text: String) =
        rule.onAllNodes(hasText(text, substring = true)).fetchSemanticsNodes().isNotEmpty()

    // ---------- C1: create and submit an event ----------

    // UAT-C1-01: a complete, valid form is submitted and reported as Pending approval
    @Test
    fun uat_C1_01_validSubmission_isSentAndShowsPendingApproval() {
        val viewModel = newViewModel()
        val start = System.currentTimeMillis() + 48 * hour
        fillValidForm(viewModel, start, start + 2 * hour)
        viewModel.setEpf(epfFile)
        showForm(viewModel)

        rule.onNodeWithText("Submit").performScrollTo().performClick()

        rule.onNodeWithText("Submitted for approval. Status: Pending approval.").performScrollTo().assertIsDisplayed()
        assertEquals(1, saveCalls)
        assertEquals("Robotics Workshop", savedEvent?.title)
        assertEquals(50, savedEvent?.capacity)
    }

    // UAT-C1-02: empty required fields are highlighted with messages and nothing is sent
    @Test
    fun uat_C1_02_missingRequiredFields_showFieldErrorsAndNothingSent() {
        val viewModel = newViewModel()
        showForm(viewModel)

        rule.onNodeWithText("Submit").performScrollTo().performClick()

        assertTrue("Title error", exists("Title is required"))
        assertTrue("Venue error", exists("Venue is required"))
        assertTrue("Date error", exists("Add at least one date"))
        assertTrue("Target participants error", exists("Target participants must be at least 1"))
        assertTrue("Category error", exists("Pick a category"))
        assertTrue("Activity type error", exists("Pick an activity type"))
        assertTrue("EPF error", exists("Upload the EPF"))
        assertEquals(0, saveCalls)
        assertFalse(exists("Submitted for approval. Status: Pending approval."))
    }

    // UAT-C1-03: an end time before the start time is rejected and nothing is sent
    @Test
    fun uat_C1_03_endBeforeStart_isRejectedAndNothingSent() {
        val viewModel = newViewModel()
        val start = System.currentTimeMillis() + 48 * hour
        fillValidForm(viewModel, start, start - hour)
        viewModel.setEpf(epfFile)
        showForm(viewModel)

        rule.onNodeWithText("Submit").performScrollTo().performClick()

        assertTrue(
            "End-before-start error expected",
            existsContaining("end time must be after") || existsContaining("End time must be after")
        )
        assertEquals(0, saveCalls)
    }

    // UAT-C1-03b (boundary): an end time equal to the start time is rejected
    @Test
    fun uat_C1_03b_endEqualsStart_isRejectedAndNothingSent() {
        val viewModel = newViewModel()
        val start = System.currentTimeMillis() + 48 * hour
        fillValidForm(viewModel, start, start)
        viewModel.setEpf(epfFile)
        showForm(viewModel)

        rule.onNodeWithText("Submit").performScrollTo().performClick()

        assertTrue(
            "End-equals-start error expected",
            existsContaining("end time must be after") || existsContaining("End time must be after")
        )
        assertEquals(0, saveCalls)
    }

    // UAT-C1-04: a form with no EPF is not sent
    @Test
    fun uat_C1_04_missingEpf_blocksSubmission() {
        val viewModel = newViewModel()
        val start = System.currentTimeMillis() + 48 * hour
        fillValidForm(viewModel, start, start + 2 * hour)
        showForm(viewModel)

        rule.onNodeWithText("Submit").performScrollTo().performClick()

        assertTrue(exists("Upload the EPF"))
        assertEquals(0, saveCalls)
    }

    // UAT-C1-05 (boundary, derived from EventRules.MAX_CAPACITY = 1000): 1001 is rejected
    @Test
    fun uat_C1_05_capacityAboveMaximum_isRejected() {
        val viewModel = newViewModel()
        val start = System.currentTimeMillis() + 48 * hour
        fillValidForm(viewModel, start, start + 2 * hour)
        viewModel.onFieldChange(EventField.CAPACITY, "1001")
        viewModel.setEpf(epfFile)
        showForm(viewModel)

        rule.onNodeWithText("Submit").performScrollTo().performClick()

        assertTrue(existsContaining("Maximum sign up must be between 1 and 1000"))
        assertEquals(0, saveCalls)
    }

    // ---------- C2: status, rejection reason, resubmit ----------

    // UAT-C2-01: the committee sees each event under its status
    @Test
    fun uat_C2_01_eventsGroupedByStatus() {
        val now = System.currentTimeMillis()
        val events = listOf(
            PersonAUatTestHelpers.futureEvent(id = "d1", title = "Draft Meetup", status = EventStatus.DRAFT, now = now),
            PersonAUatTestHelpers.futureEvent(id = "p1", title = "Pending Hackathon", status = EventStatus.PENDING, now = now),
            PersonAUatTestHelpers.futureEvent(id = "a1", title = "Approved Robotics", status = EventStatus.APPROVED, now = now),
            PersonAUatTestHelpers.futureEvent(id = "r1", title = "Rejected Gala", status = EventStatus.REJECTED, now = now)
        )
        rule.setContent {
            MyApplicationTheme { DraftPage(events = events, posters = emptyMap()) }
        }

        for (heading in listOf("Drafts", "Pending Approval", "Approved", "Denied")) {
            assertTrue("Row heading $heading", exists(heading))
        }
        for (title in listOf("Draft Meetup", "Pending Hackathon", "Approved Robotics", "Rejected Gala")) {
            assertTrue("Event $title listed", exists(title))
        }
        // Every row has an event, so no row shows its empty message
        assertFalse(exists("No drafts yet"))
        assertFalse(exists("No events waiting for approval"))
        assertFalse(exists("No approved events yet"))
        assertFalse(exists("No denied events"))
    }

    // UAT-C2-01b: with only an approved event, the other rows are empty (event is in the right row)
    @Test
    fun uat_C2_01b_onlyApprovedEvent_otherRowsEmpty() {
        val events = listOf(PersonAUatTestHelpers.futureEvent(id = "a1", title = "Approved Robotics", status = EventStatus.APPROVED))
        rule.setContent {
            MyApplicationTheme { DraftPage(events = events, posters = emptyMap()) }
        }
        assertTrue(exists("Approved Robotics"))
        assertTrue(exists("No drafts yet"))
        assertTrue(exists("No events waiting for approval"))
        assertTrue(exists("No denied events"))
        assertFalse(exists("No approved events yet"))
    }

    private fun showClubEvent(event: Event, onResubmit: () -> Unit = {}, onCancel: () -> Unit = {}) {
        rule.setContent {
            MyApplicationTheme {
                ClubEventReadOnlyPage(
                    event = event,
                    posters = emptyList(),
                    files = listOf(epfFile),
                    club = PersonAUatTestHelpers.sampleClubs["club_css"],
                    actualParticipants = 0,
                    onResubmit = onResubmit,
                    onCancelEvent = onCancel
                )
            }
        }
    }

    // UAT-C2-02: a rejected event shows its status, the admin's reason and a way to resubmit
    @Test
    fun uat_C2_02_rejectedEvent_showsReasonAndResubmit() {
        val event = PersonAUatTestHelpers.futureEvent(
            id = "r1", title = "Rejected Gala", status = EventStatus.REJECTED,
            rejectionReason = "Venue is not available on this date"
        )
        showClubEvent(event)

        rule.onNodeWithText("Denied").assertIsDisplayed()
        rule.onNodeWithText("Venue is not available on this date").performScrollTo().assertIsDisplayed()
        rule.onNodeWithText("Resubmit").performScrollTo().assertIsDisplayed()
    }

    // UAT-C2-03: tapping Resubmit sends the event back for approval
    @Test
    fun uat_C2_03_resubmit_sendsEventBackForApproval() {
        var resubmitted = 0
        val event = PersonAUatTestHelpers.futureEvent(
            id = "r1", title = "Rejected Gala", status = EventStatus.REJECTED,
            rejectionReason = "Venue is not available on this date"
        )
        showClubEvent(event, onResubmit = { resubmitted += 1 })

        rule.onNodeWithText("Resubmit").performScrollTo().performClick()

        assertEquals(1, resubmitted)
    }

    // UAT-C2-03b: a pending event cannot be resubmitted (only a rejected one)
    @Test
    fun uat_C2_03b_pendingEvent_hasNoResubmit() {
        showClubEvent(PersonAUatTestHelpers.futureEvent(id = "p1", status = EventStatus.PENDING))
        rule.onNodeWithText("Pending approval").assertIsDisplayed()
        rule.onNodeWithText("Resubmit").assertDoesNotExist()
    }

    // ---------- C3: cancel an approved event ----------

    // UAT-C3-01: confirming the cancellation cancels the event; "Keep event" does not
    @Test
    fun uat_C3_01_cancelApprovedEvent_needsConfirmationThenCancels() {
        var cancelled = 0
        showClubEvent(
            PersonAUatTestHelpers.futureEvent(id = "a1", title = "Approved Robotics", status = EventStatus.APPROVED),
            onCancel = { cancelled += 1 }
        )

        // First try: dismiss with "Keep event"
        rule.onNodeWithText("Cancel event").performScrollTo().performClick()
        rule.onNodeWithText("Cancel this event?").assertIsDisplayed()
        rule.onNodeWithText("Keep event").performClick()
        assertEquals(0, cancelled)

        // Second try: confirm inside the dialog
        rule.onNodeWithText("Cancel event").performScrollTo().performClick()
        rule.onNode(hasText("Cancel event") and hasAnyAncestor(isDialog())).performClick()
        assertEquals(1, cancelled)
    }

    // UAT-C3-01b: a cancelled event shows "Cancelled" and cannot be cancelled again
    @Test
    fun uat_C3_01b_cancelledEvent_showsCancelled() {
        showClubEvent(PersonAUatTestHelpers.futureEvent(id = "c1", status = EventStatus.CANCELLED))
        rule.onNodeWithText("Cancelled").assertIsDisplayed()
        rule.onNodeWithText("Cancel event").assertDoesNotExist()
    }

    // UAT-C3-02: every booked student is notified of the cancellation
    @Test
    fun uat_C3_02_cancellation_notifiesEveryBookedStudent() {
        PersonAUatTestHelpers.notImplemented(
            "EventManager.cancelEvent only sets status CANCELLED; no notification is sent to booked students (DEF-02)"
        )
    }

    // ---------- C10: edit rules ----------

    // UAT-C10-01: editing a pending event saves it and it stays Pending
    @Test
    fun uat_C10_01_editPendingEvent_staysPending() {
        val viewModel = newViewModel()
        val pending = PersonAUatTestHelpers.futureEvent(id = "p1", title = "Pending Hackathon", status = EventStatus.PENDING)
        viewModel.loadEvent(pending, emptyList(), listOf(epfFile))
        viewModel.onFieldChange(EventField.TITLE, "Pending Hackathon 2.0")
        showForm(viewModel, status = EventStatus.PENDING)

        // For a pending event the save button reads "Resubmit" (see observation OBS-05)
        rule.onNodeWithText("Resubmit").performScrollTo().performClick()

        assertEquals(1, saveCalls)
        assertEquals(EventStatus.PENDING, savedStatus)
        assertEquals("Pending Hackathon 2.0", savedEvent?.title)
    }

    // UAT-C10-02: an approved event has no Edit button (it can only be cancelled)
    @Test
    fun uat_C10_02_approvedEvent_hasNoEdit() {
        showClubEvent(PersonAUatTestHelpers.futureEvent(id = "a1", status = EventStatus.APPROVED))
        rule.onNodeWithText("Approved").assertIsDisplayed()
        rule.onNodeWithText("Edit").assertDoesNotExist()
        rule.onNodeWithText("Cancel event").performScrollTo().assertIsDisplayed()
    }

    // UAT-C10-02b: control case - a pending event does show Edit
    @Test
    fun uat_C10_02b_pendingEvent_hasEdit() {
        showClubEvent(PersonAUatTestHelpers.futureEvent(id = "p1", status = EventStatus.PENDING))
        rule.onNodeWithText("Edit").performScrollTo().assertIsDisplayed()
    }

    // UAT-C10-03: the server refuses an update to an approved event
    @Test
    fun uat_C10_03_serverRejectsUpdateToApprovedEvent() {
        PersonAUatTestHelpers.blocked(
            "needs a committee test account and an approved test event; no Firestore rules are in the repo to confirm server enforcement"
        )
    }
}
