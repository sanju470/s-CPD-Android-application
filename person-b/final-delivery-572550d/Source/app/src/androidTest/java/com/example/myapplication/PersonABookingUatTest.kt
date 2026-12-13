package com.example.myapplication

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.myapplication.ui.events.student.EventDetailsPage
import com.example.myapplication.ui.theme.MyApplicationTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * COMP3033 SQA CW2 - Person A: S3 booking, S4 cancellation, S5 full event, S6 clashes (Rev 3, 10 Dec 2026).
 * Evidence level: UI component with fake events. Sign Up / Cancel callbacks stand in for
 * ParticipationManager, so Firestore persistence and the Profile list are NOT verified here.
 *
 * Note (DISC-07): the UI says "Sign Up" where the user stories say "Book".
 */
@RunWith(AndroidJUnit4::class)
class PersonABookingUatTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun uat_S3_01_signUp_updatesToSignedUpStateAndDecrementsAvailableSeats() {
        var signedUp by mutableStateOf(false)
        var bookedCount by mutableIntStateOf(4)
        val capacity = 10
        val baseEvent = PersonAUatTestHelpers.futureEvent(capacity = capacity, bookedCount = bookedCount)

        composeTestRule.setContent {
            MyApplicationTheme {
                EventDetailsPage(
                    event = baseEvent.copy(bookedCount = bookedCount),
                    posters = emptyList(),
                    club = PersonAUatTestHelpers.sampleClubs["club_css"],
                    isSignedUp = signedUp,
                    onSignUp = {
                        signedUp = true
                        bookedCount += 1
                    }
                )
            }
        }

        composeTestRule.onNodeWithText("Sign Up").performScrollTo().performClick()

        composeTestRule.onNodeWithText("You have signed up for this event").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Cancel").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Sign Up").assertDoesNotExist()
        assertEquals(5, bookedCount)
        assertEquals(5, capacity - bookedCount)
    }

    @Test
    fun uat_S3_02_alreadySignedUp_hidesSignUpAndShowsCancel() {
        val event = PersonAUatTestHelpers.futureEvent(capacity = 10, bookedCount = 5)

        composeTestRule.setContent {
            MyApplicationTheme {
                EventDetailsPage(
                    event = event,
                    posters = emptyList(),
                    club = PersonAUatTestHelpers.sampleClubs["club_css"],
                    isSignedUp = true
                )
            }
        }

        composeTestRule.onNodeWithText("You have signed up for this event").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Sign Up").assertDoesNotExist()
        composeTestRule.onNodeWithText("Cancel").performScrollTo().assertIsDisplayed()
    }

    // UAT-S3-03: student A takes the last seat; student B then sees a disabled "Full" button
    @Test
    fun uat_S3_03_lastSeatBoundary_transitionsEventToFull() {
        var bookedCount by mutableIntStateOf(4)
        val baseEvent = PersonAUatTestHelpers.futureEvent(capacity = 5, bookedCount = 4)
        var viewerSignedUp by mutableStateOf(false)

        composeTestRule.setContent {
            MyApplicationTheme {
                EventDetailsPage(
                    event = baseEvent.copy(bookedCount = bookedCount),
                    posters = emptyList(),
                    club = PersonAUatTestHelpers.sampleClubs["club_css"],
                    isSignedUp = viewerSignedUp,
                    onSignUp = {
                        bookedCount += 1
                        viewerSignedUp = true
                    }
                )
            }
        }

        // Student A: 4/5 booked, Sign Up is available and takes the last seat
        composeTestRule.onNodeWithText("Sign Up").performScrollTo().assertIsEnabled().performClick()
        assertEquals(5, bookedCount)

        // Student B (not signed up) now views the same event at 5/5
        composeTestRule.runOnIdle { viewerSignedUp = false }

        composeTestRule.onNodeWithText("Full").performScrollTo().assertIsDisplayed().assertIsNotEnabled()
        composeTestRule.onNodeWithText("Sign Up").assertDoesNotExist()
    }

    // UAT-S3-04: two students book the last seat at the same moment; exactly one succeeds
    @Test
    fun uat_S3_04_concurrentLastSeat_exactlyOneSucceeds() {
        PersonAUatTestHelpers.blocked(
            "needs two approved test student accounts and a seeded one-seat event on a test Firebase project"
        )
    }

    @Test
    fun uat_S4_01_cancelBooking_restoresSignUpButtonAndSeatCount() {
        var signedUp by mutableStateOf(true)
        var bookedCount by mutableIntStateOf(5)
        val baseEvent = PersonAUatTestHelpers.futureEvent(capacity = 10, bookedCount = bookedCount)

        composeTestRule.setContent {
            MyApplicationTheme {
                EventDetailsPage(
                    event = baseEvent.copy(bookedCount = bookedCount),
                    posters = emptyList(),
                    club = PersonAUatTestHelpers.sampleClubs["club_css"],
                    isSignedUp = signedUp,
                    onCancel = {
                        signedUp = false
                        bookedCount -= 1
                    }
                )
            }
        }

        composeTestRule.onNodeWithText("Cancel").performScrollTo().performClick()

        composeTestRule.onNodeWithText("Sign Up").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Cancel").assertDoesNotExist()
        assertEquals(4, bookedCount)
    }

    // UAT-S4-02 (derived negative case): cancelling after attendance is recorded is refused.
    // App logic exists in ParticipationManager.cancel ("Your attendance is already signed"), but it runs in a
    // Firestore transaction and the real screen shows it as a popup ("Unable to cancel <title>: ...").
    // A genuine test needs a booked + attended participation record for a test student. BLOCKED until provided.
    @Test
    fun uat_S4_02_cancelAfterAttended_displaysErrorAndKeepsBooking() {
        assumeTrue(
            "BLOCKED: needs a test student account with an attended participation record in Firestore",
            false
        )
    }

    @Test
    fun uat_S5_01_fullEvent_showsDisabledFullButtonInsteadOfSignUp() {
        val fullEvent = PersonAUatTestHelpers.futureEvent(capacity = 20, bookedCount = 20)

        composeTestRule.setContent {
            MyApplicationTheme {
                EventDetailsPage(
                    event = fullEvent,
                    posters = emptyList(),
                    club = PersonAUatTestHelpers.sampleClubs["club_css"],
                    isSignedUp = false
                )
            }
        }

        composeTestRule.onNodeWithText("Full").performScrollTo().assertIsDisplayed().assertIsNotEnabled()
        composeTestRule.onNodeWithText("Sign Up").assertDoesNotExist()
    }

    @Test
    fun uat_S5_02_seatBecomesAvailable_restoresEnabledSignUpButton() {
        var bookedCount by mutableIntStateOf(20)
        val baseEvent = PersonAUatTestHelpers.futureEvent(capacity = 20, bookedCount = bookedCount)

        composeTestRule.setContent {
            MyApplicationTheme {
                EventDetailsPage(
                    event = baseEvent.copy(bookedCount = bookedCount),
                    posters = emptyList(),
                    club = PersonAUatTestHelpers.sampleClubs["club_css"],
                    isSignedUp = false
                )
            }
        }

        composeTestRule.onNodeWithText("Full").performScrollTo().assertIsDisplayed().assertIsNotEnabled()

        // Simulate another student cancelling (seat freed: 20 -> 19)
        composeTestRule.runOnIdle { bookedCount = 19 }

        composeTestRule.onNodeWithText("Sign Up").performScrollTo().assertIsDisplayed().assertIsEnabled()
        composeTestRule.onNodeWithText("Full").assertDoesNotExist()
    }

    // UAT-S6-01: booking an event that overlaps a booked one (14:00-16:00 vs 15:00-17:00) is blocked
    @Test
    fun uat_S6_01_overlappingBooking_isBlockedWithClashWarning() {
        PersonAUatTestHelpers.notImplemented(
            "no overlap check in ParticipationManager.signUp or EventRules; no clash warning exists (DEF-01)"
        )
    }

    // UAT-S6-02: an event starting exactly when the booked one ends (16:00) is allowed
    @Test
    fun uat_S6_02_adjacentBooking_isAllowed() {
        PersonAUatTestHelpers.blocked(
            "depends on S6-01: without a clash check every booking is allowed, so this boundary proves nothing yet"
        )
    }
}
