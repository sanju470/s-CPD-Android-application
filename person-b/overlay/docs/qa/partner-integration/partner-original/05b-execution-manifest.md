# 05b — Execution Manifest & Local Runbook (Loop 5)

**Recorded At:** 2026-12-07 13:20 MYT  
**Source Snapshot:** `Group-K-Scpd-Tracker-main.zip` (SHA-256: `267b504d8f3f238d8c863b213f1dd78012847813546a6ea78e645f8a566f7a1d`)

---

## 1. Execution Summary (Honest Classification)

| Metric | Count | Notes |
| :--- | :---: | :--- |
| **Total Person A UATs Designed** | **46** | Across 16 requirements (14 confirmed + 2 provisional Must-haves `C9`, `C10`). |
| **Automated Kotlin UAT Methods Implemented** | **29** | Across 7 instrumented test classes (+ 1 shared helper `PersonAUatTestHelpers.kt`). |
| **Executed in Sandbox VM** | **0** | Sandbox VM lacks JDK 25, Android SDK 37, ADB/Emulator, and outbound network (`ENV-01` to `ENV-03`). |
| **Passed** | **0** | Zero fabricated passes. |
| **Failed (Runtime)** | **0** | Static code defects are documented separately in `06-person-a-failure-reports.md` (`DEF-01` to `DEF-06`). |
| **Blocked** | **46** | 27 automated Compose/WorkManager tests blocked only by VM environment (ready for immediate local run in Android Studio); 2 automated tests (`UAT-S1-05`, `UAT-X1-01`) + 17 live/unimplemented UATs blocked by missing features (`DISC-12`) or missing test Firebase project (`ENV-04`). |
| **Not Run** | **0** | All 46 cases are accounted for with explicit blocker evidence. |

---

## 2. Exact Sandbox Environment Blockers Verified

1. **ENV-01 (JDK Mismatch):** VM has OpenJDK `17.0.21` (`/usr/bin/java`), whereas `gradle/gradle-daemon-jvm.properties` requires `toolchainVersion=25`.
2. **ENV-02 (Missing Android SDK):** `ANDROID_HOME` / `sdkmanager` are not installed; `app/build.gradle.kts` requires `compileSdk = 37`.
3. **ENV-03 (No Emulator/ADB):** `adb` is not installed and no Android Virtual Device or physical phone is attached.
4. **ENV-04 (No Test Firebase Project / Rules):** `app/google-services.json` points to `group-k-scpd-tracker-7a60f`, and `firestore.rules` / `storage.rules` are absent from the repository. Per safety constraints, automated tests must not mutate production Firebase data.

---

## 3. Ready-to-Run Local Execution Commands (Windows / Android Studio)

Copy the 8 Kotlin files from `app/src/androidTest/java/com/example/myapplication/PersonA*.kt` into your local `Group-K-Scpd-Tracker` project, start an Android Emulator (API 24–37), and run:

### Step 1 — Verify Debug & AndroidTest Compilation
```powershell
.\gradlew.bat :app:assembleDebug :app:assembleDebugAndroidTest
```

### Step 2 — Run ONLY Person A's Instrumented Suite
*(Avoids the stale MDP test `Eventrulestest.kt` — see `DEF-06` — which will fail on `zeroCapacity_isRejected` and `onlyPendingEventsCanBeEdited`.)*
```powershell
.\gradlew.bat :app:connectedDebugAndroidTest `
  "-Pandroid.testInstrumentationRunnerArguments.class=com.example.myapplication.PersonAAuthenticationUatTest,com.example.myapplication.PersonAEventDiscoveryUatTest,com.example.myapplication.PersonABookingUatTest,com.example.myapplication.PersonAEventLifecycleUatTest,com.example.myapplication.PersonAAccessControlUatTest,com.example.myapplication.PersonAReminderUatTest,com.example.myapplication.PersonADeviceSecurityUatTest"
```

### Step 3 — Expected Local Outcome & Evidence Capture
- **26 of 29** automated methods (`PersonAAuthenticationUatTest`, `PersonAEventDiscoveryUatTest`, `PersonABookingUatTest`, `PersonAEventLifecycleUatTest`, `PersonAAccessControlUatTest`, `uat_S13_03`) are expected to **PASS** on a local emulator.
- **1 of 29** (`PersonAReminderUatTest.uat_S13_01_reminderRule_mustScheduleOneHourBeforeBookedEvent`) is **expected to FAIL** on the current build, providing live runtime proof of **`DEF-04`** (30 min vs 1 hour reminder).
- **2 of 29** (`PersonADeviceSecurityUatTest.uat_X1_01` and `uat_S1_05`) will report **ASSUMPTION_FAILED / SKIPPED (Blocked)** via `Assume.assumeTrue(false)`, honestly documenting `DISC-12`.
- Save the HTML report generated at `app/build/reports/androidTests/connected/debug/index.html` and update `05-person-a-execution-record.csv` before final PDF export.
