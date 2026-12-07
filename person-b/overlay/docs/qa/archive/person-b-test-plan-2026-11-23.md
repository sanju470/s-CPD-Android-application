# Person B: working UAT plan

Owner: Atif. Prepared 23 November 2026. Draft for the shared CW2 test plan, not the final PDF submission.

## Baseline and execution state

- Application repository: https://github.com/eunicetws/Group-K-Scpd-Tracker
- Source baseline inspected: `a62d939fb7dec934d0636a9b7d953b782e3aa138`.
- Requirements: [User Stories](../User%20Stories.md), [architecture](../system-architecture.md), and any subsequent changes agreed with MDP.
- Local test branch: `codex/person-b-uat`.
- **All 25 cases below are designs only. None is implemented by this document or recorded as executed/passed/failed.** The existing profile component tests are separate.
- Setup milestone reached: Android Studio and the SDK are installed/configured. `local.properties` points to `C:\Users\Atif\AppData\Local\Android\Sdk`.
- The existing instrumented `ProfileContentTest` suite has executed: **5 passed, 0 failures, 0 errors, 0 skipped**, verified from its generated XML. This establishes the component-test setup, not the 25 planned UAT outcomes. See [execution record](execution-record.md) and [preserved result summary](evidence/profile-setup-2026-11-23.json).
- An earlier command-line build attempt stopped at a Gradle cache-directory permission issue before compilation. Android Studio has since successfully run the existing suite. Do not treat that earlier environment issue as an application defect.
- The repository requests a Java 25 Gradle daemon toolchain. No system Java settings were changed by the assistant; successful Studio execution is the current setup evidence.
- Atif confirms no MDP student test account has been supplied yet. Connected login/attendance/points acceptance execution needs an agreed account and data fixtures.

## Your work in practical order

1. Install Android Studio and its Android SDK/Emulator components; open the repository root and resolve Gradle sync.
2. Start an emulator and run the existing `ProfileContentTest` as a setup check.
3. Agree test data, attendance windows, thresholds, backend actions and reset arrangements with MDP and Person A.
4. Automate the available attendance/points journeys using Kotlin Compose UI tests in `app/src/androidTest/`.
5. Run cases on an identified application commit; collect actual outcomes and reproducible failure evidence.
6. Add offline, QR expiry/replay and points-reversal cases as the implementation and fixtures become available.
7. Integrate with Person A's suite; execute against the 1 December release candidate and assemble both partners' results into the final report.

Person A owns login/device enrolment, event discovery/booking, event creation/status/cancellation, reminders, approvals/role restrictions and X1. Person A leads shared setup/helpers and test-plan assembly. Both people supply their own plan rows, automation and failure reports. Person B leads final-report assembly.

## Current source observations and readiness limits

- `ui/mainApp.kt` routes Scan to `PlaceholderTab("Scan QR")` and Profile to `PlaceholderTab("Profile")`.
- `ui/user/Profile.kt` contains an existing profile component with a points total. The live wrapper reads a user document once and currently supplies empty registered/joined event lists. It does not establish attendance-based awards, ledger history or reversals.
- `ProfileContentTest.kt` injects sample data. Passing it is a framework/component check, not evidence that S10 is satisfied end to end.
- No complete attendance, offline sync, rotating QR or points-ledger journey was established by the source inspection. Ask MDP about feature branches and the 24 November snapshot.
- Admin actions are documented as backend-console operations. Identify controlled setup and observable results; do not invent an admin app screen.

These are readiness observations, not executed failures. Record the real outcome when a case is attempted.

## Fixtures to obtain

Names below are proposed fixture labels, not real accounts or event IDs. Keep passwords out of this document and reports.

| Label | Required setup |
|---|---|
| STUDENT_BOOKED | Student with an enrolled device and a valid booking for the test event. |
| STUDENT_UNBOOKED | Different student with no booking for that event. |
| COMMITTEE | Committee user linked to the event's active club. |
| EVENT | Approved event with agreed points P, minimum attendance duration D, check-in/out windows and sync deadline W. |
| BASELINE | Known student total B and known attendance/ledger state before the test. |
| QR_IN / QR_OUT | Authentic tokens for the event, with controllable timing and expiry. |
| OFFLINE_CACHE | Required bookings/event/session data prepared online before disconnecting. |
| ADMIN_ACTION | MDP-approved controlled invalidation, review, override or rejection setup. |
| RESET | Repeatable reset or unique isolated data so runs cannot inherit prior attendance or awards. |

Also agree how to present QR input, control/observe biometric prompts, change actual connectivity, inspect committed state and observe backend outcomes. Fake success callbacks cannot establish these behaviours.

## Draft test cases

All cases have initial execution status **Not run**. "M" means must-have; "N" means nice-to-have in the source stories. X scenarios have no separate source priority. No listed case is excluded merely because it is hard to automate.

### Student attendance and points

| Test ID | Story | Description | Preconditions | Test steps | Expected result |
|---|---|---|---|---|---|
| UAT-S6-01 | S6 (M) | Booked student checks in | STUDENT_BOOKED; EVENT check-in window open; valid QR_IN; biometric setup ready; known empty attendance state. | 1. Open attendance scanning. 2. Scan QR_IN. 3. Complete biometric verification. 4. Inspect UI and controlled persisted-state evidence. | UI shows Recorded; an accepted check-in is associated with the correct student/event. Do not equate initial recording with final points eligibility. |
| UAT-S6-02 | S6 (M) | Reject a scan without a booking | STUDENT_UNBOOKED; same open window and valid QR_IN; known baseline. | 1. Open scanning. 2. Scan QR_IN and complete required authentication. 3. Inspect message and attendance state. | No booking for this event is shown; no attendance is recorded for this student/event. |
| UAT-S7-01 | S7 (M) | Valid checkout | STUDENT_BOOKED has an accepted check-in; checkout window open; valid QR_OUT. | 1. Open scanning. 2. Scan QR_OUT. 3. Complete required verification. 4. Inspect recorded checkout. | Checkout is recorded for the same attendance/event. |
| UAT-S7-02 | S7 (M) | Reject IN token during checkout | Accepted check-in; checkout window open; genuine IN token presented as defined by MDP. | 1. Scan the IN token during checkout. 2. Inspect result and checkout state. | Token is rejected; no valid checkout is created from it. Agree how a current IN token can be supplied without confusing type rejection with expiry. |
| UAT-S8-01 | S8 (M) | Capture attendance offline | STUDENT_BOOKED; OFFLINE_CACHE; eligible open window and QR_IN; disable internet access while preserving the cached setup. | 1. Confirm offline state. 2. Scan QR_IN. 3. Pass biometric verification. 4. Inspect local attendance UI. | UI shows Saved, will sync; attendance is Pending. An offline capture alone is not recorded as a verified server award. |
| UAT-S9-01 | S9 (M) | Pending attendance syncs automatically | Valid pending record created by an offline scan; backend available. | 1. Restore internet. 2. Observe without a manual sync action. 3. Inspect final attendance status and backend confirmation. | Record syncs automatically and displays Synced after verification, within the agreed observation limit. |
| UAT-S9-02 | S9 (M) | Rejected sync explains why | Pending record with a controlled real rejection condition; agreed rejection reason; backend available. | 1. Restore internet. 2. Wait for processing. 3. Open the rejected record. | Record shows Rejected and the correct understandable reason. A seeded UI-only status is insufficient to prove sync rejection. |
| UAT-S10-01 | S10 (M) | Eligible attendance earns points | Baseline B; EVENT awards P; verified check-in/out satisfying D; no existing award for this attendance. | 1. Complete qualifying attendance and verification. 2. Open Points/history. 3. Inspect event entry and total. | Event earns P and the total is B + P; history identifies the correct event. |
| UAT-S10-02 | S10 (M) | Missing checkout earns no points | Baseline B; valid check-in; no checkout; event and processing period have ended as agreed. | 1. Open Points/history. 2. Inspect the event and total. | Event is Incomplete; it earns no points and total remains B. Shared with X5's basic missing-checkout behaviour. |
| UAT-S11-01 | S11 (M) | Student sees reversal reason | A previously awarded attendance is invalidated through the agreed admin process with reason R. | 1. Open/refresh Points/history as supported. 2. Inspect reversal entry and reason. | A reversal entry is visible with reason R. Coordinate backend action and total verification with UAT-A2-01. |

### Committee and admin outcomes

| Test ID | Story | Description | Preconditions | Test steps | Expected result |
|---|---|---|---|---|---|
| UAT-C4-01 | C4 (M) | Projector QR rotates | COMMITTEE; session open; projector mode available; agreed timing observation method. | 1. Open projector mode. 2. Inspect displayed QR and layout. 3. Observe token changes over multiple intervals. | QR is full-screen and high-contrast, and refreshes every 15 seconds within an agreed measurement tolerance. Manual visual/timing evidence supplements automation where necessary. |
| UAT-C4-02 | C4 (M) | QR can be mirrored | Same session; supported laptop/projector mirroring environment. | 1. Activate supported mirroring. 2. Open projector mode. 3. Observe mirrored output and scan it with an eligible student device. | QR is readable on the mirrored display and a current code can be processed. Record physical/manual steps and any automation limits. |
| UAT-C5-01 | C5 (M) | Prepared QR rotates offline | COMMITTEE prepared EVENT while online; cached session still valid. | 1. Disconnect the committee device. 2. Open/continue projector mode. 3. Observe successive QR values. | QR continues refreshing offline as specified. |
| UAT-C5-02 | C5 (M) | Unprepared offline event requests connection | COMMITTEE; fresh/unprepared EVENT; no accidental cached preparation; device offline. | 1. Open projector mode for EVENT. 2. Inspect the UI. | Connect once to prepare this event is shown; an unprepared session is not presented as ready. |
| UAT-C6-01 | C6 (N) | Live attendance count updates | COMMITTEE observing EVENT; known count N; a distinct student can perform one genuine accepted check-in. | 1. Check in with the student device. 2. Observe the committee count without a manual refresh. 3. Record elapsed time. | Count changes to N + 1 within an agreed numeric limit. The source phrase within seconds must be clarified. |
| UAT-C7-01 | C7 (N) | Ended-event analytics are accurate | Ended EVENT; known booked count, attended count and durations; agreed average formula and inclusion rules. | 1. Open Analytics for EVENT. 2. Compare booked/attended and average stay to fixture values. | Analytics matches the agreed data/formula. This covers the written criterion; the override intent is separately tracked by UAT-X5-01. |
| UAT-A2-01 | A2 (M) | Invalidation reverses an award | Attendance already credited P; baseline current total T; controlled admin invalidation action and reason R. | 1. Admin marks the attendance invalid through the agreed interface. 2. Await processing. 3. Inspect controlled ledger evidence and student total. | A reversing ledger entry is appended; total becomes T - P. Coordinate student reason verification with UAT-S11-01. |
| UAT-A4-01 | A4 (N) | Network anomaly triggers review | EVENT and network-share threshold defined; realistic/repeatable batch meeting that threshold; known eligible records. | 1. Submit/sync the batch under controlled conditions. 2. Inspect the supported review location. | EVENT is flagged for review rather than rejected automatically solely because of that network pattern. Record backend-only steps and evidence. |
| UAT-A4-02 | A4 (N) | Repeated rejections appear with reasons | Student reaches the agreed repeat-rejection threshold through controlled processing; known reasons. | 1. Open the backend flag list through the approved process. 2. Inspect the student and rejection details. | Student appears with the reasons for the rejected records. If there is no app UI, document backend verification and agree the automation limitation. |

### Cheating and exceptional scenarios

| Test ID | Scenario | Description | Preconditions | Test steps | Expected result |
|---|---|---|---|---|---|
| UAT-X2-01 | X2 | Reject an expired forwarded QR image | Authentic captured token; known generation/expiry time; eligible student and booking; clock assumptions agreed. | 1. Wait until the token is outside its validity period. 2. Scan the captured image. 3. Inspect rejection and attendance state. | Expired token is rejected and no valid attendance is created. This does not prove rejection of a fresh image relayed within the validity period; clarify that stronger promise separately. |
| UAT-X3-01 | X3 | Late scan cannot be rescued by later sync | EVENT's relevant window closed; authentic out-of-window token/input; offline-capable eligible student. | 1. Attempt the late scan offline. 2. Restore connectivity and allow any queued processing. 3. Inspect final state. | No valid attendance/award is accepted from the out-of-window evidence. Immediate local rejection or later server rejection must be distinguished in results. |
| UAT-X4-01 | X4 | Tampered attendance is rejected | MDP-approved debug/test fixture can alter an already signed local record without re-signing; known baseline. | 1. Capture attendance. 2. Alter the signed event/time payload using the controlled fixture. 3. Sync and inspect outcome. | Signature/integrity failure prevents a valid award; record the actual rejection. This is a security scenario with non-UI setup, not a pure Compose interaction. |
| UAT-X4-02 | X4 | Duplicate processing cannot award twice | One attendance eligible for P; replay the same signed record/nonce using the approved fixture; baseline B. | 1. Process the record normally. 2. Replay the same record. 3. Inspect ledger and student total. | Only one award of P exists and total stays B + P. Record whether the duplicate was rejected or deduplicated. |
| UAT-X5-01 | X5; C7 intent | Forgotten checkout can be overridden with an audit trail | Incomplete attendance with no award; authorised committee; agreed override policy, reason and resulting point rule. | 1. Perform the supported override action with a reason. 2. Inspect the audit trail and resulting student state. | Override is logged with traceable actor/reason; outcome follows the agreed policy. Block implementation of the oracle until C7's story/criterion mismatch is resolved. |
| UAT-X6-01 | X6 | Missing sync deadline produces a reason and appeal route | Valid local pending record; device offline/powered off beyond agreed deadline W; appeal process specified. | 1. Restore connectivity after W. 2. Observe processing. 3. Open the rejection and follow the supported appeal route. | Late record is rejected with a clear reason; student can appeal to the club through the agreed process. |

## Parameters requiring agreement before final automation

- D: minimum attendance duration; whether exactly D qualifies; treatment of authorised early departure.
- W: sync deadline, reference clock/timezone and treatment of capture before deadline but upload after it.
- Check-in/out opening and closing times, inclusivity and permitted clock skew.
- QR period/expiry: user stories say 15 seconds; architecture also mentions 10-20 second token-transition windows. Resolve boundary behaviour and tolerance.
- C6: replace within seconds with a measurable limit.
- C7: resolve attendance-override story versus analytics criterion, including audit requirements and analytics formula.
- A4: numeric thresholds for unusually large network share and repeated rejections; define the backend review workflow and point treatment during review.
- X2: an expiry test does not establish physical presence or defeat a fresh remote relay. Obtain a realistic agreed acceptance claim.
- Exact UI routes/selectors, authentication state, permissions, reset procedure and how instrumented tests will receive authentic QR input.

## Evidence and execution record

Keep the following columns when the suite starts running:

`Test ID | App commit | Test revision/method | Device/API | Preconditions/data ID | Executed at | Outcome | Actual result | Evidence | Defect/blocker | Retest`

- **Passed**: executed and expectation verified.
- **Failed**: executed behaviour contradicted the agreed expectation.
- **Blocked**: an attempted case could not be completed because a required feature/setup/dependency was unavailable.
- **Not run**: no attempt was made.

A broken scan navigation path can be one observed failure, while its dependent attendance cases remain blocked. Keep readiness observations separate from actual execution results.

Do not count an injected fake success, a displayed sample points value or an ignored test as a passed end-to-end requirement. Document component tests and manual/backend steps separately. Agree any unavoidable limits to full UI automation with MDP/module staff.

## Immediate setup milestone

Open this folder in Android Studio:

`C:\Users\Atif\Documents\ChatGPT\SQA (COMP3033)\Group-K-Scpd-Tracker`

Run the existing class:

`app/src/androidTest/java/com/example/myapplication/ProfileContentTest.kt`

The first milestone is **complete for the existing profile component suite**: five actual passing cases are recorded in the linked execution record. The next milestone is an MDP-provided test account and connected attendance/points workflow on an agreed snapshot.

Useful official documentation:

- https://developer.android.com/studio/install
- https://developer.android.com/studio/run/managing-avds
- https://developer.android.com/develop/ui/compose/testing
- https://developer.android.com/studio/test/command-line
