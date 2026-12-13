package com.example.myapplication

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.myapplication.ui.MainApp
import com.example.myapplication.events.properties.Event
import com.example.myapplication.events.properties.EventStatus
import com.example.myapplication.ui.events.club.ApprovedEventFooter
import com.example.myapplication.ui.theme.MyApplicationTheme
import com.google.firebase.auth.FirebaseAuth
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/**
 * Account-free entry-point checks, not full attendance or points acceptance tests.
 * MainApp is hosted directly; this deliberately does not establish login coverage.
 * Keep a failure when a required entry point still displays a coming-soon screen.
 */
class PersonBReadinessTest {
    @get:Rule
    val compose = createComposeRule()

    @Before
    fun ensureSignedOut() {
        FirebaseAuth.getInstance().signOut()
    }

    private fun showRole(role: Role) {
        compose.setContent {
            MyApplicationTheme { MainApp(role = role) }
        }
    }

    // RDY-PB-01: a prerequisite for S7/S8; passing would not prove QR capture.
    @Test
    fun scanTab_doesNotStopAtComingSoon() {
        showRole(Role.STUDENT)
        compose.onNodeWithContentDescription("Scan QR").performClick()
        // Match the placeholder concept, not one obsolete title/capitalisation.
        compose.onAllNodesWithText("coming soon", substring = true, ignoreCase = true)
            .assertCountEquals(0)
    }

    // RDY-PB-02: verifies connected profile routing without reading cloud user data.
    @Test
    fun profileTab_opensProfileAndExplainsMissingLogin() {
        showRole(Role.STUDENT)
        compose.onNodeWithContentDescription("Profile").performClick()
        compose.onAllNodesWithText("coming soon", substring = true, ignoreCase = true)
            .assertCountEquals(0)
        compose.onNodeWithText("You are not logged in").assertIsDisplayed()
    }

    // RDY-PB-03: committee attendance is required before C4/C5/C7/C11 UATs.
    @Test
    fun committeeAttendance_doesNotStopAtComingSoon() {
        // The committee scanner moved into an approved event's own navigation.
        // Host that real container directly; this is not authenticated event access.
        compose.setContent {
            MyApplicationTheme {
                ApprovedEventFooter(
                    event = Event(id = "qa-readiness-event", clubId = "qa-readiness-club", title = "Readiness event", status = EventStatus.APPROVED),
                    clubId = "qa-readiness-club"
                )
            }
        }
        compose.onNodeWithContentDescription("Attendance").performClick()
        compose.onAllNodesWithText("coming soon", substring = true, ignoreCase = true)
            .assertCountEquals(0)
    }
}
