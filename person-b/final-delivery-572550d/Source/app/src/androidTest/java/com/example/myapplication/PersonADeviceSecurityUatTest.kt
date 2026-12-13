package com.example.myapplication

import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith

/**
 * COMP3033 SQA CW2 - Person A: X1 account sharing / second-phone check-in (Rev 3, 10 Dec 2026).
 *
 * X1 needs (a) a device signing key enrolled per account and (b) a working check-in flow.
 * Neither exists in this build: KeystoreManager only encrypts the stored session id, functions/index.js
 * verifies no device signature, and the student Check In tab is ComingSoon("Check In") in ui/mainApp.kt.
 * Both cases are therefore skipped as NOT IMPLEMENTED and reported as Failed with source evidence.
 * The check-in flow belongs to Person B (Atif); retest with two phones once both parts exist.
 */
@RunWith(AndroidJUnit4::class)
class PersonADeviceSecurityUatTest {

    // UAT-X1-01: a check-in from a second, unregistered phone with my login is rejected
    @Test
    fun uat_X1_01_secondPhoneCheckIn_isRejected() {
        PersonAUatTestHelpers.notImplemented(
            "no per-device signing key and no check-in flow (Check In tab is Coming Soon)"
        )
    }

    // UAT-X1-02: control case - a check-in from my enrolled phone after biometrics is accepted
    @Test
    fun uat_X1_02_enrolledPhoneCheckIn_isAccepted() {
        PersonAUatTestHelpers.notImplemented(
            "no check-in flow or biometric prompt in this build (Check In tab is Coming Soon)"
        )
    }
}
