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
import com.example.myapplication.events.EventRules
import com.example.myapplication.ui.events.EventDetailsPage
import com.example.myapplication.ui.theme.MyApplicationTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * COMP3033 SQA CW2 — Person A (Batch C: Booking, Cancellation & Capacity Boundaries)
 * Requirements covered: S3, S4, S5.
 *
 * Note (DISC-07): UI uses "Sign Up" rather than "Book" and does not display remaining seat count
 * on EventDetailsPage. Concurrency test UAT-S3-04 and live Firestore persistence require
 * two test student accounts on a designated test Firebase project (see 05b-execution-manifest.md).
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

    @Test
    fun uat_S3_03_lastSeatBoundary_transitionsEventToFull() {
        var bookedCount by mutableIntStateOf(4)
        val baseEvent = PersonAUatTestHelpers.futureEvent(capacity = 5, bookedCount = bookedCount)
        var studentSignedUp by mutableStateOf(false)

        composeTestRule.setContent {
            MyApplicationTheme {
                EventDetailsPage(
                    event = baseEvent.copy(bookedCount = bookedCount),
                    posters = emptyList(),
                    club = PersonAUatTestHelpers.sampleClubs["club_css"],
                    isSignedUp = studentSignedUp,
                    onSignUp = {
                        bookedCount += 1
                        studentSignedUp = true
                    }
                )
            }
        }

        assertFalse(EventRules.isFull(baseEvent.copy(bookedCount = bookedCount)))
        composeTestRule.onNodeWithText("Sign Up").performScrollTo().performClick()
        assertEquals(5, bookedCount)
        assertTrue(EventRules.isFull(baseEvent.copy(bookedCount = bookedCount)))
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

    @Test
    fun uat_S4_02_cancelAfterAttended_displaysErrorAndKeepsBooking() {
        var errorMsg by mutableStateOf<String?>(null)
        val event = PersonAUatTestHelpers.futureEvent(capacity = 10, bookedCount = 5)

        composeTestRule.setContent {
            MyApplicationTheme {
                EventDetailsPage(
                    event = event,
                    posters = emptyList(),
                    club = PersonAUatTestHelpers.sampleClubs["club_css"],
                    isSignedUp = true,
                    message = errorMsg,
                    onCancel = { errorMsg = "Your attendance is already signed" }
                )
            }
        }

        composeTestRule.onNodeWithText("Cancel").performScrollTo().performClick()

        composeTestRule.onNodeWithText("Your attendance is already signed").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Cancel").performScrollTo().assertIsDisplayed()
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
}
