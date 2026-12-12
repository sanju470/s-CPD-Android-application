# Person B - SQA final report contribution

**COMP3033 Coursework 2 | Atif | Prepared 13 December 2026**

**Contribution ready for assembly; not the combined group submission.** This document finalises the record of available evidence, not acceptance completion. Person A results are not included or independently verified here.

## 1. Assessment outcome

The recorded build supports actual student authentication and own-profile reads, consistent display of stored totals, local participant persistence and connected attendance editing. The student scanner and directly hosted committee attendance entry still show placeholders. An empty live participant query supplies no genuine attendance/points history. The available evidence therefore does not support accepting the complete attendance, offline-sync, points/reversal or anomaly workflows.

| Record | Value |
| --- | --- |
| MDP commit tested | c83f0b05083daff85028fdef72b7d8e391bea9aa |
| Runtime evidence date | 11 December 2026 |
| Report preparation | 13 December 2026; no new runtime tests |
| Release-candidate agreement | Not confirmed by MDP in the available handover |
| Person B planned complete journeys | 36; all Not run as complete journeys |
| Later reviewed MDP main | d23571a on 12 December; no results transferred to that build |

| Executed layer | Passed | Failed | Scope |
| --- | --- | --- | --- |
| Person B local checks | 14 | 3 | 17 component/readiness/local-integration methods |
| Existing MDP profile checks | 5 | 0 | 5 component regression methods |
| Live supplied student checks | 4 | 1 | 5 UI/auth/read-only methods |
| Existing MDP unit regression | 58 | 0 | Not SQA UAT coverage |

The first two rows form the 22-method local run (19 passed / 3 failed). Local run: 78.659 seconds. Live run: 39.194 seconds. All eight local database/connected-editor checks passed. Four failed methods correspond to two entry failures and one metric question; the student entry is observed twice. There is no combined acceptance pass rate, and no full-journey pass is inferred from these layers.

<!-- pagebreak -->

## 2. Scope, method and limitations

Person B owns S7-S12, C4-C7/C11, A2/A4, X2-X7 and O3; X6 is traced through S11/C7. The 36 designs cover 20 distinct requirement/scenario IDs. Person A retains access, discovery, booking and event-management scope. C12/O1/O2 designs are a separate shared coverage item proposed for Person A; O3 is already Person B scope.

Environment: Medium_Phone_API_37.0, emulator-5554. Local checks used LocalFirestoreTestRunner and isolated demo-sqa-local fixtures. Live checks used AndroidJUnitRunner against the supplied Firebase project and approved account. A test-only build patch restores the instrumentation Compose BOM and selects the local runner only when requested. No production Kotlin was edited.

Compose tests host production screens/containers directly. LoginPage calls real authentication/session services, and the live scanner check uses that authenticated state, but the suite does not automate the entire launcher-to-final-business-outcome journey. Directly injecting committee context is not a committee login or a deployed permission test. Callback-only editor checks are identified separately from connected editor/transaction tests.

The live participant server query returned zero rows. A successful scoped empty read is not evidence of correct attendance history, eligibility, awarding, duplication handling or reversal. Real committee access, second-student/device fixtures, genuine QR/biometric inputs, offline records, ledger histories and controlled reset/clock/network procedures remain unavailable. The 10-second requirement remains the test oracle; results from the historical unmerged 15-second QR prototype are not pooled here.

Shared business data was read-only: no shared booking/event/attendance/profile/points records were changed. Authentication necessarily created a session; cleanup requested revocation, signed out and removed private credentials. Revocation was requested, not independently proven server-side. Writes occurred only in the disposable local demo database. No credentials or personal profile screenshots are included.

Status rule: Passed/Failed require an executed assertion at the stated layer. Blocked would require evidence of an attempted full case stopped by a dependency. No complete attempt of the 36 designs is recorded, so they remain Not run; listed dependencies and failed entry prerequisites explain why, without inventing 36 attempted blocked runs. Preparation on 13 December did not rerun, extend or upgrade 11 December results.

## 3. Reproduction and evidence

Use a separate MDP checkout pinned to the tested commit. Apply only the c83f0b0-compatible Person B androidTest sources, the test-build patch and documented run scripts. Keep local-demo and live-student runs separate. Use runtime credential prompts; do not store credentials in source or pass them in published command lines. See the run instructions and source-hash inventory in the accompanying repository. This report does not include invented screenshots of the app.

[Pinned-run instructions](https://github.com/sanju470/s-CPD-Android-application/blob/person-b/person-b/latest-main/overlay/docs/qa/latest-main/README.md) | [Execution record](https://github.com/sanju470/s-CPD-Android-application/blob/person-b/person-b/latest-main/overlay/docs/qa/latest-main/execution-2026-12-11.md)

<!-- pagebreak -->

## PB-F01 - Student attendance entry remains a placeholder

**Classification:** Confirmed entry failure on the recorded snapshot; suggested severity High.

**Requirements/scope:** S7/S8 entry prerequisite; related downstream attendance cases remain unexecuted.

**Reproduction:** Use the normal runner, approved student input and internet. The live suite authenticates against Firebase Auth/createSession. Direct-host MainApp with Student role, tap the Scan QR content description and assert no Coming soon node exists. The account-free readiness check hosts the same entry without authentication.

**Expected and actual:** Expected: the attendance route reaches an implemented scanner. Actual: Scan Attendance Coming soon remains and the no-placeholder assertion fails.

**Methods/evidence:** RDY-PB-01 (E01), LIVE-PB-SCAN-01 (E02). These are two methods corroborating one entry defect, not two distinct defects.

**Impact and limits:** Student check-in/out cannot proceed through this route. No QR capture, biometric verification, sealed record or attendance write was exercised.

**Retest status:** Open on c83f0b0. Retest the entry on the agreed build, then separately execute each dependent journey using genuine fixtures.

<!-- pagebreak -->

## PB-F02 - Committee event attendance entry remains a placeholder

**Classification:** Confirmed direct-hosted entry failure; suggested severity High. Authenticated committee access not assessed.

**Requirements/scope:** Prerequisite relevant to C4/C5/C7/C11; does not prove an authenticated committee journey failed.

**Reproduction:** With the local runner, directly host production ApprovedEventFooter for the synthetic approved event qa-readiness-event / qa-readiness-club. Tap Attendance and assert that no Coming soon node exists.

**Expected and actual:** Expected: an implemented attendance destination. Actual: Attendance Coming soon remains and the assertion fails.

**Methods/evidence:** RDY-PB-03 (E01). The role/container setup is a test fixture; no real committee login or deployed authorization was verified.

**Impact and limits:** The tested event container cannot reach attendance controls. This is not evidence about server role enforcement or genuine projector/QR operation.

**Retest status:** Open on c83f0b0. Retest container navigation and then the real approved-committee route once access and event fixtures are available.

<!-- pagebreak -->

## PB-O01 - Club participant count includes all bookings

**Classification:** Candidate metric discrepancy; not a confirmed requirement violation until the participant definition is agreed.

**Requirements/scope:** O3 / UAT-O3-01 partial component evidence.

**Reproduction:** Build five synthetic participant records for one December event; mark three attended. Feed production ClubStatistics.buildEventStats into ClubStatisticsPage, then inspect Average number of participants.

**Expected and actual:** Under the attended-only interpretation, expected 3; the current summary counts all five bookings. The check requiring 3 fails. Event-level statistics separately pass for 12 views / 5 sign-ups / 3 attended.

**Methods/evidence:** UI-PB-O3-04 failed; UI-PB-O3-01, UI-PB-O3-02 and UI-PB-O3-03 passed (E01).

**Impact and limits:** Club/event terminology may be inconsistent. Component fixtures do not establish authenticated aggregate correctness. Do not relabel the failure as passed solely to match the current implementation.

**Retest status:** Pending definition confirmation and a focused retest. Retain raw failure even if a later agreed oracle changes the classification.

<!-- pagebreak -->

## 4. Complete-journey result register

**0 Passed / 0 Failed / 0 Blocked / 36 Not run.** Partial-method references do not replace full-case execution. The original seven-field designs remain in the test plan; this section supplies the execution record and traceability for every case.

| Dependency | Recorded limitation |
| --- | --- |
| B01 | Student scanner entry displays Coming soon; authentic QR/biometric capture unavailable through that route. |
| B02 | Committee attendance entry is a placeholder in a directly hosted container; approved committee fixture/access not supplied. |
| B03 | Own live participant query returned zero rows; genuine attended, incomplete and ledger/reversal fixtures unavailable. |
| B04 | Authentic sealed offline records, controlled clock/network processing and verification/reset setup not supplied. |
| B05 | Metric inclusion rules and full authenticated club/event fixtures need agreement. |
| B06 | Controlled admin anomaly/reversal actions, review fixtures and processing thresholds not supplied. |

### Existing MDP unit regression (separate layer)

| Class | Passed / failed | Evidence |
| --- | --- | --- |
| com.example.myapplication.ClubStatisticsTest | 24 / 0 | E07 |
| com.example.myapplication.events.EventStatisticsTest | 26 / 0 | E08 |
| com.example.myapplication.events.ParticipationTest | 8 / 0 | E09 |

<!-- pagebreak -->

### Acceptance cases 1-6

| Case / requirement / status | Actual result and remaining gap | Partial methods / dependencies |
| --- | --- | --- |
| UAT-S7-01 / S7 / NOT RUN: Record a booked student check-in | Entry prerequisite failed. No authentic QR capture, biometric decision or accepted/rejected attendance was tested for this case. | RDY-PB-01, LIVE-PB-SCAN-01. Dependencies: B01, B02. Finding: PB-F01 |
| UAT-S7-02 / S7 / NOT RUN: Reject an unregistered student at a registration-only event | Entry prerequisite failed. No authentic QR capture, biometric decision or accepted/rejected attendance was tested for this case. | RDY-PB-01, LIVE-PB-SCAN-01. Dependencies: B01, B02. Finding: PB-F01 |
| UAT-S7-03 / S7 / NOT RUN: Reject a mismatching biometric during check-in | Entry prerequisite failed. No authentic QR capture, biometric decision or accepted/rejected attendance was tested for this case. | RDY-PB-01, LIVE-PB-SCAN-01. Dependencies: B01, B02. Finding: PB-F01 |
| UAT-S7-04 / S7; C11 / NOT RUN: Reject check-in while the committee has closed it | Entry prerequisite failed. No authentic QR capture, biometric decision or accepted/rejected attendance was tested for this case. | RDY-PB-01, LIVE-PB-SCAN-01. Dependencies: B01, B02. Finding: PB-F01 |
| UAT-S8-01 / S8 / NOT RUN: Record valid biometric-protected checkout | Entry prerequisite failed. No authentic QR capture, biometric decision or accepted/rejected attendance was tested for this case. | RDY-PB-01, LIVE-PB-SCAN-01. Dependencies: B01, B02. Finding: PB-F01 |
| UAT-S8-02 / S8 / NOT RUN: Reject checkout without check-in | Entry prerequisite failed. No authentic QR capture, biometric decision or accepted/rejected attendance was tested for this case. | RDY-PB-01, LIVE-PB-SCAN-01. Dependencies: B01, B02. Finding: PB-F01 |

<!-- pagebreak -->

### Acceptance cases 7-12

| Case / requirement / status | Actual result and remaining gap | Partial methods / dependencies |
| --- | --- | --- |
| UAT-S8-03 / S8; C11 / NOT RUN: Reject checkout after it is closed | Entry prerequisite failed. No authentic QR capture, biometric decision or accepted/rejected attendance was tested for this case. | RDY-PB-01, LIVE-PB-SCAN-01. Dependencies: B01, B02. Finding: PB-F01 |
| UAT-S8-04 / S8; C4 / NOT RUN: An IN token must not create an OUT attendance record | Entry prerequisite failed. No authentic QR capture, biometric decision or accepted/rejected attendance was tested for this case. | RDY-PB-01, LIVE-PB-SCAN-01. Dependencies: B01, B02. Finding: PB-F01 |
| UAT-S9-01 / S9 / NOT RUN: Save an offline attendance scan as Pending | No case execution recorded. No authentic offline capture, timing/tamper/replay processing or sync result was verified. | No direct case evidence. Dependencies: B01, B04 |
| UAT-S9-02 / S9 / NOT RUN: Sync a genuine pending record within the three-month allowance | No case execution recorded. No authentic offline capture, timing/tamper/replay processing or sync result was verified. | No direct case evidence. Dependencies: B01, B04 |
| UAT-S10-01 / S10 / NOT RUN: Automatically synchronise valid pending attendance | No case execution recorded. No authentic offline capture, timing/tamper/replay processing or sync result was verified. | No direct case evidence. Dependencies: B01, B04 |
| UAT-S10-02 / S10 / NOT RUN: Explain a failed sync | No case execution recorded. No authentic offline capture, timing/tamper/replay processing or sync result was verified. | No direct case evidence. Dependencies: B01, B04 |

<!-- pagebreak -->

### Acceptance cases 13-18

| Case / requirement / status | Actual result and remaining gap | Partial methods / dependencies |
| --- | --- | --- |
| UAT-S11-01 / S11 / NOT RUN: Credit an eligible verified attendance once | Own profile read and stored-total rendering passed; own participant count was zero. This does not verify the case-specific award, eligibility, incomplete status or removal reason. | LIVE-PB-PROFILE-01, LIVE-PB-PROFILE-02, LIVE-PB-HISTORY-01. Dependencies: B01, B03 |
| UAT-S11-02 / S11; X6 / NOT RUN: Missing checkout stays Incomplete with no award | Own profile read and stored-total rendering passed; own participant count was zero. This does not verify the case-specific award, eligibility, incomplete status or removal reason. | LIVE-PB-PROFILE-01, LIVE-PB-PROFILE-02, LIVE-PB-HISTORY-01. Dependencies: B01, B03 |
| UAT-S11-03 / S11 / NOT RUN: Reject a stay just below the default minimum | Own profile read and stored-total rendering passed; own participant count was zero. This does not verify the case-specific award, eligibility, incomplete status or removal reason. | LIVE-PB-PROFILE-01, LIVE-PB-PROFILE-02, LIVE-PB-HISTORY-01. Dependencies: B01, B03 |
| UAT-S11-04 / S11 / NOT RUN: Award points at exactly the default minimum | Own profile read and stored-total rendering passed; own participant count was zero. This does not verify the case-specific award, eligibility, incomplete status or removal reason. | LIVE-PB-PROFILE-01, LIVE-PB-PROFILE-02, LIVE-PB-HISTORY-01. Dependencies: B01, B03 |
| UAT-S11-05 / S11 / NOT RUN: Respect a club-defined minimum instead of defaulting to 20 minutes | Own profile read and stored-total rendering passed; own participant count was zero. This does not verify the case-specific award, eligibility, incomplete status or removal reason. | LIVE-PB-PROFILE-01, LIVE-PB-PROFILE-02, LIVE-PB-HISTORY-01. Dependencies: B01, B03 |
| UAT-S12-01 / S12 / NOT RUN: Student sees removed points and the reason | Own profile read and stored-total rendering passed; own participant count was zero. This does not verify the case-specific award, eligibility, incomplete status or removal reason. | LIVE-PB-PROFILE-01, LIVE-PB-PROFILE-02, LIVE-PB-HISTORY-01. Dependencies: B01, B03 |

<!-- pagebreak -->

### Acceptance cases 19-24

| Case / requirement / status | Actual result and remaining gap | Partial methods / dependencies |
| --- | --- | --- |
| UAT-C4-01 / C4 / NOT RUN: Display and rotate a full-screen QR every 10 seconds | Committee entry prerequisite failed in a direct-hosted component. No authenticated projector/session/offline QR journey was executed. | RDY-PB-03. Dependencies: B02, B04. Finding: PB-F02 |
| UAT-C4-02 / C4 / NOT RUN: Mirror and scan a readable projector QR | Committee entry prerequisite failed in a direct-hosted component. No authenticated projector/session/offline QR journey was executed. | RDY-PB-03. Dependencies: B02, B04. Finding: PB-F02 |
| UAT-C5-01 / C5 / NOT RUN: Keep prepared event QR rotating offline | Committee entry prerequisite failed in a direct-hosted component. No authenticated projector/session/offline QR journey was executed. | RDY-PB-03. Dependencies: B02, B04. Finding: PB-F02 |
| UAT-C5-02 / C5 / NOT RUN: Block unprepared event projector mode offline | Committee entry prerequisite failed in a direct-hosted component. No authenticated projector/session/offline QR journey was executed. | RDY-PB-03. Dependencies: B02, B04. Finding: PB-F02 |
| UAT-C6-01 / C6 / NOT RUN: Update the live attendance count | Production count query passed on local synthetic records. Automatic UI updates following genuine accepted attendance and update latency were not tested. | LOCAL-PB-C6-01, RDY-PB-03. Dependencies: B01, B02. Finding: PB-F02 |
| UAT-C7-01 / C7; X6 / NOT RUN: Committee completes a forgotten checkout | Two callback component checks and seven local persistence/connected-editor checks passed. No deployed committee authorization or genuine forgotten-checkout journey was executed. | UI-PB-C7-01, UI-PB-C7-02, LOCAL-PB-C7-01, LOCAL-PB-C7-02, LOCAL-PB-C7-03, LOCAL-PB-C7-04, LOCAL-PB-C7-05, LOCAL-PB-C7-06, LOCAL-PB-C7-07. Dependencies: B02, B03 |

<!-- pagebreak -->

### Acceptance cases 25-30

| Case / requirement / status | Actual result and remaining gap | Partial methods / dependencies |
| --- | --- | --- |
| UAT-A2-01 / A2 / NOT RUN: Append a reversing ledger entry and update the total | No case execution recorded. No controlled reversal, anomaly classification, review-list or repeated-failure processing fixture was exercised. | No direct case evidence. Dependencies: B03, B06 |
| UAT-A4-01 / A4 / NOT RUN: Flag a network anomaly for review instead of automatically rejecting it | No case execution recorded. No controlled reversal, anomaly classification, review-list or repeated-failure processing fixture was exercised. | No direct case evidence. Dependencies: B03, B06 |
| UAT-A4-02 / A4 / NOT RUN: Show repeatedly failed attendance and its reasons in the review list | No case execution recorded. No controlled reversal, anomaly classification, review-list or repeated-failure processing fixture was exercised. | No direct case evidence. Dependencies: B03, B06 |
| UAT-X2-01 / X2 / NOT RUN: Reject an expired forwarded QR image | No case execution recorded. No authentic offline capture, timing/tamper/replay processing or sync result was verified. | No direct case evidence. Dependencies: B01, B04 |
| UAT-X2-02 / X2 / NOT RUN: Recheck QR validity after biometric verification | No case execution recorded. No authentic offline capture, timing/tamper/replay processing or sync result was verified. | No direct case evidence. Dependencies: B01, B04 |
| UAT-X3-01 / X3 / NOT RUN: Late capture is rejected even when syncing later | No case execution recorded. No authentic offline capture, timing/tamper/replay processing or sync result was verified. | No direct case evidence. Dependencies: B01, B04 |

<!-- pagebreak -->

### Acceptance cases 31-36

| Case / requirement / status | Actual result and remaining gap | Partial methods / dependencies |
| --- | --- | --- |
| UAT-X4-01 / X4 / NOT RUN: Reject altered sealed attendance data | No case execution recorded. No authentic offline capture, timing/tamper/replay processing or sync result was verified. | No direct case evidence. Dependencies: B01, B04 |
| UAT-X5-01 / X5 / NOT RUN: Ignore duplicate attendance and prevent repeated awards | No case execution recorded. No authentic offline capture, timing/tamper/replay processing or sync result was verified. | No direct case evidence. Dependencies: B01, B04 |
| UAT-X7-01 / X7; S9 / NOT RUN: Reject an upload after the three-month deadline | No case execution recorded. No authentic offline capture, timing/tamper/replay processing or sync result was verified. | No direct case evidence. Dependencies: B01, B04 |
| UAT-C11-01 / C11 / NOT RUN: Committee opens and closes attendance by showing or hiding the QR | Committee entry prerequisite failed in a direct-hosted component. No authenticated projector/session/offline QR journey was executed. | RDY-PB-03. Dependencies: B02, B04. Finding: PB-F02 |
| UAT-O3-01 / O3 / NOT RUN: Show club statistics across events and periods | Controlled month navigation passed. Club participant-count check failed (five bookings versus three attended); expected metric needs confirmation. Authenticated aggregate journey not executed. | UI-PB-O3-03, UI-PB-O3-04. Dependencies: B02, B05. Finding: PB-O01 |
| UAT-O3-02 / O3 / NOT RUN: Show the correct views, sign-ups and participants for one event | Controlled event-statistics UI passed for 12 views, five sign-ups and three attended, and for empty data. Authenticated retrieval and the complete committee journey were not executed. | UI-PB-O3-01, UI-PB-O3-02. Dependencies: B02, B05 |

<!-- pagebreak -->

## 5. Supplementary method outcomes

All methods below executed on 11 December against c83f0b0. E01 = local transcript; E02 = live transcript. MDP-PROFILE IDs are reporting aliases, not new Person B tests. Full class/method names and metadata are preserved in method-results.csv.

| ID / layer / author | Class and exact method | Result / evidence / finding |
| --- | --- | --- |
| RDY-PB-02 / Local instrumentation / Person B | PersonBReadinessTest#profileTab_opensProfileAndExplainsMissingLogin | Passed / E01 |
| RDY-PB-01 / Local instrumentation / Person B | PersonBReadinessTest#scanTab_doesNotStopAtComingSoon | Failed / E01 / PB-F01 |
| RDY-PB-03 / Local instrumentation / Person B | PersonBReadinessTest#committeeAttendance_doesNotStopAtComingSoon | Failed / E01 / PB-F02 |
| UI-PB-O3-04 / Local instrumentation / Person B | PersonBStatisticsAndAttendanceUiTest#clubStatistics_countsAttendedStudentsRatherThanEverySignup | Failed / E01 / PB-O01 |
| UI-PB-O3-01 / Local instrumentation / Person B | PersonBStatisticsAndAttendanceUiTest#eventStatistics_showsViewsSignupsAndActualParticipants | Passed / E01 |
| UI-PB-C7-01 / Local instrumentation / Person B | PersonBStatisticsAndAttendanceUiTest#attendanceEditor_forwardsCheckoutAndClosesAfterSuccessfulCallback | Passed / E01 |
| UI-PB-O3-03 / Local instrumentation / Person B | PersonBStatisticsAndAttendanceUiTest#clubStatistics_monthNavigationChangesEventCount | Passed / E01 |
| UI-PB-O3-02 / Local instrumentation / Person B | PersonBStatisticsAndAttendanceUiTest#eventStatistics_emptyDataShowsZeroCounts | Passed / E01 |
| UI-PB-C7-02 / Local instrumentation / Person B | PersonBStatisticsAndAttendanceUiTest#attendanceEditor_keepsDialogAndExplainsRejectedSave | Passed / E01 |
| LOCAL-PB-C7-02 / Local instrumentation / Person B | PersonBLocalAttendancePersistenceTest#newParticipant_createsIdentifiedAttendanceWithServerTimestamp | Passed / E01 |
| LOCAL-PB-C7-04 / Local instrumentation / Person B | PersonBLocalAttendancePersistenceTest#repeatedSave_hasOneRowAndReaderReturnsLatestCheckout | Passed / E01 |
| LOCAL-PB-C7-01 / Local instrumentation / Person B | PersonBLocalAttendancePersistenceTest#updateExistingBooking_persistsTimesAndPreservesMetadata | Passed / E01 |
| LOCAL-PB-C6-01 / Local instrumentation / Person B | PersonBLocalAttendancePersistenceTest#attendedCount_excludesOtherEventsAndUnattendedBookings | Passed / E01 |
| LOCAL-PB-C7-03 / Local instrumentation / Person B | PersonBLocalAttendancePersistenceTest#clearingCheckout_removesPreviouslyStoredTimestamp | Passed / E01 |

<!-- pagebreak -->

## 5. Supplementary method outcomes (continued)

All methods below executed on 11 December against c83f0b0. E01 = local transcript; E02 = live transcript. MDP-PROFILE IDs are reporting aliases, not new Person B tests. Full class/method names and metadata are preserved in method-results.csv.

| ID / layer / author | Class and exact method | Result / evidence / finding |
| --- | --- | --- |
| LOCAL-PB-C7-05 / Local instrumentation / Person B | PersonBLocalAttendanceUiTest#validCheckout_persistsAndReloadsOnConnectedPage | Passed / E01 |
| LOCAL-PB-C7-07 / Local instrumentation / Person B | PersonBLocalAttendanceUiTest#checkoutBeforeCheckin_keepsEditorAndStoredCheckin | Passed / E01 |
| LOCAL-PB-C7-06 / Local instrumentation / Person B | PersonBLocalAttendanceUiTest#invalidCheckout_keepsEditorAndDoesNotWriteTimestamp | Passed / E01 |
| MDP-PROFILE-01 / Local instrumentation / MDP | ProfileContentTest#sectionTitles_openTheirOwnSeeAll | Passed / E01 |
| MDP-PROFILE-02 / Local instrumentation / MDP | ProfileContentTest#error | Passed / E01 |
| MDP-PROFILE-03 / Local instrumentation / MDP | ProfileContentTest#loadingScreen | Passed / E01 |
| MDP-PROFILE-04 / Local instrumentation / MDP | ProfileContentTest#showsStudentDetails | Passed / E01 |
| MDP-PROFILE-05 / Local instrumentation / MDP | ProfileContentTest#noEventsYet | Passed / E01 |
| LIVE-PB-LOGIN-01 / Live student / Person B | PersonBLiveStudentReadOnlyTest#student01_loginUi_createsStudentSession | Passed / E02 |
| LIVE-PB-PROFILE-01 / Live student / Person B | PersonBLiveStudentReadOnlyTest#student02_ownProfile_isReadableFromServer | Passed / E02 |
| LIVE-PB-PROFILE-02 / Live student / Person B | PersonBLiveStudentReadOnlyTest#student03_profileUi_matchesPersistedPointsAndEventTotals | Passed / E02 |
| LIVE-PB-HISTORY-01 / Live student / Person B | PersonBLiveStudentReadOnlyTest#student04_participantReader_matchesServerScopedRecordCount | Passed / E02 |
| LIVE-PB-SCAN-01 / Live student / Person B | PersonBLiveStudentReadOnlyTest#student05_authenticatedScan_doesNotStopAtComingSoon | Failed / E02 / PB-F01 |

<!-- pagebreak -->

## 6. Evidence index and provenance

All paths below are relative to person-b/latest-main/overlay. The two instrumentation transcripts, three unit-result XML files and all seven source/build entries (six Kotlin files plus the test build file) matched their previously recorded SHA-256 values. The remaining supporting files were hashed for this index. No raw run was edited.

**E01 - Local instrumentation transcript**

[latest-main-Local-20261211-203242-instrumentation.txt](https://github.com/sanju470/s-CPD-Android-application/blob/person-b/person-b/latest-main/overlay/docs/qa/evidence/latest-main-Local-20261211-203242-instrumentation.txt)

SHA-256: `c0b72645c3d429c121d3ad6120155c814293519ceb71fd0023473742706c624c`

**E02 - Credential-redacted live transcript**

[latest-main-StudentReadOnly-20261211-203050-instrumentation.txt](https://github.com/sanju470/s-CPD-Android-application/blob/person-b/person-b/latest-main/overlay/docs/qa/evidence/latest-main-StudentReadOnly-20261211-203050-instrumentation.txt)

SHA-256: `ab8ea9a3175121314c61998aeb0de05e93020f3bec5f7ac259dafd3642396954`

**E03 - Structured run results and source hashes**

[latest-main-2026-12-11.json](https://github.com/sanju470/s-CPD-Android-application/blob/person-b/person-b/latest-main/overlay/docs/qa/evidence/latest-main-2026-12-11.json)

SHA-256: `d531a1e6488dfdfaa533df5155b6a08b5a61a5bc2b97d2fa0f676fe4aa3e4126`

**E04 - Build transcript**

[latest-main-build-2026-12-11.txt](https://github.com/sanju470/s-CPD-Android-application/blob/person-b/person-b/latest-main/overlay/docs/qa/evidence/latest-main-build-2026-12-11.txt)

SHA-256: `707becdeb1bc9e30efdfc2f7474a6269c64ccfed1253755195d9679a52523f49`

**E05 - Local run environment**

[latest-main-Local-20261211-203242-environment.json](https://github.com/sanju470/s-CPD-Android-application/blob/person-b/person-b/latest-main/overlay/docs/qa/evidence/latest-main-Local-20261211-203242-environment.json)

SHA-256: `0fa7c4195a294965a0f73776141de4462fb0598efb42042acddbaa62a5b61507`

**E06 - Live run environment**

[latest-main-StudentReadOnly-20261211-203050-environment.json](https://github.com/sanju470/s-CPD-Android-application/blob/person-b/person-b/latest-main/overlay/docs/qa/evidence/latest-main-StudentReadOnly-20261211-203050-environment.json)

SHA-256: `643f78a2459fcb7865e8ee3fca4692f847a92b5f2d8a966005f38c9ad40eb426`

**E07 - com.example.myapplication.ClubStatisticsTest unit XML (MDP)**

[latest-main-2026-12-11-TEST-com.example.myapplication.ClubStatisticsTest.xml](https://github.com/sanju470/s-CPD-Android-application/blob/person-b/person-b/latest-main/overlay/docs/qa/evidence/latest-main-2026-12-11-TEST-com.example.myapplication.ClubStatisticsTest.xml)

SHA-256: `903093506fa6aacd2980bb4704b89fd32a9b0d91ef73c1f41df03aaf553212c4`

**E08 - com.example.myapplication.events.EventStatisticsTest unit XML (MDP)**

[latest-main-2026-12-11-TEST-com.example.myapplication.events.EventStatisticsTest.xml](https://github.com/sanju470/s-CPD-Android-application/blob/person-b/person-b/latest-main/overlay/docs/qa/evidence/latest-main-2026-12-11-TEST-com.example.myapplication.events.EventStatisticsTest.xml)

SHA-256: `400c62efb11958ac3c7fe27a158500a77d4022ab9b05f16f6fa7cd74b792cec9`

**E09 - com.example.myapplication.events.ParticipationTest unit XML (MDP)**

[latest-main-2026-12-11-TEST-com.example.myapplication.events.ParticipationTest.xml](https://github.com/sanju470/s-CPD-Android-application/blob/person-b/person-b/latest-main/overlay/docs/qa/evidence/latest-main-2026-12-11-TEST-com.example.myapplication.events.ParticipationTest.xml)

SHA-256: `bfddfb7d69bc74e36ba02a0bdeaac6c722dce1fa09d96e9888d897e5e76ebaff`

<!-- pagebreak -->

## 7. Quality conclusion and group-report assembly

The available record supports selected rendering, authentication/read and local persistence behaviours only. It does not demonstrate acceptance of complete attendance, offline synchronisation, point awarding/reversal or suspicious-record processing. Retain both entry failures and the candidate statistics discrepancy, with their distinct scopes. Missing functionality/setup must be reported transparently rather than replaced by mocked success. No conclusion is made about untested behaviour on d23571a or a later build.

Before a combined submission, agree the assessed snapshot and reconcile any newer-build evidence; obtain Person A's matching source, runner and raw evidence; correct and rerun the callback-timeout-sensitive role test with role-verified fixtures or document the unresolved limitation; resolve C12/O1/O2 ownership; then merge both partners' case-level records and failure reports. Keep build/layer/run counts separate. Do not sum Person A's claimed passes with the 36 unexecuted Person B journeys or the 58 MDP unit checks.

Person B's contribution and case records are ready for assembly for the recorded c83f0b0 snapshot. They remain an honest incomplete acceptance record. Person A results and group-wide conclusions are pending integration. The shared test-plan PDF, Kotlin sources and final combined report PDF must ultimately be assembled into the named coursework ZIP. Confirm the Moodle deadline and actual SQA/MDP group IDs before naming/uploading it.
