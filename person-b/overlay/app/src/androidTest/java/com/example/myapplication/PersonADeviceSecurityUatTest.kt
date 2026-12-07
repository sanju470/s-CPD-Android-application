package com.example.myapplication

import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * COMP3033 SQA CW2 — Person A (Batch B/G: Device Enrolment & X1 Security)
 * Requirements covered: S1 (device enrolment / 24h lockout), X1 (unregistered second-phone check-in rejection).
 *
 * Current Implementation Status (DISC-12 / RISK-03):
 * Attendance check-in ("Scan QR") in ui/mainApp.kt renders ComingSoon("Check In") / ComingSoon("Scan Attendance"),
 * and AuthManager.kt / functions/index.js do not implement per-device signing keys or device enrolment.
 * Therefore, UAT-X1-01 and UAT-X1-02 are explicitly marked Blocked via Assume.assumeTrue(false) so they are
 * never falsely reported as Passed.
 */
@RunWith(AndroidJUnit4::class)
class PersonADeviceSecurityUatTest {

    @Test
    fun uat_X1_01_unregisteredPhoneCheckIn_blockedByMissingFeature() {
        // Blocker marker only, not an implemented security test. Real entry points
        // are exercised separately by PersonBReadinessTest. Constructing a local
        // ComingSoon component cannot establish the application's feature state.
        assumeTrue(
            "BLOCKED (DISC-12 / RISK-03): Device enrolment signing keys and QR check-in are not yet implemented in s-CPD.",
            false
        )
    }

    @Test
    fun uat_S1_05_deviceEnrolment_blockedByMissingFeature() {
        assumeTrue(
            "BLOCKED (DISC-12 / RISK-03): First-time device enrolment and 24-hour replacement lockout are not implemented in AuthManager.kt / functions/index.js.",
            false
        )
    }
}
