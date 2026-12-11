# Person B execution record

## Setup check: 23 November 2026

App and test source baseline: `a62d939fb7dec934d0636a9b7d953b782e3aa138`. Tracked source was unchanged when the report was inspected. Local branch: `codex/person-b-uat`.

Suite: `com.example.myapplication.ProfileContentTest`.

Device label in report: `Medium_Phone_API_37.0(AVD) - 17`.

Source XML timestamp: `2026-11-23T14:12:46`. The XML supplies no timezone offset; retain this as the raw value rather than inferring a conversion.

Verified outcome: **5 executed, 5 passed, 0 failures, 0 errors, 0 skipped**.

| Existing test method | Outcome | Duration (seconds) |
|---|---|---|
| error | Passed | 9.716 |
| sectionTitles_callTheirOwnAction | Passed | 5.500 |
| loadingScreen | Passed | 4.343 |
| showsStudentDetails | Passed | 6.040 |
| noEventsYet | Passed | 3.897 |

Evidence:

- [Preserved structured result summary](evidence/profile-setup-2026-11-23.json), including source report and test-source SHA-256 hashes.
- Original generated XML: `app/build/outputs/androidTest-results/connected/debug/TEST-Medium_Phone_API_37.0(AVD) - 17.xml`.
- Generated HTML report: `app/build/reports/androidTests/connected/debug/index.html`.

The build reports can be overwritten by later runs; the structured summary preserves the selected observed results without unrelated report properties.

## What this run establishes

Android Studio can build/install and execute the existing instrumented Compose profile component suite on the emulator. These tests cover loading/error presentation, supplied profile details, an empty event state and section callbacks.

The suite injects sample profile data. It does not establish real login, QR capture, biometric verification, offline persistence, server sync, attendance eligibility, point awards or reversals. **Do not count these five component passes as five completed acceptance cases. The 25 UATs planned at this date were Not run; the current revised plan is described below.**

## Next dependencies

- Atif has no student test account from MDP yet.
- Obtain a student booked into a prepared test event, an unbooked student and a linked committee account, plus reset and backend-observation arrangements.
- Ask MDP which snapshot/branch has connected Scan and Points/Profile journeys. The November 23 baseline routed Scan/Profile to placeholders; see the newer source/readiness findings below.
- Once available, attempt the planned cases and record actual outcomes. Keep missing setup separate from observed application failures.

## Updated snapshot and account-free checks: 30 November 2026

Application source: `e3e67e76c94188fc6664b941c5f84c66de912119`, public main fetched on November 30. This is not an MDP-confirmed release candidate. The branch was fast-forwarded; no application source was changed by SQA. New test source is in `PersonBReadinessTest.kt`; its hash is retained with the evidence.

### Profile component regression

The application and instrumented test APKs built successfully. The Gradle-generated XML lists five executions of `ProfileContentTest`: **5 passed, 0 failed, 0 errors, 0 skipped**. Raw report timestamp: `2026-11-30T12:58:39` (timezone unspecified in XML).

| Existing method | Result | Seconds |
|---|---|---|
| error | Passed | 20.128 |
| sectionTitles_callTheirOwnAction | Passed | 9.127 |
| loadingScreen | Passed | 7.799 |
| showsStudentDetails | Passed | 5.850 |
| noEventsYet | Passed | 6.185 |

Preserved evidence: [profile regression summary](evidence/profile-setup-2026-11-30.json).

The Gradle invocation requested both classes, but its report listed only ProfileContentTest. The new readiness class was therefore executed explicitly using the installed runner, rather than assuming it ran.

### Navigation readiness

Device: `Medium_Phone_API_37.0`, emulator `emulator-5554`. MainApp was hosted directly by ComposeTestRule with Firebase signed out locally. These tests use no cloud user data and bypass the login journey; that limit is intentional and is not presented as login/UAT coverage.

| Check | Kotlin method | Result | Observed actual result |
|---|---|---|---|
| RDY-PB-01 | scanTab_doesNotStopAtComingSoon | **Failed** | Tapping Scan QR displays Scan QR page coming soon. The assertion fails because this placeholder node exists. |
| RDY-PB-02 | profileTab_opensProfileAndExplainsMissingLogin | **Passed** | Tapping Profile reaches the real profile wrapper and displays You are not logged in; the old Profile coming-soon placeholder is absent. |

Direct runner output reports **2 tests run, 1 failure**, in 13.196 seconds. Preserved evidence: [runner transcript](evidence/readiness-2026-11-30-instrumentation.txt) and [structured summary](evidence/readiness-2026-11-30.json).

The first direct launch failed before test execution because instrumentation was no longer installed after the Gradle task. Its transcript is retained as [setup/launch evidence](evidence/readiness-2026-11-30-launch-error.txt). Installing the freshly built app/test APKs resolved this launch issue. It is not counted as another test case or app defect.

Failure report: [PB-DEF-001: Scan stops at a placeholder](failures/PB-DEF-001-scan-placeholder.md).

### Coverage interpretation

- Across the two November 30 runs: **7 component/readiness checks executed; 6 passed and 1 failed**.
- These seven checks are separate from the **36 full acceptance designs**, which remain **Not run**.
- All 36 designs now use the seven lecture fields and the updated requirement IDs/rules. See [current plan](person-b-test-plan.md).
- No actual account, attendance, offline-sync, ledger or points-award outcome is claimed from these component/readiness checks.
- MDP accounts and authentic fixtures are still unavailable, as confirmed by Atif on November 30. The Scan failure additionally demonstrates a student attendance entry-point blocker in this working snapshot.

To repeat only the readiness class after installing its APK:

```powershell
& 'C:\Users\Atif\AppData\Local\Android\Sdk\platform-tools\adb.exe' -s emulator-5554 shell am instrument -w -r -e class com.example.myapplication.PersonBReadinessTest com.scpd_tracker.myapplication.test/androidx.test.runner.AndroidJUnitRunner
```

Read the runner's test outcomes, not just the shell process exit code. An instrumentation command can exit successfully while reporting an assertion failure.

## Updated snapshot and retest: 6 December 2026

Application source: `26f2d02c360112acab6b56e99910337faa9b4ca0`. Public main advanced by 15 commits / 67 changed files since the November 30 snapshot. Source review and dependencies are recorded in [the December 6 review](repo-review-2026-12-06.md). This remains an unconfirmed assessment snapshot.

The debug app and instrumented test APKs **built successfully** in 10 minutes 6 seconds. SQA adapted its readiness class to the new required MainApp role argument and to case-insensitive coming-soon matching. This avoids falsely passing merely because the placeholder wording changed. A committee readiness case, RDY-PB-03, was added. MDP application source was not altered.

### Initial interrupted launch

The first combined-class launch returned Process crashed without any completed test case outcome. Android exit-info records a BIND APPLICATION ANR / startup timeout for `com.scpd_tracker.myapplication`. No cause distinguishing app code from the test/emulator environment was established. This is retained as a run interruption, not counted as a passed/failed business test. A separate readiness retry subsequently completed.

- [Initial launch transcript](evidence/checks-2026-12-06-instrumentation.txt)
- [Android process exit reasons](evidence/checks-2026-12-06-process-exits.txt)
- [Crash-buffer log](evidence/checks-2026-12-06-crash-log.txt); the fatal exception in this buffer names Google Play services, not the target app, so it is not treated as the app's crash cause.

### Completed role-specific readiness retry

Device: Medium_Phone_API_37.0 / emulator-5554. Firebase was signed out locally; MainApp was hosted directly with a supplied role. No test account, authentic QR, booking or award processing was exercised.

| Check | Method | Outcome | Actual observation |
|---|---|---|---|
| RDY-PB-01 | scanTab_doesNotStopAtComingSoon | **Failed** | Student Scan shows Check In Coming soon. |
| RDY-PB-02 | profileTab_opensProfileAndExplainsMissingLogin | **Passed** | Profile reaches its connected wrapper and displays You are not logged in. |
| RDY-PB-03 | committeeAttendance_doesNotStopAtComingSoon | **Failed** | Committee Scan shows Attendance Coming soon. |

Runner result: **3 executed, 1 passed, 2 failed, 0 skipped**, in 55.008 seconds. [Raw transcript](evidence/readiness-2026-12-06-instrumentation.txt) and [hashed structured summary](evidence/readiness-2026-12-06.json).

Both failed readiness checks corroborate the existing attendance-entry blocker [PB-DEF-001](failures/PB-DEF-001-scan-placeholder.md). They are not full S7/S8/C4/C11 executions and do not establish backend correctness or failure.

### Completed profile component regression retry

The updated `ProfileContentTest` class was run separately after the initial interruption: **5 executed, 5 passed, 0 failed, 0 skipped**, in 42.212 seconds.

| Method | Result |
|---|---|
| sectionTitles_openTheirOwnSeeAll | Passed |
| error | Passed |
| loadingScreen | Passed |
| showsStudentDetails | Passed |
| noEventsYet | Passed |

Evidence: [raw profile transcript](evidence/profile-2026-12-06-instrumentation.txt) and [hashed structured summary](evidence/profile-2026-12-06.json).

Across the two completed December 6 runs: **8 component/readiness checks executed; 6 passed, 2 failed, 0 skipped**. The initial startup interruption produced no completed test cases and is not included in these counts. The two failures concern student and committee attendance entry points and remain documented under PB-DEF-001.

### Full acceptance coverage

All **36 planned UAT cases remain Not run**. Atif confirmed on December 6 that no test accounts or separate release-candidate build have been supplied. Student and committee attendance entry points are demonstrably unfinished on this source snapshot. Login-session functions, reminder workers and profile rendering do not substitute for attendance verification, offline attendance sync or point-award/reversal evidence.


## Combined integration and retests: 7 December 2026

Application `17f35ee`; partner Person-A `4c2cdef`. Combined build succeeded; 43 distinct methods have latest outcomes **37 passed, 4 failed, 2 skipped**, composed from baseline and targeted retests. See [the latest method-level record](partner-integration/latest-results-2026-12-07.md) for run-by-run counts, harness repairs and raw evidence. The baseline itself remains 34 passed / 7 failed / 2 skipped and is preserved unchanged.

Person B: six new statistics/editor checks (five pass, one candidate discrepancy), plus three readiness checks (one pass, two actual placeholder failures). O3/C7 now have partial component evidence; all 36 full acceptance journeys remain Not run. No authenticated backend, real QR, biometric, offline-sync or points result is inferred. The two skipped Person A methods are blocker markers, not security passes.


## Account-free local backend checks: 7 December 2026

Five new production-manager/local-Firestore integration checks and three real connected-page checks **all passed** without supplied accounts. A separate selection of MDP-authored ParticipationTest/EventStatisticsTest/ClubStatisticsTest executed **58 unit checks, all passed**. See [local results and limits](local-emulator/results-2026-12-07.md), [reproduction](local-emulator/README.md) and [Atif's next steps](local-emulator/what-you-do-next.md).

The first cold launch produced no method outcome and a startup ANR; the completed retry is preserved separately. These local results add partial C7/C6 persistence/validation evidence. They do not complete genuine QR, deployed authorisation, offline sync or points journeys. The previous 43-method record and its unresolved failures remain unchanged.


## Firebase setup fix after Atif's manual run

Atif's persistence run aborted with FirebaseApp was deleted before completed methods; his ConnectedUi run passed all three. The harness now uses opt-in early demo initialisation without deleting FirebaseApp. Both Windows PowerShell scripts were verified end to end afterward: **5 persistence passes and 3 connected-UI passes**, no failures/skips. See [full review](local-emulator/manual-run-review-2026-12-07.md). These repeat the same eight local checks; they are not additional unique UATs.


## Unmerged QR candidate review: 9 December 2026

Main remains 17f35ee. Unmerged attendance-qr / b285e68 was built and tested separately: **26 methods, 21 passed, 5 failed, 0 skipped**. All 18 developer helper checks and 2 projector UI checks passed; 3 SQA timing requirements and 2 attendance-entry readiness checks failed. Profile readiness passed. See [candidate execution and raw evidence](branch-tests/attendance-qr/execution-2026-12-09.md) and [both-repository review](repo-review-2026-12-09.md). Earlier main-based results remain historical; these are not 26 full UAT cases.


## Latest main with student account: 11 December 2026

Source c83f0b0. Ported APIs/schema/UI and fixed instrumentation-only BOM configuration. Local/component run: **19 passed / 3 failed / 0 skipped (22 methods)**. Live student/read-only run: **4 passed / 1 failed / 0 skipped (5 methods)**. Existing MDP unit regression: **58 passed**. Login/session and own profile/server reads work; own participants query returns 0 records, with no completed attendance fixture. All eight local persistence/editor checks passed. Three entry-point assertions and one candidate club metric assertion fail; no shared business data was changed. [Full current evidence and scope](latest-main/execution-2026-12-11.md).
