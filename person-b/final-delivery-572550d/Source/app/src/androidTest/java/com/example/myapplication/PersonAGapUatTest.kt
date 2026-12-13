package com.example.myapplication

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.myapplication.clubs.ClubMembers
import com.example.myapplication.clubs.MembershipRole
import com.example.myapplication.events.properties.EventStatus
import com.example.myapplication.events.properties.Participants
import com.example.myapplication.ui.club.committee.ClubMembersPage
import com.example.myapplication.ui.club.committee.ClubStatisticsPage
import com.example.myapplication.ui.events.club.ClubEventReadOnlyPage
import com.example.myapplication.ui.theme.MyApplicationTheme
import com.example.myapplication.ui.user.ProfileContent
import com.example.myapplication.user.ProfileInfo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * COMP3033 SQA CW2 - Person A: Rev 3.2 coverage-gap UATs (C3-03, S3-05, S4-03, C9-03, A3-03, C12-06, O3-04).
 */
@RunWith(AndroidJUnit4::class)
class PersonAGapUatTest {

    @get:Rule
    val rule = createComposeRule()

    private fun exists(text: String) =
        rule.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()

    // UAT-C3-03: tapping Keep event in the cancel confirmation dialog keeps the event Approved and saves nothing
    @Test
    fun uat_C3_03_cancelDialog_keepEvent_staysApprovedAndNothingSaved() {
        var cancelCalls = 0
        val approved = PersonAUatTestHelpers.futureEvent(id = "a_c3_03", status = EventStatus.APPROVED)
        rule.setContent {
            MyApplicationTheme {
                ClubEventReadOnlyPage(
                    event = approved,
                    posters = emptyList(),
                    files = emptyList(),
                    club = PersonAUatTestHelpers.sampleClubs["club_css"],
                    actualParticipants = 0,
                    onCancelEvent = { cancelCalls += 1 }
                )
            }
        }
        rule.onNodeWithText("Cancel event").performScrollTo().performClick()
        rule.onNode(hasText("Keep event") and hasAnyAncestor(isDialog())).assertIsDisplayed().performClick()

        assertEquals(0, cancelCalls)
        rule.onNodeWithText("Approved").performScrollTo().assertIsDisplayed()
    }

    // UAT-S3-05: a booked event appears in the student's Profile Registered events list
    @Test
    fun uat_S3_05_bookedEvent_appearsInProfileRegisteredList() {
        val now = System.currentTimeMillis()
        val booked = PersonAUatTestHelpers.futureEvent(id = "ev_s3_05", title = "Booked AI Seminar", status = EventStatus.APPROVED, now = now)
        val profile = ProfileInfo(name = "Student A", studentID = "20000001", libraryNumber = "10000001", courseName = "Computer Science", schoolName = "School of CS", year = "2", scpdPoints = 5, totalEvents = 1)
        rule.setContent {
            MyApplicationTheme {
                ProfileContent(
                    profile = profile,
                    message = "",
                    events = listOf(booked),
                    participants = listOf(Participants(uid = "u_s3_05", eventId = booked.id)),
                    clubs = PersonAUatTestHelpers.sampleClubs,
                    now = now
                )
            }
        }
        rule.onNodeWithText("Events you have Registered").performScrollTo().assertIsDisplayed()
        assertTrue("Booked event must appear under Registered", exists("Booked AI Seminar"))
    }

    // UAT-S4-03: cancelling a booking removes the event from the student's Profile Registered events list
    @Test
    fun uat_S4_03_cancelledBooking_leavesProfileRegisteredList() {
        val now = System.currentTimeMillis()
        val booked = PersonAUatTestHelpers.futureEvent(id = "ev_s4_03", title = "Cancellable Workshop", status = EventStatus.APPROVED, now = now)
        val profile = ProfileInfo(name = "Student A", studentID = "20000001", libraryNumber = "10000001", courseName = "Computer Science", schoolName = "School of CS", year = "2", scpdPoints = 5, totalEvents = 1)
        var participants by mutableStateOf(listOf(Participants(uid = "u_s4_03", eventId = booked.id)))

        rule.setContent {
            MyApplicationTheme {
                ProfileContent(
                    profile = profile,
                    message = "",
                    events = listOf(booked),
                    participants = participants,
                    clubs = PersonAUatTestHelpers.sampleClubs,
                    now = now
                )
            }
        }
        assertTrue("Pre-condition: event listed before cancel", exists("Cancellable Workshop"))

        rule.runOnIdle { participants = emptyList() }
        rule.onNodeWithText("Cancellable Workshop").assertDoesNotExist()
    }

    // UAT-C9-03: committee login for an inactive club is refused with an error
    @Test
    fun uat_C9_03_inactiveClubCommitteeLogin_showsError() {
        PersonAUatTestHelpers.blocked("needs a committee test account whose club is inactive; none provided by MDP")
    }

    // UAT-A3-03: self-signup in the app only grants the student role (feature absent; admin AddUser only)
    @Test
    fun uat_A3_03_selfSignUp_onlyGrantsStudentRole() {
        PersonAUatTestHelpers.notImplemented(
            "no self-signup in the app: AuthManager.signUp has no callers and accounts are created by admin AddUser"
        )
    }

    // UAT-C12-06: adding a committee member with an invalid student ID shows an error message
    @Test
    fun uat_C12_06_addMemberWithInvalidStudentId_showsError() {
        val people = listOf(
            ClubMembers("u1", "Alex Tan", "20619586", MembershipRole.COMMITTEE, "President", isPresident = true)
        )
        rule.setContent {
            MyApplicationTheme {
                ClubMembersPage(
                    people = people,
                    currentUid = "u1",
                    onAdd = { _, _, done -> done(false, "No student found with that ID") }
                )
            }
        }
        rule.onNodeWithText("Add").performClick()
        rule.onNode(hasSetTextAction() and hasText("Student ID") and hasAnyAncestor(isDialog())).performTextInput("00000000")
        rule.onNode(hasSetTextAction() and hasText("Position") and hasAnyAncestor(isDialog())).performTextInput("Secretary")
        rule.onNode(hasText("Add") and hasAnyAncestor(isDialog())).performClick()

        rule.onNode(hasText("No student found with that ID") and hasAnyAncestor(isDialog())).assertIsDisplayed()
    }

    // UAT-O3-04: club statistics with no events displays the zero/empty state cleanly
    @Test
    fun uat_O3_04_noEvents_showsEmptyStatisticsState() {
        rule.setContent {
            MyApplicationTheme {
                ClubStatisticsPage(stats = emptyList(), startYear = 2026, startMonth = 12)
            }
        }
        rule.onNodeWithText("Club Statistic").assertIsDisplayed()
        rule.onNodeWithText("Total events").assertIsDisplayed()
        assertTrue("Zero count shown", exists("0"))
        assertTrue("Dash shown for empty best/worst", exists("-"))
    }
}
