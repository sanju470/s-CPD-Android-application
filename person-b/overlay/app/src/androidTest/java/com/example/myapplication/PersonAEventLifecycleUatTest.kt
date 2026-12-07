package com.example.myapplication

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.myapplication.events.EventRules
import com.example.myapplication.events.properties.EventField
import com.example.myapplication.events.properties.EventSession
import com.example.myapplication.events.properties.EventStatus
import com.example.myapplication.ui.events.ClubEventReadOnlyPage
import com.example.myapplication.ui.events.ClubEventsPage
import com.example.myapplication.ui.events.CreateEventPage
import com.example.myapplication.ui.events.component.CreateEventViewModel
import com.example.myapplication.ui.theme.MyApplicationTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * COMP3033 SQA CW2 — Person A (Batch D: Committee Event Lifecycle)
 * Requirements covered: C1, C2, C3 (UI confirmation), C10 (Provisional).
 *
 * Note (DEF-02): C3 booked-student cancellation notifications (UAT-C3-02) are missing from
 * EventManager.cancelEvent and are documented in 06-person-a-failure-reports.md.
 */
@RunWith(AndroidJUnit4::class)
class PersonAEventLifecycleUatTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun populateValidViewModel(vm: CreateEventViewModel, includeEpf: Boolean = true) {
        val now = System.currentTimeMillis()
        val start = now + 48 * PersonAUatTestHelpers.HOUR_MS
        val end = start + 2 * PersonAUatTestHelpers.HOUR_MS
        vm.onFieldChange(EventField.TITLE, "AI Safety Seminar")
        vm.onFieldChange(EventField.DESCRIPTION, "Guest seminar on AI safety.")
        vm.onFieldChange(EventField.VENUE, "TCR 1")
        vm.addSessions(listOf(EventSession(start, end)))
        vm.onFieldChange(EventField.CAPACITY, "50")
        vm.onFieldChange(EventField.POINTS, "4")
        vm.onFieldChange(EventField.MEMBER_PRICE, "0")
        vm.onFieldChange(EventField.NON_MEMBER_PRICE, "5")
        vm.onFieldChange(EventField.TARGET_PARTICIPANTS, "30")
        vm.onFieldChange(EventField.CATEGORY, "Technology")
        vm.onFieldChange(EventField.ACTIVITY_TYPE, "Seminar")
        if (includeEpf) {
            vm.setEpf(PersonAUatTestHelpers.sampleEpf())
        }
    }

    @Test
    fun uat_C1_01_validSubmission_showsPendingApprovalStatus() {
        var submittedTitle: String? = null
        val vm = CreateEventViewModel { _, event, _, _, onResult ->
            submittedTitle = event.title
            onResult(true, "ev_new_001")
        }
        populateValidViewModel(vm, includeEpf = true)

        composeTestRule.setContent {
            MyApplicationTheme {
                CreateEventPage(
                    state = vm.ui,
                    onChange = vm::onFieldChange,
                    onSubmit = { vm.submit("club_css") }
                )
            }
        }

        composeTestRule.onNodeWithText("Submit").performScrollTo().performClick()

        composeTestRule.onNodeWithText("Submitted for approval. Status: Pending approval.")
            .performScrollTo()
            .assertIsDisplayed()
        assertEquals("AI Safety Seminar", submittedTitle)
    }

    @Test
    fun uat_C1_02_missingRequiredFields_highlightsErrorsAndBlocksSubmit() {
        var submitCalled = false
        val vm = CreateEventViewModel { _, _, _, _, onResult ->
            submitCalled = true
            onResult(true, "should_not_create")
        }

        composeTestRule.setContent {
            MyApplicationTheme {
                CreateEventPage(
                    state = vm.ui,
                    onChange = vm::onFieldChange,
                    onSubmit = { vm.submit("club_css") }
                )
            }
        }

        composeTestRule.onNodeWithText("Submit").performScrollTo().performClick()

        composeTestRule.onNodeWithText("Title is required").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Venue is required").performScrollTo().assertIsDisplayed()
        assertFalse("Submission must be blocked when required fields are missing", submitCalled)
    }

    @Test
    fun uat_C1_03_endTimeBeforeStartTime_showsErrorAndBlocksSubmit() {
        var submitCalled = false
        val vm = CreateEventViewModel { _, _, _, _, onResult ->
            submitCalled = true
            onResult(true, "should_not_create")
        }
        populateValidViewModel(vm, includeEpf = true)
        val now = System.currentTimeMillis()
        // Replace valid session with an inverted session (endTime < startTime)
        vm.removeSession(0)
        vm.addSessions(listOf(EventSession(startTime = now + 48 * PersonAUatTestHelpers.HOUR_MS, endTime = now + 47 * PersonAUatTestHelpers.HOUR_MS)))

        composeTestRule.setContent {
            MyApplicationTheme {
                CreateEventPage(
                    state = vm.ui,
                    onChange = vm::onFieldChange,
                    onSubmit = { vm.submit("club_css") }
                )
            }
        }

        composeTestRule.onNodeWithText("Submit").performScrollTo().performClick()

        composeTestRule.onNodeWithText("End time must be after the start time")
            .performScrollTo()
            .assertIsDisplayed()
        assertFalse("Submission must be blocked when end time is before start time", submitCalled)
    }

    @Test
    fun uat_C1_04_missingEpf_showsErrorAndBlocksSubmit() {
        var submitCalled = false
        val vm = CreateEventViewModel { _, _, _, _, onResult ->
            submitCalled = true
            onResult(true, "should_not_create")
        }
        populateValidViewModel(vm, includeEpf = false)

        composeTestRule.setContent {
            MyApplicationTheme {
                CreateEventPage(
                    state = vm.ui,
                    onChange = vm::onFieldChange,
                    onSubmit = { vm.submit("club_css") }
                )
            }
        }

        composeTestRule.onNodeWithText("Submit").performScrollTo().performClick()

        composeTestRule.onNodeWithText("Upload the EPF").performScrollTo().assertIsDisplayed()
        assertFalse("Submission must be blocked when EPF is missing", submitCalled)
    }

    @Test
    fun uat_C2_01_clubEventsPage_displaysAllStatusGroups() {
        val now = System.currentTimeMillis()
        val clubEvents = listOf(
            PersonAUatTestHelpers.futureEvent(id = "d1", title = "Draft Event", status = EventStatus.DRAFT, now = now),
            PersonAUatTestHelpers.futureEvent(id = "p1", title = "Pending Event", status = EventStatus.PENDING, now = now),
            PersonAUatTestHelpers.futureEvent(id = "a1", title = "Approved Event", status = EventStatus.APPROVED, now = now),
            PersonAUatTestHelpers.futureEvent(id = "r1", title = "Denied Event", status = EventStatus.REJECTED, now = now)
        )

        composeTestRule.setContent {
            MyApplicationTheme {
                ClubEventsPage(
                    events = clubEvents,
                    posters = emptyMap()
                )
            }
        }

        composeTestRule.onNodeWithText("Drafts").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Draft Event").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Pending Approval").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Pending Event").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Approved").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Approved Event").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Denied").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Denied Event").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun uat_C2_02_rejectedEvent_showsAdminReasonAndResubmitOption() {
        val rejected = PersonAUatTestHelpers.futureEvent(
            id = "r1",
            title = "Rejected Cultural Night",
            status = EventStatus.REJECTED,
            rejectionReason = "Insufficient venue safety details"
        )

        composeTestRule.setContent {
            MyApplicationTheme {
                ClubEventReadOnlyPage(
                    event = rejected,
                    posters = emptyList(),
                    files = emptyList(),
                    club = PersonAUatTestHelpers.sampleClubs["club_css"],
                    actualParticipants = null
                )
            }
        }

        // Note (DISC-10): UI displays "Denied" for EventStatus.REJECTED
        composeTestRule.onNodeWithText("Denied").assertIsDisplayed()
        // The current details page renders the comment label and value separately.
        composeTestRule.onNodeWithText("Insufficient venue safety details")
            .performScrollTo()
            .assertIsDisplayed()
        composeTestRule.onNodeWithText("Resubmit").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun uat_C2_03_resubmitButton_invokesResubmitCallback() {
        var resubmitted = false
        val rejected = PersonAUatTestHelpers.futureEvent(
            id = "r1",
            title = "Rejected Cultural Night",
            status = EventStatus.REJECTED,
            rejectionReason = "Missing budget breakdown"
        )

        composeTestRule.setContent {
            MyApplicationTheme {
                ClubEventReadOnlyPage(
                    event = rejected,
                    posters = emptyList(),
                    files = emptyList(),
                    club = PersonAUatTestHelpers.sampleClubs["club_css"],
                    actualParticipants = null,
                    onResubmit = { resubmitted = true }
                )
            }
        }

        composeTestRule.onNodeWithText("Resubmit").performScrollTo().performClick()
        assertTrue("Tapping Resubmit must invoke resubmission callback", resubmitted)
    }

    @Test
    fun uat_C3_01_cancelApprovedEvent_requiresConfirmationBeforeCancelling() {
        var cancelled = false
        val approved = PersonAUatTestHelpers.futureEvent(
            id = "a1",
            title = "Approved Hackathon",
            status = EventStatus.APPROVED
        )

        composeTestRule.setContent {
            MyApplicationTheme {
                ClubEventReadOnlyPage(
                    event = approved,
                    posters = emptyList(),
                    files = emptyList(),
                    club = PersonAUatTestHelpers.sampleClubs["club_css"],
                    actualParticipants = 0,
                    onCancelEvent = { cancelled = true }
                )
            }
        }

        composeTestRule.onNodeWithText("Cancel event").performScrollTo().performClick()
        composeTestRule.onNodeWithText("Cancel this event?").assertIsDisplayed()
        assertFalse("Cancellation must wait for explicit dialog confirmation", cancelled)

        // Confirm cancellation inside AlertDialog
        val cancelNodes = composeTestRule.onAllNodesWithText("Cancel event")
        cancelNodes[cancelNodes.fetchSemanticsNodes().size - 1].performClick()
        assertTrue("Confirming dialog must invoke onCancelEvent", cancelled)
    }

    @Test
    fun uat_C10_01_pendingEvent_showsEditButtonAndAllowsEditing() {
        var editClicked = false
        val pending = PersonAUatTestHelpers.futureEvent(
            id = "p1",
            title = "Pending Workshop",
            status = EventStatus.PENDING
        )

        composeTestRule.setContent {
            MyApplicationTheme {
                ClubEventReadOnlyPage(
                    event = pending,
                    posters = emptyList(),
                    files = emptyList(),
                    club = PersonAUatTestHelpers.sampleClubs["club_css"],
                    actualParticipants = null,
                    onEdit = { editClicked = true }
                )
            }
        }

        composeTestRule.onNodeWithText("Edit").performScrollTo().assertIsDisplayed().performClick()
        assertTrue(EventRules.canEdit(EventStatus.PENDING))
        assertTrue("Edit button must trigger edit mode on pending event", editClicked)
    }

    @Test
    fun uat_C10_02_approvedEvent_hidesEditButtonAndAllowsCancelOnly() {
        val approved = PersonAUatTestHelpers.futureEvent(
            id = "a1",
            title = "Approved Workshop",
            status = EventStatus.APPROVED
        )

        composeTestRule.setContent {
            MyApplicationTheme {
                ClubEventReadOnlyPage(
                    event = approved,
                    posters = emptyList(),
                    files = emptyList(),
                    club = PersonAUatTestHelpers.sampleClubs["club_css"],
                    actualParticipants = 0
                )
            }
        }

        assertFalse(EventRules.canEdit(EventStatus.APPROVED))
        composeTestRule.onNodeWithText("Edit").assertDoesNotExist()
        composeTestRule.onNodeWithText("Cancel event").performScrollTo().assertIsDisplayed()
    }
}
