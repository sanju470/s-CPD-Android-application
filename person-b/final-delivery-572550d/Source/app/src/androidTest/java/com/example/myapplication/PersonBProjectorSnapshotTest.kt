package com.example.myapplication

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.example.myapplication.attendance.AttendanceToken
import com.example.myapplication.attendance.ProjectorLogic
import com.example.myapplication.attendance.Purpose
import com.example.myapplication.ui.attendance.ProjectorScreen
import com.example.myapplication.ui.theme.MyApplicationTheme
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

/**
 * Supplementary projector component/timing checks on main / 572550d.
 * C4/X2 use the unchanged 10-second User Stories oracle, not the implementation's slot/grace policy.
 * No real camera, enrolled account, biometric, cloud record or point award is represented.
 */
class PersonBProjectorSnapshotTest {
    @get:Rule val compose = createComposeRule()
    private val secret = "qa-prototype-secret"
    private val event = "qa-candidate-event"
    private val issuedAt = 3_000_000L // Exact required 10-second boundary; independent of implementation slots.

    // QR-PB-C4-01: a code visible at the boundary must refresh at 10 seconds.
    @Test fun projector_rotatesAtRequiredTenSecondBoundary() {
        val initial = ProjectorLogic.at(secret, event, Purpose.IN, issuedAt)
        val before = ProjectorLogic.at(secret, event, Purpose.IN, issuedAt + 9_999)
        val after = ProjectorLogic.at(secret, event, Purpose.IN, issuedAt + 10_000)
        assertEquals("C4: QR must remain unchanged throughout the first 10-second interval", initial.qrText, before.qrText)
        assertNotEquals("C4 requires a new QR every 10 seconds", before.qrText, after.qrText)
    }

    // QR-PB-X2-01: emulate time of verification; this does not exercise biometrics.
    @Test fun token_isRejectedAfterTenSecondValidityLimit() {
        val slot = AttendanceToken.slotAt(issuedAt)
        val code = AttendanceToken.codeFor(secret, event, Purpose.IN, slot)
        assertTrue(AttendanceToken.isValidNow(secret, event, Purpose.IN, code, issuedAt))
        assertFalse("X2: verification after 10 seconds must reject the original code",
            AttendanceToken.isValidNow(secret, event, Purpose.IN, code, issuedAt + 10_001))
    }

    // QR-PB-X2-02: previous-slot grace must not extend the stated 10-second validity.
    @Test fun previousSlotGrace_doesNotAcceptCodeAlmostThirtySecondsOld() {
        val code = AttendanceToken.codeFor(secret, event, Purpose.IN, AttendanceToken.slotAt(issuedAt))
        assertFalse("X2: the original code is 29.999 seconds old",
            AttendanceToken.isValidNow(secret, event, Purpose.IN, code, issuedAt + 29_999))
    }

    private fun showProjector() {
        compose.setContent {
            MyApplicationTheme {
                ProjectorScreen(eventId = event, eventTitle = "QA prototype event", secret = secret)
            }
        }
    }

    // QR-PB-UI-01: actual stateful projector, not a fabricated success callback.
    @Test fun backupCode_isHiddenUntilRequestedAndCanBeHiddenAgain() {
        showProjector()
        compose.onNodeWithText("Backup code (for students whose camera fails)").assertDoesNotExist()
        compose.onNodeWithText("Show backup code").performScrollTo().performClick()
        compose.onNodeWithText("Backup code (for students whose camera fails)")
            .performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Hide backup code").performScrollTo().performClick()
        compose.onNodeWithText("Backup code (for students whose camera fails)").assertDoesNotExist()
    }

    // QR-PB-UI-02: changing direction hides the previously revealed backup code.
    @Test fun switchingToCheckout_hidesBackupAndShowsCheckoutHeading() {
        showProjector()
        compose.onNodeWithText("Show backup code").performScrollTo().performClick()
        compose.onNodeWithText("Hide backup code").assertExists()
        compose.onNodeWithText("Check-out").performScrollTo().performClick()
        compose.onNodeWithText("Backup code (for students whose camera fails)").assertDoesNotExist()
        compose.onNodeWithText("Show backup code").assertExists()
        compose.onNodeWithText("Scan to CHECK OUT").performScrollTo().assertIsDisplayed()
    }
}
