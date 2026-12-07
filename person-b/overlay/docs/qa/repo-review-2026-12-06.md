# Repository and test readiness: 6 December 2026

Working snapshot: `26f2d02c360112acab6b56e99910337faa9b4ca0`, public main, commit time 6 December 2026 17:12:47 UTC+8. Previous tested snapshot: `e3e67e76c94188fc6664b941c5f84c66de912119`.

15 new commits are reachable from main; 67 files changed. The local testing branch was fast-forwarded, retaining the SQA test source and documentation. No open PR or published release was returned by the repository API. This public snapshot has not been confirmed by MDP as the assessment release candidate.

## Changes present in source

| Area | Observed change | Testing implication |
|---|---|---|
| Discover/events | Discover, event detail/See all pages; signup/cancellation transactions and capacity checks | Person A has more UI/business flows to test once accounts/data are available. |
| Profile | Actual registered/attended event lists and detail links; role/club switching; existing stored points total | More profile UI can be exercised, but displaying a stored points number does not demonstrate point-award correctness. |
| Memberships | Club member/committee relationships and management | Person A should review updated role/membership assumptions and C12 coverage. |
| Sessions | Keystore/session storage, session API calls and server functions | Authentication/session code was added. It is not attendance signing/verification or an attendance ledger. |
| Notifications | In-app notifications and WorkManager event reminders | WorkManager's presence is for reminders; no attendance-sync worker was found in the inspected source. |
| Student scanning | MainApp student route calls ComingSoon("Check In") | S7/S8/S9 remain dependent on an unimplemented entry point. |
| Committee attendance | MainApp committee route calls ComingSoon("Attendance") | C4/C5/C7/C11 cannot yet be exercised through this route. |
| Points processing | Profile reads scpd_points; no attendance award/reversal or PointLedger implementation was identified | S11/S12/A2 and replay/award cases cannot be established from profile rendering. |

Relevant source: `ui/mainApp.kt`, `ui/user/Profile.kt`, `participations/ParticipationManager.kt`, `notifications/EventReminders.kt`, and `functions/index.js`.

The old scan assertion matched one exact placeholder title. The new app changed both the title and MainApp's required role argument. SQA readiness tests were adapted to pass an explicit role and reject any coming-soon placeholder, preventing an accidental pass from a text rename. A separate committee entry-point readiness check was added. Application code was not altered to make tests pass.

## What can proceed

- Building and running current component/readiness checks without production credentials.
- Profile UI tests using explicitly supplied sample data, recorded as component coverage.
- Updating the shared plan and report with the current source snapshot and actual readiness evidence.
- Coordinating Person A's new event/membership/reminder test scope.

## What is still needed for full Person B UATs

Atif confirmed on 6 December that MDP has not provided test accounts or a separate release-candidate build. In addition to that missing setup, the current source lacks connected student/committee attendance flows. Obtain authorised accounts, authentic QR/session/event fixtures, biometric setup, repeatable reset/verification and the completed attendance/points implementation.

User Stories and architecture have not changed since the November 30 plan. All **36 full acceptance cases remain Not run**; source presence, sample data and readiness checks do not substitute for executed business cases. Existing evidence is preserved against its original commit.

The app and test APKs built successfully. Completed retries produced **8 component/readiness outcomes: 6 passed, 2 failed, 0 skipped**. All five profile component checks and Profile navigation passed; student and committee Scan both display their coming-soon pages. The initial combined launch had an Android startup ANR before any case completed; its evidence and the completed retries are separated in [the execution record](execution-record.md). [PB-DEF-001](failures/PB-DEF-001-scan-placeholder.md) remains open.

## Draft request for MDP/module coordination

> We checked public main on 6 December (26f2d02). Discover, booking and profile updates are present, but student Scan shows Check In Coming soon and committee Scan shows Attendance Coming soon. We still have no test accounts or separate release-candidate build. Please provide the assessment source snapshot and authorised student/committee accounts, and confirm whether a completed attendance/points implementation exists elsewhere. These dependencies currently prevent our planned attendance, offline-sync and points UATs. We have retained reproducible readiness evidence and will report unavailable coverage explicitly.

If this remains unresolved, the coursework brief instructs the SQA group to notify the module convener about collaboration/code-access issues. The submission deadline in the supplied brief is 7 December 2026, 3:00pm. This note is prepared locally; no message has been sent.
