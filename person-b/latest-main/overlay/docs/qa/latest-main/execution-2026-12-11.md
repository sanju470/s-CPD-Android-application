# Latest-main execution report — 11 December 2026

Source: `c83f0b05083daff85028fdef72b7d8e391bea9aa`. Latest public main was fetched and pinned at the user's request; no confirmed release-candidate agreement is inferred. Device: Medium_Phone_API_37.0 / emulator-5554. Application Kotlin is unchanged; test-only build configuration is documented in README.

## Verified outcomes

Local run: **19 passed / 3 failed / 0 skipped across 22 methods**, 78.659 seconds. Live student run: **4 passed / 1 failed / 0 skipped across 5 methods**, 39.194 seconds. Existing unit regression: **58 passed / 0 failed / 0 skipped**. These are separate test layers, not 85 full UAT passes.

All five production-manager/local-database checks and three real connected-editor checks passed after the schema/API port. Five existing MDP profile checks passed. Event statistics, month navigation and editor callback checks passed; club participant interpretation still yields the known candidate discrepancy.

The provided student account works with Firebase Auth and createSession. Own profile read and UI persisted-total consistency passed. The production participant reader matches a server-scoped query returning **zero rows**. No authentic completed attendance/award/reversal history is available, so the live results do not establish points eligibility/calculation or history correctness. Only aggregated fixture availability is recorded; no email, password, user name, UID, session ID or profile screenshot is published.

## Remaining failures

1. RDY-PB-01: signed-out/direct-hosted student Scan shows **Scan Attendance Coming soon**.
2. RDY-PB-03: direct-hosted committee event Attendance shows **Attendance Coming soon**. This is not authenticated committee permission coverage.
3. UI-PB-O3-04: a synthetic dataset has 5 bookings, 3 attended flags; club summary still counts 5 as participants. The expected interpretation of 3 remains pending MDP confirmation, so treat this as a candidate metric discrepancy.
4. LIVE-PB-SCAN-01: after a real student login/session, the scanner still shows **Scan Attendance Coming soon**. This corroborates the entry blocker and is not a separate new scanner defect.

These four failed methods map to the existing attendance-entry blocker and participant-metric question. They do not justify changing the application or test expectations solely to get a green suite.

## Build and harness history

The clean initial instrumentation build failed because latest main omitted androidTestImplementation(platform(libs.androidx.compose.bom)), leaving ui-test-junit4 without a resolved version. Restoring that instrumentation-only dependency and retaining the opt-in local runner produced a successful app/test/unit build in 3m 48s. No production functionality was patched.

The first private-input harness attempt read stdin after Gradle had consumed it; the next hit a Windows PowerShell 5.1 ProcessStartInfo API difference. Both stopped before instrumentation/account login. Input is now captured before launching children, and the unsupported property is removed. The completed live run used the corrected script and the already built normal-runner APK. The completed local run built/installed with the local runner. Neither completed instrumentation run was a startup retry; both finished all intended methods.

Login necessarily creates a server auth session. Cleanup requested revocation of the suite's current session, signed out locally, cleared saved session state and deleted private credentials; the private file's absence was independently checked afterward. No shared booking, event, attendance, user-profile or points record was created/edited/deleted. All fixture writes occurred in demo-sqa-local. The local service was stopped after testing.

## Method-level evidence

| Layer | Class | Method | Outcome |
|---|---|---|---|
| Local | PersonBReadinessTest | profileTab_opensProfileAndExplainsMissingLogin | Passed |
| Local | PersonBReadinessTest | scanTab_doesNotStopAtComingSoon | Failed |
| Local | PersonBReadinessTest | committeeAttendance_doesNotStopAtComingSoon | Failed |
| Local | PersonBStatisticsAndAttendanceUiTest | clubStatistics_countsAttendedStudentsRatherThanEverySignup | Failed |
| Local | PersonBStatisticsAndAttendanceUiTest | eventStatistics_showsViewsSignupsAndActualParticipants | Passed |
| Local | PersonBStatisticsAndAttendanceUiTest | attendanceEditor_forwardsCheckoutAndClosesAfterSuccessfulCallback | Passed |
| Local | PersonBStatisticsAndAttendanceUiTest | clubStatistics_monthNavigationChangesEventCount | Passed |
| Local | PersonBStatisticsAndAttendanceUiTest | eventStatistics_emptyDataShowsZeroCounts | Passed |
| Local | PersonBStatisticsAndAttendanceUiTest | attendanceEditor_keepsDialogAndExplainsRejectedSave | Passed |
| Local | PersonBLocalAttendancePersistenceTest | newParticipant_createsIdentifiedAttendanceWithServerTimestamp | Passed |
| Local | PersonBLocalAttendancePersistenceTest | repeatedSave_hasOneRowAndReaderReturnsLatestCheckout | Passed |
| Local | PersonBLocalAttendancePersistenceTest | updateExistingBooking_persistsTimesAndPreservesMetadata | Passed |
| Local | PersonBLocalAttendancePersistenceTest | attendedCount_excludesOtherEventsAndUnattendedBookings | Passed |
| Local | PersonBLocalAttendancePersistenceTest | clearingCheckout_removesPreviouslyStoredTimestamp | Passed |
| Local | PersonBLocalAttendanceUiTest | validCheckout_persistsAndReloadsOnConnectedPage | Passed |
| Local | PersonBLocalAttendanceUiTest | checkoutBeforeCheckin_keepsEditorAndStoredCheckin | Passed |
| Local | PersonBLocalAttendanceUiTest | invalidCheckout_keepsEditorAndDoesNotWriteTimestamp | Passed |
| Local | ProfileContentTest | sectionTitles_openTheirOwnSeeAll | Passed |
| Local | ProfileContentTest | error | Passed |
| Local | ProfileContentTest | loadingScreen | Passed |
| Local | ProfileContentTest | showsStudentDetails | Passed |
| Local | ProfileContentTest | noEventsYet | Passed |
| Live student | PersonBLiveStudentReadOnlyTest | student01_loginUi_createsStudentSession | Passed |
| Live student | PersonBLiveStudentReadOnlyTest | student02_ownProfile_isReadableFromServer | Passed |
| Live student | PersonBLiveStudentReadOnlyTest | student03_profileUi_matchesPersistedPointsAndEventTotals | Passed |
| Live student | PersonBLiveStudentReadOnlyTest | student04_participantReader_matchesServerScopedRecordCount | Passed |
| Live student | PersonBLiveStudentReadOnlyTest | student05_authenticatedScan_doesNotStopAtComingSoon | Failed |

## Unit regression

| MDP-authored class | Passed | Raw evidence |
|---|---:|---|
| com.example.myapplication.ClubStatisticsTest | 24 | [latest-main-2026-12-11-TEST-com.example.myapplication.ClubStatisticsTest.xml](../evidence/latest-main-2026-12-11-TEST-com.example.myapplication.ClubStatisticsTest.xml) |
| com.example.myapplication.events.EventStatisticsTest | 26 | [latest-main-2026-12-11-TEST-com.example.myapplication.events.EventStatisticsTest.xml](../evidence/latest-main-2026-12-11-TEST-com.example.myapplication.events.EventStatisticsTest.xml) |
| com.example.myapplication.events.ParticipationTest | 8 | [latest-main-2026-12-11-TEST-com.example.myapplication.events.ParticipationTest.xml](../evidence/latest-main-2026-12-11-TEST-com.example.myapplication.events.ParticipationTest.xml) |

## Raw runs and provenance

- [Local instrumentation](../evidence/latest-main-Local-20261211-203242-instrumentation.txt)
- [Credential-redacted live instrumentation](../evidence/latest-main-StudentReadOnly-20261211-203050-instrumentation.txt)
- [Successful build transcript](../evidence/latest-main-build-2026-12-11.txt)
- [Structured outcomes, metadata and source/transcript hashes](../evidence/latest-main-2026-12-11.json)

Historical 17f35ee/b285e68 results remain dated evidence. The 36 full acceptance designs have not been completed as full journeys; the current plan now links the appropriate partial evidence and blockers. The student's empty participant query is a verified read, not a passed award/history scenario.
