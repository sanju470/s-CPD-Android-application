package com.example.myapplication

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.myapplication.events.properties.EventStatus
import com.example.myapplication.login.SessionApi
import com.example.myapplication.login.SessionCheck
import com.example.myapplication.ui.events.ClubEventReadOnlyPage
import com.example.myapplication.ui.theme.MyApplicationTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * COMP3033 SQA CW2 — Person A (Batch E: Role Permissions & Access Control)
 * Requirements covered: C8 (UI absence of approval controls), C9 (session error mapping).
 *
 * IMPORTANT SECURITY LIMITATION (RISK-04 / ENV-04):
 * Absence of Approve/Reject buttons in the UI is NOT proof of server-side authorisation.
 * Live server-side RBAC tests for C8, A1, and A3 (direct Firestore write rejection &
 * createSession(COMMITTEE) denial) require a designated test Firebase project and firestore.rules.
 */
@RunWith(AndroidJUnit4::class)
class PersonAAccessControlUatTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun uat_C8_01_committeeEventView_hasNoApproveOrRejectControls() {
        val pending = PersonAUatTestHelpers.futureEvent(
            id = "p_rbac",
            title = "Pending Committee Event",
            status = EventStatus.PENDING
        )

        composeTestRule.setContent {
            MyApplicationTheme {
                ClubEventReadOnlyPage(
                    event = pending,
                    posters = emptyList(),
                    files = emptyList(),
                    club = PersonAUatTestHelpers.sampleClubs["club_css"],
                    actualParticipants = null
                )
            }
        }

        composeTestRule.onNodeWithText("Pending approval").assertIsDisplayed()
        composeTestRule.onNodeWithText("Approve").assertDoesNotExist()
        composeTestRule.onNodeWithText("Approve event").assertDoesNotExist()
        composeTestRule.onNodeWithText("Reject").assertDoesNotExist()
        composeTestRule.onNodeWithText("Deny").assertDoesNotExist()
    }

    @Test
    fun uat_C9_02_sessionApi_treatsPermissionDeniedAsInvalidSession() {
        // Verifies client-side handling of server PERMISSION_DENIED (e.g., no club ID or inactive club)
        assertEquals(SessionCheck.INVALID, SessionApi.sessionCheckFor("PERMISSION_DENIED"))
        assertEquals(SessionCheck.INVALID, SessionApi.sessionCheckFor("UNAUTHENTICATED"))
        assertEquals(SessionCheck.UNREACHABLE, SessionApi.sessionCheckFor("UNAVAILABLE"))
    }
}
