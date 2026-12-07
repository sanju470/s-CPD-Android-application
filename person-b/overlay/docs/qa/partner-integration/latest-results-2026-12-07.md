# Latest verified QA results: 7 December 2026

MDP application: `17f35ee6ec92dfde5d072bbf3845fa5acb9f6fd6`. Partner: `Person-A` / `4c2cdef`. Android app and test APKs compiled successfully on Medium_Phone_API_37.0 / emulator-5554.

**Latest outcomes: 37 passed, 4 failed, 2 skipped across 43 distinct methods.** This combines one completed full baseline (34/7/2), a five-method retest (3/2/0), and a final rejection-comment retest (1/0/0). It is not a new single 43-method execution. The initial startup ANR completed no methods and is excluded.

| Area | Passed | Failed | Skipped |
|---|---:|---:|---:|
| Partner Person A | 26 | 1 | 2 |
| Person B | 6 | 3 | 0 |
| Existing MDP profile regression | 5 | 0 | 0 |

## Remaining failures

1. Student scan opens **Check In Coming soon**. Existing attendance entry blocker remains open.
2. Approved committee event's Attendance footer opens **Attendance Coming soon**. The first baseline fixture had a missing clubId; after repairing the fixture, the retest confirms the actual placeholder.
3. S13 reminder rule: requirement/test expects **one hour**, production rule returns **30 minutes**. This is a timing-rule failure, not evidence about OS notification delivery.
4. O3 club statistics: five bookings, only three marked attended; club summary reports five participants while event statistics reports three. **Candidate discrepancy pending MDP confirmation of what the club metric should mean.**

## What passed and what remains untested

The six new Person B checks produced five passes: event statistics with non-empty/empty data, month navigation, and attendance-editor success/error handling. The sixth exposed the club participant-count discrepancy. Existing profile readiness passed too.

Two security/device checks are explicit assumption-only skipped markers, not implemented successful security tests. Controlled callbacks and direct-hosted screens do not establish Firebase persistence, permissions, concurrent bookings, biometrics, offline sync, awards or reversals. The 36 full Person B acceptance journeys remain Not run; these results provide partial UI/calculation coverage for C7/O3.

## Harness repairs verified by retest

- Search fixture: acoustic-event description inadvertently contained robotics. Corrected the fixture description; case-insensitive search test now passes.
- Club-filter selector: disambiguated the toggle row from an event card with the same club name; passes.
- Rejection reason: current details UI shows a separate Comments label and reason value. Updated the selector to the actual reason and scrolled into view; passes without changing the requirement.
- Committee fixture: supplied the event's clubId, then retained the no-placeholder assertion; correctly fails on the actual product placeholder.
- Reminder cancellation: non-empty WorkManager state is awaited; unique fixture event ID avoids interference. Retest passes.

No MDP application source was changed. Original partner files, imported hashes, baseline hashes and final source hashes are preserved separately. The earlier targeted run used the intermediate outdated rejection-label selector; its final correction was verified in the one-method retest.

## Evidence

- [Baseline results and failure stacks](combined-execution-2026-12-07.md)
- [Five-method retest transcript](../evidence/targeted-2026-12-07-instrumentation.txt)
- [Final rejection-comment retest transcript](../evidence/rejection-retest-2026-12-07-instrumentation.txt)
- [Structured latest results and transcript hashes](../evidence/latest-combined-2026-12-07.json)
- [Final test source hashes](final-source-inventory-2026-12-07.json)

## Latest result per method

| Owner | Method | Latest outcome | Evidence run |
|---|---|---|---|
| Person A | uat_S1_02_emptyEmail_showsErrorAndStaysOnLogin | Passed | combined-2026-12-07-retry-instrumentation.txt |
| Person A | uat_S1_03_emptyPassword_showsErrorAndStaysOnLogin | Passed | combined-2026-12-07-retry-instrumentation.txt |
| Person A | uat_S2_01_onlyApprovedEventsAreVisibleOnDiscover | Passed | combined-2026-12-07-retry-instrumentation.txt |
| Person A | uat_S2_02_filterByEventName_matchesCaseInsensitive | Passed | targeted-2026-12-07-instrumentation.txt |
| Person A | uat_S2_06_noMatchingSearch_showsEmptyState | Passed | combined-2026-12-07-retry-instrumentation.txt |
| Person A | uat_S2_03_filterByClub_showsOnlySelectedClubEvents | Passed | targeted-2026-12-07-instrumentation.txt |
| Person A | uat_S3_03_lastSeatBoundary_transitionsEventToFull | Passed | combined-2026-12-07-retry-instrumentation.txt |
| Person A | uat_S5_01_fullEvent_showsDisabledFullButtonInsteadOfSignUp | Passed | combined-2026-12-07-retry-instrumentation.txt |
| Person A | uat_S3_01_signUp_updatesToSignedUpStateAndDecrementsAvailableSeats | Passed | combined-2026-12-07-retry-instrumentation.txt |
| Person A | uat_S5_02_seatBecomesAvailable_restoresEnabledSignUpButton | Passed | combined-2026-12-07-retry-instrumentation.txt |
| Person A | uat_S4_01_cancelBooking_restoresSignUpButtonAndSeatCount | Passed | combined-2026-12-07-retry-instrumentation.txt |
| Person A | uat_S4_02_cancelAfterAttended_displaysErrorAndKeepsBooking | Passed | combined-2026-12-07-retry-instrumentation.txt |
| Person A | uat_S3_02_alreadySignedUp_hidesSignUpAndShowsCancel | Passed | combined-2026-12-07-retry-instrumentation.txt |
| Person A | uat_C10_02_approvedEvent_hidesEditButtonAndAllowsCancelOnly | Passed | combined-2026-12-07-retry-instrumentation.txt |
| Person A | uat_C2_02_rejectedEvent_showsAdminReasonAndResubmitOption | Passed | rejection-retest-2026-12-07-instrumentation.txt |
| Person A | uat_C1_01_validSubmission_showsPendingApprovalStatus | Passed | combined-2026-12-07-retry-instrumentation.txt |
| Person A | uat_C1_02_missingRequiredFields_highlightsErrorsAndBlocksSubmit | Passed | combined-2026-12-07-retry-instrumentation.txt |
| Person A | uat_C3_01_cancelApprovedEvent_requiresConfirmationBeforeCancelling | Passed | combined-2026-12-07-retry-instrumentation.txt |
| Person A | uat_C2_03_resubmitButton_invokesResubmitCallback | Passed | combined-2026-12-07-retry-instrumentation.txt |
| Person A | uat_C1_03_endTimeBeforeStartTime_showsErrorAndBlocksSubmit | Passed | combined-2026-12-07-retry-instrumentation.txt |
| Person A | uat_C2_01_clubEventsPage_displaysAllStatusGroups | Passed | combined-2026-12-07-retry-instrumentation.txt |
| Person A | uat_C10_01_pendingEvent_showsEditButtonAndAllowsEditing | Passed | combined-2026-12-07-retry-instrumentation.txt |
| Person A | uat_C1_04_missingEpf_showsErrorAndBlocksSubmit | Passed | combined-2026-12-07-retry-instrumentation.txt |
| Person A | uat_C9_02_sessionApi_treatsPermissionDeniedAsInvalidSession | Passed | combined-2026-12-07-retry-instrumentation.txt |
| Person A | uat_C8_01_committeeEventView_hasNoApproveOrRejectControls | Passed | combined-2026-12-07-retry-instrumentation.txt |
| Person A | uat_S13_03_cancelBooking_cancelsScheduledWorkManagerReminders | Passed | targeted-2026-12-07-instrumentation.txt |
| Person A | uat_S13_01_reminderRule_mustScheduleOneHourBeforeBookedEvent | Failed | combined-2026-12-07-retry-instrumentation.txt |
| Person A | uat_S1_05_deviceEnrolment_blockedByMissingFeature | Skipped | combined-2026-12-07-retry-instrumentation.txt |
| Person A | uat_X1_01_unregisteredPhoneCheckIn_blockedByMissingFeature | Skipped | combined-2026-12-07-retry-instrumentation.txt |
| Person B | clubStatistics_countsAttendedStudentsRatherThanEverySignup | Failed | combined-2026-12-07-retry-instrumentation.txt |
| Person B | eventStatistics_showsViewsSignupsAndActualParticipants | Passed | combined-2026-12-07-retry-instrumentation.txt |
| Person B | attendanceEditor_forwardsCheckoutAndClosesAfterSuccessfulCallback | Passed | combined-2026-12-07-retry-instrumentation.txt |
| Person B | clubStatistics_monthNavigationChangesEventCount | Passed | combined-2026-12-07-retry-instrumentation.txt |
| Person B | eventStatistics_emptyDataShowsZeroCounts | Passed | combined-2026-12-07-retry-instrumentation.txt |
| Person B | attendanceEditor_keepsDialogAndExplainsRejectedSave | Passed | combined-2026-12-07-retry-instrumentation.txt |
| Person B | profileTab_opensProfileAndExplainsMissingLogin | Passed | combined-2026-12-07-retry-instrumentation.txt |
| Person B | scanTab_doesNotStopAtComingSoon | Failed | combined-2026-12-07-retry-instrumentation.txt |
| Person B | committeeAttendance_doesNotStopAtComingSoon | Failed | targeted-2026-12-07-instrumentation.txt |
| Existing MDP profile | sectionTitles_openTheirOwnSeeAll | Passed | combined-2026-12-07-retry-instrumentation.txt |
| Existing MDP profile | error | Passed | combined-2026-12-07-retry-instrumentation.txt |
| Existing MDP profile | loadingScreen | Passed | combined-2026-12-07-retry-instrumentation.txt |
| Existing MDP profile | showsStudentDetails | Passed | combined-2026-12-07-retry-instrumentation.txt |
| Existing MDP profile | noEventsYet | Passed | combined-2026-12-07-retry-instrumentation.txt |
