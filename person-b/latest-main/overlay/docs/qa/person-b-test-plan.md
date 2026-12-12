# Person B: lecture-format UAT plan

Owner: Atif. Results reconciled **13 December 2026**; last app execution **11 December 2026**. Working source for the shared test-plan PDF; not final submission.

## Format and assessment baseline

Each acceptance design uses the seven Lecture 05 fields (printed slide 38 / PDF page 41): ID, Description, Pre-conditions, Procedure, Test data, Expected result and Actual result. Status/evidence are additional information. Supplementary live checks also follow these fields in [their design table](latest-main/live-test-cases.md).

- Current assessment source: `c83f0b05083daff85028fdef72b7d8e391bea9aa`, latest MDP main requested by Atif. MDP has not confirmed a final release-candidate snapshot. Previous current plan/JSON are preserved under archive with the 9 December date.
- User Stories remain unchanged from the prior main baseline. Keep the 10-second C4/X2 oracle; the 9 December unmerged QR prototype is a separate historical snapshot, not this main build.
- Student credentials were supplied privately and worked in the live run. Committee access, a second student, genuine attendance/ledger fixtures and an approved shared write/reset policy are still missing. Credentials are never stored here.
- **36 full acceptance journeys remain incomplete.** Current results below distinguish partial evidence, failed prerequisites and unavailable fixtures; none is upgraded to a full pass from a callback or an empty query.
- [Current execution](latest-main/execution-2026-12-11.md): local/component instrumentation 19 passed / 3 failed across 22 methods; live student checks 4 passed / 1 failed across 5 methods; 58 existing MDP unit checks passed. Counts include layers and MDP regressions; they are not full UAT counts.

## Finalised result register for the recorded snapshot

The [36-case result register](../../../../submission-preparation/2026-12-13/acceptance-results.md) gives an explicit full-journey status, partial evidence, dependencies and retest requirement for every design. **0 Passed / 0 Failed / 0 Blocked / 36 Not run** at the complete-journey level. Failed readiness methods and successful component checks remain separate. No complete case attempt is evidenced, so missing prerequisites are not retrospectively counted as 36 attempted Blocked tests. This is a finalised record of the available c83f0b0 evidence, not a claim that acceptance execution is finished.

## Ownership and fixed requirement rules

Person B retains S7-S12, C4-C7/C11, A2/A4, X2-X7 and O3. Person A covers login, discovery, booking and committee event/access areas. C12/O1/O2 have [five shared-gap designs](partner-integration/shared-coverage-gaps.md); confirm their ownership when combining the current 55-case Person A plan. Do not add the superseded 46-case Person A revision to it.

QR validity/rotation remains 10 seconds with a recheck after biometrics; minimum stay is club-configurable (20 minutes by default); offline records may sync for three months with Success/Failed and Sync deadline passed; C7 is forgotten-checkout completion; O3 is statistics. S2's source priority is still unspecified. Keep exact policy/clock-boundary questions recorded rather than inventing them.

## Current readiness and data rules

The approved student can authenticate, read their own profile and see stored points/event totals. The server participants query returned **zero records**, so no real completed-attendance/award history was available. Stored-total rendering does not validate points earning, removal or eligibility.

Student Scan still shows Scan Attendance Coming soon after login. Committee event Attendance also remains Coming soon in the local readiness check. Eight local database/editor checks passed after migration to the new participants collection and coroutine APIs; deployed committee authorisation is not represented by local allow-all fixture rules.

Use the [latest-main overlay and repeat instructions](latest-main/README.md). No production Kotlin was changed. Test build configuration restores the instrumentation Compose BOM and selects the demo runner only when requested. All proposed QR/ledger events, tokens, clocks and reset procedures below remain proposed until MDP supplies them; do not create shared business records without an agreed testing setup.

## Traceability from the previous plan

| Previous test ID | Updated test ID | Current story/scenario |
|---|---|---|
| UAT-S6-01 | UAT-S7-01 | S7 |
| UAT-S6-02 | UAT-S7-02 | S7 |
| UAT-S7-01 | UAT-S8-01 | S8 |
| UAT-S7-02 | UAT-S8-04 | S8; C4 |
| UAT-S8-01 | UAT-S9-01 | S9 |
| UAT-S9-01 | UAT-S10-01 | S10 |
| UAT-S9-02 | UAT-S10-02 | S10 |
| UAT-S10-01 | UAT-S11-01 | S11 |
| UAT-S10-02 | UAT-S11-02 | S11; X6 |
| UAT-S11-01 | UAT-S12-01 | S12 |
| UAT-C4-01 | UAT-C4-01 | C4 |
| UAT-C4-02 | UAT-C4-02 | C4 |
| UAT-C5-01 | UAT-C5-01 | C5 |
| UAT-C5-02 | UAT-C5-02 | C5 |
| UAT-C6-01 | UAT-C6-01 | C6 |
| UAT-X5-01 | UAT-C7-01 | C7; X6 |
| UAT-A2-01 | UAT-A2-01 | A2 |
| UAT-A4-01 | UAT-A4-01 | A4 |
| UAT-A4-02 | UAT-A4-02 | A4 |
| UAT-X2-01 | UAT-X2-01 | X2 |
| UAT-X3-01 | UAT-X3-01 | X3 |
| UAT-X4-01 | UAT-X4-01 | X4 |
| UAT-X4-02 | UAT-X5-01 | X5 |
| UAT-X6-01 | UAT-X7-01 | X7; S9 |
| UAT-C7-01 | UAT-O3-01 | O3 |

X6's missing-checkout outcome is covered by UAT-S11-02 and UAT-C7-01. New C11 and O3 work is provisional scope by feature, to be confirmed with the partner.

## Test cases

M = must-have, N = nice-to-have; X scenario priorities are not separately stated. A case marked N still remains in the coverage plan until any exclusion is justified. Gaps in agreed timing/metric definitions are recorded explicitly rather than assigned invented pass thresholds.

### UAT-S7-01: Record a booked student check-in

Linked requirement(s): **S7**. Priority: **M**.

| Field | Detail |
|---|---|
| **ID** | UAT-S7-01 |
| **Description** | Record a booked student check-in |
| **Pre-conditions** | Student is signed in on their enrolled test device; test event is approved; isolated attendance/points state has been reset. Student has a booking and committee is displaying the IN QR. |
| **Procedure** | 1. Open the attendance scanner.<br>2. Scan the current IN QR and complete biometric verification before the token expires.<br>3. Inspect the UI and agreed persisted attendance evidence. |
| **Test data** | Proposed fixture EVENT-PB-01; registration-only; 1 Dec 2026, 10:00-11:00 UTC+8; minimum stay 20 minutes; award 5 points; baseline total 10. Student label STUDENT-BOOKED; IN token issued at 10:00:00, verification completed at 10:00:05. MDP must generate authentic sealed QR/session data; no invented seal or mocked success response counts as acceptance evidence. |
| **Expected result** | Check-in is recorded for the correct student and event, with user-visible confirmation. Recording alone is not a verified points award. |
| **Actual result** | Not run as a complete acceptance journey. Entry prerequisite failed. No authentic QR capture, biometric decision or accepted/rejected attendance was tested for this case. Evidence: RDY-PB-01, LIVE-PB-SCAN-01. Dependencies: B01, B02. |

### UAT-S7-02: Reject an unregistered student at a registration-only event

Linked requirement(s): **S7**. Priority: **M**.

| Field | Detail |
|---|---|
| **ID** | UAT-S7-02 |
| **Description** | Reject an unregistered student at a registration-only event |
| **Pre-conditions** | Student is signed in on their enrolled test device; test event is approved; isolated attendance/points state has been reset. No booking exists for this student; IN QR is displayed. |
| **Procedure** | 1. Scan a current IN QR.<br>2. Complete any required biometric verification.<br>3. Inspect the notification and attendance records. |
| **Test data** | Proposed fixture EVENT-PB-01; registration-only; 1 Dec 2026, 10:00-11:00 UTC+8; minimum stay 20 minutes; award 5 points; baseline total 10. Student label STUDENT-UNBOOKED; no booking; authentic current IN token. |
| **Expected result** | Student is notified that nothing was recorded; no attendance is accepted for this student/event. |
| **Actual result** | Not run as a complete acceptance journey. Entry prerequisite failed. No authentic QR capture, biometric decision or accepted/rejected attendance was tested for this case. Evidence: RDY-PB-01, LIVE-PB-SCAN-01. Dependencies: B01, B02. |

### UAT-S7-03: Reject a mismatching biometric during check-in

Linked requirement(s): **S7**. Priority: **M**.

| Field | Detail |
|---|---|
| **ID** | UAT-S7-03 |
| **Description** | Reject a mismatching biometric during check-in |
| **Pre-conditions** | Student is signed in on their enrolled test device; test event is approved; isolated attendance/points state has been reset. Student has a booking; IN QR is displayed; enrolled biometric setup and a controlled mismatch mechanism exist. |
| **Procedure** | 1. Scan a current IN QR.<br>2. Supply a nonmatching biometric through the supported device/test mechanism.<br>3. Inspect the UI and attendance state. |
| **Test data** | Proposed fixture EVENT-PB-01; registration-only; 1 Dec 2026, 10:00-11:00 UTC+8; minimum stay 20 minutes; award 5 points; baseline total 10. STUDENT-BOOKED; authentic IN token; biometric outcome = mismatch, not a fake app-level success callback. |
| **Expected result** | Student is notified that nothing was recorded and no check-in is accepted. |
| **Actual result** | Not run as a complete acceptance journey. Entry prerequisite failed. No authentic QR capture, biometric decision or accepted/rejected attendance was tested for this case. Evidence: RDY-PB-01, LIVE-PB-SCAN-01. Dependencies: B01, B02. |

### UAT-S7-04: Reject check-in while the committee has closed it

Linked requirement(s): **S7; C11**. Priority: **M**.

| Field | Detail |
|---|---|
| **ID** | UAT-S7-04 |
| **Description** | Reject check-in while the committee has closed it |
| **Pre-conditions** | Student is signed in on their enrolled test device; test event is approved; isolated attendance/points state has been reset. Student has a booking; committee has closed the check-in session. |
| **Procedure** | 1. Attempt check-in using the controlled QR/session fixture after the committee closes check-in.<br>2. Inspect the notification and attendance state. |
| **Test data** | Proposed fixture EVENT-PB-01; registration-only; 1 Dec 2026, 10:00-11:00 UTC+8; minimum stay 20 minutes; award 5 points; baseline total 10. Close IN session at 10:00:04; attempt at 10:00:05 with a token issued at 10:00:00 to isolate closure from expiry. |
| **Expected result** | Student is notified that nothing was recorded; no check-in is accepted while closed. |
| **Actual result** | Not run as a complete acceptance journey. Entry prerequisite failed. No authentic QR capture, biometric decision or accepted/rejected attendance was tested for this case. Evidence: RDY-PB-01, LIVE-PB-SCAN-01. Dependencies: B01, B02. |

Design/automation note: Requires a fixture that distinguishes a closed session from an expired token.

### UAT-S8-01: Record valid biometric-protected checkout

Linked requirement(s): **S8**. Priority: **M**.

| Field | Detail |
|---|---|
| **ID** | UAT-S8-01 |
| **Description** | Record valid biometric-protected checkout |
| **Pre-conditions** | Student is signed in on their enrolled test device; test event is approved; isolated attendance/points state has been reset. Accepted check-in exists; committee is displaying the OUT QR. |
| **Procedure** | 1. Open the scanner.<br>2. Scan the current OUT QR.<br>3. Pass biometric verification while the token is valid.<br>4. Inspect the recorded checkout. |
| **Test data** | Proposed fixture EVENT-PB-01; registration-only; 1 Dec 2026, 10:00-11:00 UTC+8; minimum stay 20 minutes; award 5 points; baseline total 10. Check-in 10:00:00; OUT token issued 10:25:00; verification completed 10:25:05. |
| **Expected result** | Checkout is recorded for the same student/event. |
| **Actual result** | Not run as a complete acceptance journey. Entry prerequisite failed. No authentic QR capture, biometric decision or accepted/rejected attendance was tested for this case. Evidence: RDY-PB-01, LIVE-PB-SCAN-01. Dependencies: B01, B02. |

### UAT-S8-02: Reject checkout without check-in

Linked requirement(s): **S8**. Priority: **M**.

| Field | Detail |
|---|---|
| **ID** | UAT-S8-02 |
| **Description** | Reject checkout without check-in |
| **Pre-conditions** | Student is signed in on their enrolled test device; test event is approved; isolated attendance/points state has been reset. No accepted check-in exists; committee is displaying the OUT QR. |
| **Procedure** | 1. Scan the current OUT QR.<br>2. Complete required biometric verification.<br>3. Inspect notification and attendance. |
| **Test data** | Proposed fixture EVENT-PB-01; registration-only; 1 Dec 2026, 10:00-11:00 UTC+8; minimum stay 20 minutes; award 5 points; baseline total 10. STUDENT-BOOKED; absent check-in; authentic current OUT token. |
| **Expected result** | Student is notified that nothing was recorded; no standalone valid checkout is accepted. |
| **Actual result** | Not run as a complete acceptance journey. Entry prerequisite failed. No authentic QR capture, biometric decision or accepted/rejected attendance was tested for this case. Evidence: RDY-PB-01, LIVE-PB-SCAN-01. Dependencies: B01, B02. |

### UAT-S8-03: Reject checkout after it is closed

Linked requirement(s): **S8; C11**. Priority: **M**.

| Field | Detail |
|---|---|
| **ID** | UAT-S8-03 |
| **Description** | Reject checkout after it is closed |
| **Pre-conditions** | Student is signed in on their enrolled test device; test event is approved; isolated attendance/points state has been reset. Accepted check-in exists; committee closes checkout. |
| **Procedure** | 1. Attempt checkout using the controlled token/session fixture immediately after closure.<br>2. Inspect notification and attendance. |
| **Test data** | Proposed fixture EVENT-PB-01; registration-only; 1 Dec 2026, 10:00-11:00 UTC+8; minimum stay 20 minutes; award 5 points; baseline total 10. OUT token issued 10:25:00; close OUT session 10:25:04; attempt 10:25:05. |
| **Expected result** | Student is notified that nothing was recorded; no checkout is accepted while closed. |
| **Actual result** | Not run as a complete acceptance journey. Entry prerequisite failed. No authentic QR capture, biometric decision or accepted/rejected attendance was tested for this case. Evidence: RDY-PB-01, LIVE-PB-SCAN-01. Dependencies: B01, B02. |

### UAT-S8-04: An IN token must not create an OUT attendance record

Linked requirement(s): **S8; C4**. Priority: **M**.

| Field | Detail |
|---|---|
| **ID** | UAT-S8-04 |
| **Description** | An IN token must not create an OUT attendance record |
| **Pre-conditions** | Student is signed in on their enrolled test device; test event is approved; isolated attendance/points state has been reset. Existing check-in; checkout context open; controlled IN token still within its validity period. |
| **Procedure** | 1. Present the IN token in the checkout context.<br>2. Complete verification if prompted.<br>3. Inspect the checkout record. |
| **Test data** | Proposed fixture EVENT-PB-01; registration-only; 1 Dec 2026, 10:00-11:00 UTC+8; minimum stay 20 minutes; award 5 points; baseline total 10. IN token with type IN; checkout context; attempt within 10 seconds of issuance. |
| **Expected result** | No OUT record is created from an IN token. |
| **Actual result** | Not run as a complete acceptance journey. Entry prerequisite failed. No authentic QR capture, biometric decision or accepted/rejected attendance was tested for this case. Evidence: RDY-PB-01, LIVE-PB-SCAN-01. Dependencies: B01, B02. |

Design/automation note: Supplementary type-integrity case retained from the original plan. Confirm supported session semantics; new S8 no longer explicitly specifies this exact scenario.

### UAT-S9-01: Save an offline attendance scan as Pending

Linked requirement(s): **S9**. Priority: **M**.

| Field | Detail |
|---|---|
| **ID** | UAT-S9-01 |
| **Description** | Save an offline attendance scan as Pending |
| **Pre-conditions** | Student is signed in on their enrolled test device; test event is approved; isolated attendance/points state has been reset. Booking/event data cached online; IN session open; student device has no internet path. |
| **Procedure** | 1. Confirm actual device disconnection.<br>2. Scan the authentic current IN QR.<br>3. Pass biometrics before expiry.<br>4. Inspect the saved local record and UI. |
| **Test data** | Proposed fixture EVENT-PB-01; registration-only; 1 Dec 2026, 10:00-11:00 UTC+8; minimum stay 20 minutes; award 5 points; baseline total 10. STUDENT-BOOKED; Wi-Fi/mobile data unavailable; locally captured record ID PB-REC-01; actual signed/sealed inputs supplied by MDP. |
| **Expected result** | Record is saved on the phone as Pending for later synchronisation; it is not presented as a verified server award. |
| **Actual result** | Not run as a complete acceptance journey. No case execution recorded. No authentic offline capture, timing/tamper/replay processing or sync result was verified. Evidence: none for this case. Dependencies: B01, B04. |

### UAT-S9-02: Sync a genuine pending record within the three-month allowance

Linked requirement(s): **S9**. Priority: **M**.

| Field | Detail |
|---|---|
| **ID** | UAT-S9-02 |
| **Description** | Sync a genuine pending record within the three-month allowance |
| **Pre-conditions** | A genuine valid offline capture exists for EVENT-PB-01; backend and controlled time fixture are available. |
| **Procedure** | 1. Create/capture a valid pending record during the original open session.<br>2. Advance the test clock/environment to the proposed within-window date.<br>3. Reconnect and observe automatic processing. |
| **Test data** | EVENT-PB-01 on 1 Dec 2026; reconnect 1 Feb 2027, comfortably within three months. Dates are proposed controlled-clock fixtures, not a real wait. |
| **Expected result** | An otherwise valid record is not rejected solely for being offline for this within-window period; successful processing shows Success. |
| **Actual result** | Not run as a complete acceptance journey. No case execution recorded. No authentic offline capture, timing/tamper/replay processing or sync result was verified. Evidence: none for this case. Dependencies: B01, B04. |

### UAT-S10-01: Automatically synchronise valid pending attendance

Linked requirement(s): **S10**. Priority: **M**.

| Field | Detail |
|---|---|
| **ID** | UAT-S10-01 |
| **Description** | Automatically synchronise valid pending attendance |
| **Pre-conditions** | A genuine valid Pending record exists from UAT-S9-01; backend is available and the sync deadline has not passed. |
| **Procedure** | 1. Restore internet connectivity.<br>2. Observe without pressing a manual sync button.<br>3. Inspect final UI status and agreed server confirmation. |
| **Test data** | Record PB-REC-01; actual offline-to-online transition; deadline not passed; observation timeout is pending agreement with MDP. |
| **Expected result** | Record synchronises automatically and displays Success after verification. |
| **Actual result** | Not run as a complete acceptance journey. No case execution recorded. No authentic offline capture, timing/tamper/replay processing or sync result was verified. Evidence: none for this case. Dependencies: B01, B04. |

### UAT-S10-02: Explain a failed sync

Linked requirement(s): **S10**. Priority: **M**.

| Field | Detail |
|---|---|
| **ID** | UAT-S10-02 |
| **Description** | Explain a failed sync |
| **Pre-conditions** | A real Pending record is configured to fail a specified validation check; backend is available. |
| **Procedure** | 1. Reconnect and allow real processing.<br>2. Open the Failed record.<br>3. Read its reason and compare with the triggered failure. |
| **Test data** | PB-REC-BAD-01; controlled invalid seal/time fixture; expected reason must match MDP documented validation outcome. |
| **Expected result** | Record displays Failed and opening it shows the correct understandable reason. |
| **Actual result** | Not run as a complete acceptance journey. No case execution recorded. No authentic offline capture, timing/tamper/replay processing or sync result was verified. Evidence: none for this case. Dependencies: B01, B04. |

### UAT-S11-01: Credit an eligible verified attendance once

Linked requirement(s): **S11**. Priority: **M**.

| Field | Detail |
|---|---|
| **ID** | UAT-S11-01 |
| **Description** | Credit an eligible verified attendance once |
| **Pre-conditions** | Student is signed in on their enrolled test device; test event is approved; isolated attendance/points state has been reset. No previous award for this attendance; valid IN/OUT and successful verification available. |
| **Procedure** | 1. Complete qualifying check-in and checkout.<br>2. Allow server verification.<br>3. Open points/history and inspect the event entry and total. |
| **Test data** | Proposed fixture EVENT-PB-01; registration-only; 1 Dec 2026, 10:00-11:00 UTC+8; minimum stay 20 minutes; award 5 points; baseline total 10. Check-in 10:00:00; checkout 10:25:00; baseline 10; award 5. |
| **Expected result** | Event earns 5 points and total becomes 15; history identifies the correct event. |
| **Actual result** | Not run as a complete acceptance journey. Own profile read and stored-total rendering passed; own participant count was zero. This does not verify the case-specific award, eligibility, incomplete status or removal reason. Evidence: LIVE-PB-PROFILE-01, LIVE-PB-PROFILE-02, LIVE-PB-HISTORY-01. Dependencies: B01, B03. |

### UAT-S11-02: Missing checkout stays Incomplete with no award

Linked requirement(s): **S11; X6**. Priority: **M**.

| Field | Detail |
|---|---|
| **ID** | UAT-S11-02 |
| **Description** | Missing checkout stays Incomplete with no award |
| **Pre-conditions** | Student is signed in on their enrolled test device; test event is approved; isolated attendance/points state has been reset. Check-in exists; no checkout or committee completion; event/processing has ended. |
| **Procedure** | 1. Open points/history after processing.<br>2. Inspect event attendance status and total. |
| **Test data** | Proposed fixture EVENT-PB-01; registration-only; 1 Dec 2026, 10:00-11:00 UTC+8; minimum stay 20 minutes; award 5 points; baseline total 10. Check-in 10:00:00; checkout absent; baseline 10; no override. |
| **Expected result** | Attendance/event shows Incomplete and no 5-point award is given; total remains 10. |
| **Actual result** | Not run as a complete acceptance journey. Own profile read and stored-total rendering passed; own participant count was zero. This does not verify the case-specific award, eligibility, incomplete status or removal reason. Evidence: LIVE-PB-PROFILE-01, LIVE-PB-PROFILE-02, LIVE-PB-HISTORY-01. Dependencies: B01, B03. |

### UAT-S11-03: Reject a stay just below the default minimum

Linked requirement(s): **S11**. Priority: **M**.

| Field | Detail |
|---|---|
| **ID** | UAT-S11-03 |
| **Description** | Reject a stay just below the default minimum |
| **Pre-conditions** | Student is signed in on their enrolled test device; test event is approved; isolated attendance/points state has been reset. Both IN and OUT records can be verified; default minimum was not overridden. |
| **Procedure** | 1. Complete attendance lasting 19 minutes 59 seconds using controlled time.<br>2. Allow processing.<br>3. Inspect points/history. |
| **Test data** | Proposed fixture EVENT-PB-01; registration-only; 1 Dec 2026, 10:00-11:00 UTC+8; minimum stay 20 minutes; award 5 points; baseline total 10. IN 10:00:00; OUT 10:19:59; duration 1199 seconds; baseline 10. |
| **Expected result** | No event points are awarded; total remains 10. Do not assume a particular under-duration label unless MDP specifies it. |
| **Actual result** | Not run as a complete acceptance journey. Own profile read and stored-total rendering passed; own participant count was zero. This does not verify the case-specific award, eligibility, incomplete status or removal reason. Evidence: LIVE-PB-PROFILE-01, LIVE-PB-PROFILE-02, LIVE-PB-HISTORY-01. Dependencies: B01, B03. |

### UAT-S11-04: Award points at exactly the default minimum

Linked requirement(s): **S11**. Priority: **M**.

| Field | Detail |
|---|---|
| **ID** | UAT-S11-04 |
| **Description** | Award points at exactly the default minimum |
| **Pre-conditions** | Student is signed in on their enrolled test device; test event is approved; isolated attendance/points state has been reset. Verified IN/OUT; default minimum is 20 minutes. |
| **Procedure** | 1. Complete attendance of exactly 20 minutes using controlled timestamps.<br>2. Allow processing.<br>3. Inspect event points and total. |
| **Test data** | Proposed fixture EVENT-PB-01; registration-only; 1 Dec 2026, 10:00-11:00 UTC+8; minimum stay 20 minutes; award 5 points; baseline total 10. IN 10:00:00; OUT 10:20:00; duration 1200 seconds. |
| **Expected result** | The at-least-20-minute rule permits the 5-point award; total becomes 15. |
| **Actual result** | Not run as a complete acceptance journey. Own profile read and stored-total rendering passed; own participant count was zero. This does not verify the case-specific award, eligibility, incomplete status or removal reason. Evidence: LIVE-PB-PROFILE-01, LIVE-PB-PROFILE-02, LIVE-PB-HISTORY-01. Dependencies: B01, B03. |

Design/automation note: Inclusive boundary is supported by the current architecture wording; confirm timestamp precision when implementing.

### UAT-S11-05: Respect a club-defined minimum instead of defaulting to 20 minutes

Linked requirement(s): **S11**. Priority: **M**.

| Field | Detail |
|---|---|
| **ID** | UAT-S11-05 |
| **Description** | Respect a club-defined minimum instead of defaulting to 20 minutes |
| **Pre-conditions** | Student is signed in on their enrolled test device; test event is approved; isolated attendance/points state has been reset. Club explicitly sets minimum stay to 30 minutes; valid IN/OUT are available. |
| **Procedure** | 1. Complete a verified 25-minute attendance.<br>2. Allow processing.<br>3. Inspect points and total. |
| **Test data** | EVENT-PB-CUSTOM-01; minimum 30 minutes; duration 25 minutes; award 5; baseline 10. |
| **Expected result** | No award is given for this below-custom-minimum stay; total remains 10. |
| **Actual result** | Not run as a complete acceptance journey. Own profile read and stored-total rendering passed; own participant count was zero. This does not verify the case-specific award, eligibility, incomplete status or removal reason. Evidence: LIVE-PB-PROFILE-01, LIVE-PB-PROFILE-02, LIVE-PB-HISTORY-01. Dependencies: B01, B03. |

### UAT-S12-01: Student sees removed points and the reason

Linked requirement(s): **S12**. Priority: **M**.

| Field | Detail |
|---|---|
| **ID** | UAT-S12-01 |
| **Description** | Student sees removed points and the reason |
| **Pre-conditions** | EVENT-PB-01 previously awarded 5 points; current total 15; authorised invalidation will supply a reason. |
| **Procedure** | 1. Invalidate through the controlled admin process.<br>2. Open/refresh points using the supported flow.<br>3. Inspect removal/reversal and reason. |
| **Test data** | Original award 5; reason "Attendance invalidated after review"; expected new total 10. |
| **Expected result** | Student sees 5 points removed and the supplied reason. Coordinate ledger/total checks with UAT-A2-01. |
| **Actual result** | Not run as a complete acceptance journey. Own profile read and stored-total rendering passed; own participant count was zero. This does not verify the case-specific award, eligibility, incomplete status or removal reason. Evidence: LIVE-PB-PROFILE-01, LIVE-PB-PROFILE-02, LIVE-PB-HISTORY-01. Dependencies: B01, B03. |

### UAT-C4-01: Display and rotate a full-screen QR every 10 seconds

Linked requirement(s): **C4**. Priority: **M**.

| Field | Detail |
|---|---|
| **ID** | UAT-C4-01 |
| **Description** | Display and rotate a full-screen QR every 10 seconds |
| **Pre-conditions** | Committee account linked to the event; session open; projector mode available. |
| **Procedure** | 1. Open Projector mode.<br>2. Inspect full-screen/high-contrast presentation.<br>3. Observe/decode successive token values over multiple intervals. |
| **Test data** | EVENT-PB-01; expected period 10 seconds; observe t=0,10,20,30 seconds. Measurement tolerance requires agreement. |
| **Expected result** | QR is full-screen, high-contrast and rotates every 10 seconds within the agreed tolerance. |
| **Actual result** | Not run as a complete acceptance journey. Committee entry prerequisite failed in a direct-hosted component. No authenticated projector/session/offline QR journey was executed. Evidence: RDY-PB-03. Dependencies: B02, B04. |

### UAT-C4-02: Mirror and scan a readable projector QR

Linked requirement(s): **C4**. Priority: **M**.

| Field | Detail |
|---|---|
| **ID** | UAT-C4-02 |
| **Description** | Mirror and scan a readable projector QR |
| **Pre-conditions** | Committee session open; supported laptop/projector connection; eligible student test device available. |
| **Procedure** | 1. Activate the supported mirroring method.<br>2. Display Projector mode.<br>3. Scan a current mirrored QR and complete biometrics while valid. |
| **Test data** | EVENT-PB-01; current authentic QR; specific display model/mirroring mode to record when executed. |
| **Expected result** | QR is readable on the mirrored display and the current token can be processed for eligible attendance. |
| **Actual result** | Not run as a complete acceptance journey. Committee entry prerequisite failed in a direct-hosted component. No authenticated projector/session/offline QR journey was executed. Evidence: RDY-PB-03. Dependencies: B02, B04. |

Design/automation note: Physical mirroring/readability checks require documented manual evidence in addition to instrumented UI automation.

### UAT-C5-01: Keep prepared event QR rotating offline

Linked requirement(s): **C5**. Priority: **M**.

| Field | Detail |
|---|---|
| **ID** | UAT-C5-01 |
| **Description** | Keep prepared event QR rotating offline |
| **Pre-conditions** | Committee has prepared EVENT-PB-01 online; cached session valid. |
| **Procedure** | 1. Disconnect the committee device.<br>2. Continue/open Projector mode.<br>3. Observe successive QR values over multiple 10-second periods. |
| **Test data** | EVENT-PB-01 prepared; all internet paths disabled; observe at least three refresh intervals. |
| **Expected result** | The QR keeps refreshing offline for the prepared event. |
| **Actual result** | Not run as a complete acceptance journey. Committee entry prerequisite failed in a direct-hosted component. No authenticated projector/session/offline QR journey was executed. Evidence: RDY-PB-03. Dependencies: B02, B04. |

### UAT-C5-02: Block unprepared event projector mode offline

Linked requirement(s): **C5**. Priority: **M**.

| Field | Detail |
|---|---|
| **ID** | UAT-C5-02 |
| **Description** | Block unprepared event projector mode offline |
| **Pre-conditions** | Committee account; a fresh event has never been prepared; no accidental cached preparation; device offline. |
| **Procedure** | 1. Open Projector mode for the unprepared event.<br>2. Inspect the message and readiness state. |
| **Test data** | EVENT-PB-UNPREPARED-01; preparation=false; actual connectivity offline. |
| **Expected result** | Connect once to prepare this event is shown; the session is not presented as ready. |
| **Actual result** | Not run as a complete acceptance journey. Committee entry prerequisite failed in a direct-hosted component. No authenticated projector/session/offline QR journey was executed. Evidence: RDY-PB-03. Dependencies: B02, B04. |

### UAT-C6-01: Update the live attendance count

Linked requirement(s): **C6**. Priority: **N**.

| Field | Detail |
|---|---|
| **ID** | UAT-C6-01 |
| **Description** | Update the live attendance count |
| **Pre-conditions** | Committee is observing an open session; one distinct eligible student can check in. |
| **Procedure** | 1. Record the initial count.<br>2. Perform one genuine accepted student check-in.<br>3. Observe the count without manual refresh and record latency. |
| **Test data** | EVENT-PB-01; initial count 3; one new accepted student; expected count 4. Numeric latency limit is unresolved. |
| **Expected result** | Count becomes 4 within the numeric time limit agreed for within seconds. |
| **Actual result** | Not run as a complete acceptance journey. Production count query passed on local synthetic records. Automatic UI updates following genuine accepted attendance and update latency were not tested. Evidence: LOCAL-PB-C6-01, RDY-PB-03. Dependencies: B01, B02. |

### UAT-C7-01: Committee completes a forgotten checkout

Linked requirement(s): **C7; X6**. Priority: **M**.

| Field | Detail |
|---|---|
| **ID** | UAT-C7-01 |
| **Description** | Committee completes a forgotten checkout |
| **Pre-conditions** | Event ended; a student has an accepted check-in but no checkout; authorised committee is signed in. |
| **Procedure** | 1. Open the supported attendance-management view.<br>2. Complete the selected student checkout.<br>3. Inspect attendance and any documented resulting points processing. |
| **Test data** | EVENT-PB-01; STUDENT-BOOKED; accepted IN; OUT absent. Completion timestamp, justification and audit fields require policy clarification. |
| **Expected result** | The correct student attendance is completed. Do not invent an audit field or point-eligibility rule absent from the agreed policy. |
| **Actual result** | Not run as a complete acceptance journey. Two callback component checks and seven local persistence/connected-editor checks passed. No deployed committee authorization or genuine forgotten-checkout journey was executed. Evidence: UI-PB-C7-01, UI-PB-C7-02, LOCAL-PB-C7-01, LOCAL-PB-C7-02, LOCAL-PB-C7-03, LOCAL-PB-C7-04, LOCAL-PB-C7-05, LOCAL-PB-C7-06, LOCAL-PB-C7-07. Dependencies: B02, B03. |

Design/automation note: C7 is now must-have and explicitly covers checkout completion. Its old analytics criterion has moved/reworked into optional O3.

### UAT-A2-01: Append a reversing ledger entry and update the total

Linked requirement(s): **A2**. Priority: **M**.

| Field | Detail |
|---|---|
| **ID** | UAT-A2-01 |
| **Description** | Append a reversing ledger entry and update the total |
| **Pre-conditions** | An attendance has been credited 5 points; current total 15; authorised admin invalidation process available. |
| **Procedure** | 1. Mark that attendance invalid through the agreed backend process.<br>2. Allow processing.<br>3. Inspect controlled ledger evidence and student total. |
| **Test data** | EVENT-PB-01; award +5; reason "Attendance invalidated after review"; total before 15. |
| **Expected result** | A reversing -5 ledger entry is appended and total becomes 10. The original award remains traceable. |
| **Actual result** | Not run as a complete acceptance journey. No case execution recorded. No controlled reversal, anomaly classification, review-list or repeated-failure processing fixture was exercised. Evidence: none for this case. Dependencies: B03, B06. |

Design/automation note: Admin backend action/ledger observation must be documented; Compose-only interaction cannot prove a backend-console operation.

### UAT-A4-01: Flag a network anomaly for review instead of automatically rejecting it

Linked requirement(s): **A4**. Priority: **N**.

| Field | Detail |
|---|---|
| **ID** | UAT-A4-01 |
| **Description** | Flag a network anomaly for review instead of automatically rejecting it |
| **Pre-conditions** | Controlled batch of otherwise eligible attendance; network-share threshold and review workflow agreed. |
| **Procedure** | 1. Sync the controlled high-network-share batch.<br>2. Inspect the supported review interface and attendance outcomes. |
| **Test data** | Proposed batch 10 records, 8 sharing one network; threshold must be confirmed before this can be a concrete acceptance oracle. |
| **Expected result** | Once the fixture exceeds the agreed threshold, the event is flagged for review rather than rejected solely for that network pattern. |
| **Actual result** | Not run as a complete acceptance journey. No case execution recorded. No controlled reversal, anomaly classification, review-list or repeated-failure processing fixture was exercised. Evidence: none for this case. Dependencies: B03, B06. |

### UAT-A4-02: Show repeatedly failed attendance and its reasons in the review list

Linked requirement(s): **A4**. Priority: **N**.

| Field | Detail |
|---|---|
| **ID** | UAT-A4-02 |
| **Description** | Show repeatedly failed attendance and its reasons in the review list |
| **Pre-conditions** | Controlled real rejections reach an agreed repeated-failure threshold; review access available. |
| **Procedure** | 1. Open the supported backend flag list.<br>2. Find the test student.<br>3. Compare listed rejection reasons with known processed records. |
| **Test data** | Proposed student STUDENT-REPEAT-FAIL; 3 invalid records with distinct recorded reasons. Numeric flag threshold remains unconfirmed. |
| **Expected result** | Once the agreed threshold is reached, the student appears with the rejection reasons for each relevant record. |
| **Actual result** | Not run as a complete acceptance journey. No case execution recorded. No controlled reversal, anomaly classification, review-list or repeated-failure processing fixture was exercised. Evidence: none for this case. Dependencies: B03, B06. |

### UAT-X2-01: Reject an expired forwarded QR image

Linked requirement(s): **X2**. Priority: **Not separately specified (exception scenario)**.

| Field | Detail |
|---|---|
| **ID** | UAT-X2-01 |
| **Description** | Reject an expired forwarded QR image |
| **Pre-conditions** | Student is signed in on their enrolled test device; test event is approved; isolated attendance/points state has been reset. Current server token generation time is known; eligible registration; IN session remains open. |
| **Procedure** | 1. Capture an authentic QR image.<br>2. Wait beyond its 10-second validity.<br>3. Scan and complete biometrics; inspect the outcome. |
| **Test data** | QR issued 10:00:00; begin scan after 10:00:11; supplied image is the same authentic expired token. |
| **Expected result** | Token is rejected and no valid attendance/award is created. |
| **Actual result** | Not run as a complete acceptance journey. No case execution recorded. No authentic offline capture, timing/tamper/replay processing or sync result was verified. Evidence: none for this case. Dependencies: B01, B04. |

Design/automation note: Expiry alone does not prove a fresh remote image relay can never succeed. Keep this limitation explicit.

### UAT-X2-02: Recheck QR validity after biometric verification

Linked requirement(s): **X2**. Priority: **Not separately specified (exception scenario)**.

| Field | Detail |
|---|---|
| **ID** | UAT-X2-02 |
| **Description** | Recheck QR validity after biometric verification |
| **Pre-conditions** | Student is signed in on their enrolled test device; test event is approved; isolated attendance/points state has been reset. IN session open; authentic token timing and biometric completion can be controlled. |
| **Procedure** | 1. Scan while the token is initially valid.<br>2. Finish biometric verification only after token expiry.<br>3. Inspect outcome and attendance state. |
| **Test data** | Token issued 10:00:00; scan starts 10:00:05; biometric verification completes 10:00:11. |
| **Expected result** | Record is rejected because the QR is no longer valid after the biometric check; no accepted check-in. |
| **Actual result** | Not run as a complete acceptance journey. No case execution recorded. No authentic offline capture, timing/tamper/replay processing or sync result was verified. Evidence: none for this case. Dependencies: B01, B04. |

### UAT-X3-01: Late capture is rejected even when syncing later

Linked requirement(s): **X3**. Priority: **Not separately specified (exception scenario)**.

| Field | Detail |
|---|---|
| **ID** | UAT-X3-01 |
| **Description** | Late capture is rejected even when syncing later |
| **Pre-conditions** | Student is signed in on their enrolled test device; test event is approved; isolated attendance/points state has been reset. Controlled server-issued evidence is outside its attendance session; offline capture fixture available. |
| **Procedure** | 1. Attempt out-of-window capture.<br>2. Reconnect and allow any queued record to process.<br>3. Inspect final attendance and points. |
| **Test data** | Server session closed; captured token carries an out-of-window server time slot. Authentic controlled fixture required. |
| **Expected result** | No valid attendance or award is accepted from out-of-window evidence. Distinguish local rejection from later server failure. |
| **Actual result** | Not run as a complete acceptance journey. No case execution recorded. No authentic offline capture, timing/tamper/replay processing or sync result was verified. Evidence: none for this case. Dependencies: B01, B04. |

### UAT-X4-01: Reject altered sealed attendance data

Linked requirement(s): **X4**. Priority: **Not separately specified (exception scenario)**.

| Field | Detail |
|---|---|
| **ID** | UAT-X4-01 |
| **Description** | Reject altered sealed attendance data |
| **Pre-conditions** | MDP-approved fixture can alter a genuine captured record without obtaining a new valid server seal; reset baseline. |
| **Procedure** | 1. Capture a genuine record.<br>2. Change its event identifier or time field without updating the seal.<br>3. Sync and inspect the failure and points. |
| **Test data** | Original event EVENT-PB-01 changed to EVENT-PB-OTHER-01; original seal unchanged; baseline total 10. |
| **Expected result** | Seal/integrity validation fails and no award is created for the altered record. |
| **Actual result** | Not run as a complete acceptance journey. No case execution recorded. No authentic offline capture, timing/tamper/replay processing or sync result was verified. Evidence: none for this case. Dependencies: B01, B04. |

Design/automation note: Controlled non-UI tamper setup plus observable processing; do not replace it with a UI-only fake rejection.

### UAT-X5-01: Ignore duplicate attendance and prevent repeated awards

Linked requirement(s): **X5**. Priority: **Not separately specified (exception scenario)**.

| Field | Detail |
|---|---|
| **ID** | UAT-X5-01 |
| **Description** | Ignore duplicate attendance and prevent repeated awards |
| **Pre-conditions** | A genuine eligible attendance/award exists; approved replay fixture can resend the same unique record ID. |
| **Procedure** | 1. Process the valid IN/OUT and award.<br>2. Resubmit the same attendance record ID.<br>3. Inspect accepted attendance count, ledger and total. |
| **Test data** | Same PB-REC-01 ID/payload replayed; one accepted IN and OUT; award 5; baseline 10. |
| **Expected result** | Copies are ignored; only one accepted IN/OUT pair and one +5 award exist; total remains 15. |
| **Actual result** | Not run as a complete acceptance journey. No case execution recorded. No authentic offline capture, timing/tamper/replay processing or sync result was verified. Evidence: none for this case. Dependencies: B01, B04. |

### UAT-X7-01: Reject an upload after the three-month deadline

Linked requirement(s): **X7; S9**. Priority: **Not separately specified (exception scenario)**.

| Field | Detail |
|---|---|
| **ID** | UAT-X7-01 |
| **Description** | Reject an upload after the three-month deadline |
| **Pre-conditions** | Valid pending attendance exists from the original event; controlled-clock environment and exact deadline interpretation agreed. |
| **Procedure** | 1. Keep the record unsynced beyond the defined three-month deadline.<br>2. Reconnect and allow processing.<br>3. Inspect status, reason and total. |
| **Test data** | Proposed event end 1 Dec 2026 11:00 UTC+8; reconnect 2 Mar 2027 11:00 UTC+8; baseline 10. Confirm how three months is computed. |
| **Expected result** | Record is Failed with reason Sync deadline passed and no event points are given. |
| **Actual result** | Not run as a complete acceptance journey. No case execution recorded. No authentic offline capture, timing/tamper/replay processing or sync result was verified. Evidence: none for this case. Dependencies: B01, B04. |

### UAT-C11-01: Committee opens and closes attendance by showing or hiding the QR

Linked requirement(s): **C11**. Priority: **M**.

| Field | Detail |
|---|---|
| **ID** | UAT-C11-01 |
| **Description** | Committee opens and closes attendance by showing or hiding the QR |
| **Pre-conditions** | Committee signed in; event/session fixtures available; eligible student device can scan. |
| **Procedure** | 1. Open Check In and tap the middle button to show its rotating QR.<br>2. Attempt a valid student check-in.<br>3. Close check-in using the supported control and attempt a controlled scan.<br>4. Repeat open/closed behaviour on Check Out with an already checked-in student. |
| **Test data** | EVENT-PB-01; valid current IN/OUT tokens; opened and closed states; fixture must separate closure from token expiry. |
| **Expected result** | The middle button displays the rotating QR; open eligible scans can record attendance; scans while closed record nothing. |
| **Actual result** | Not run as a complete acceptance journey. Committee entry prerequisite failed in a direct-hosted component. No authenticated projector/session/offline QR journey was executed. Evidence: RDY-PB-03. Dependencies: B02, B04. |

Design/automation note: New attendance story assigned provisionally to Person B by feature ownership; confirm with partner.

### UAT-O3-01: Show club statistics across events and periods

Linked requirement(s): **O3**. Priority: **N**.

| Field | Detail |
|---|---|
| **ID** | UAT-O3-01 |
| **Description** | Show club statistics across events and periods |
| **Pre-conditions** | Committee signed in to a club with controlled historical event and attendance data; supported statistics view available. |
| **Procedure** | 1. Open club Statistics.<br>2. Compare overall values and events per month/year with the controlled dataset. |
| **Test data** | Proposed events: 2 in Nov 2026 and 1 in Dec 2026; year total 3; other expected totals explicitly seeded and recorded before execution. |
| **Expected result** | Displayed aggregate statistics and monthly/yearly event counts match the dataset. |
| **Actual result** | Not run as a complete acceptance journey. Controlled month navigation passed. Club participant-count check failed (five bookings versus three attended); expected metric needs confirmation. Authenticated aggregate journey not executed. Evidence: UI-PB-O3-03, UI-PB-O3-04. Dependencies: B02, B05. |

Design/automation note: Replaces the old analytics interpretation of C7. Average time stayed is no longer a stated O3 criterion. Additional overall metrics need definition.

### UAT-O3-02: Show the correct views, sign-ups and participants for one event

Linked requirement(s): **O3**. Priority: **N**.

| Field | Detail |
|---|---|
| **ID** | UAT-O3-02 |
| **Description** | Show the correct views, sign-ups and participants for one event |
| **Pre-conditions** | Committee signed in; one event has controlled views, booking and accepted-attendance counts. |
| **Procedure** | 1. Open Statistics for the selected event.<br>2. Compare each displayed metric with the isolated fixture. |
| **Test data** | EVENT-PB-STATS-01; views 12; sign-ups 5; participants 3. Define unique/repeat view counting and participant inclusion rules with MDP. |
| **Expected result** | Selected event shows 12 views, 5 sign-ups and 3 participants under the agreed metric definitions. |
| **Actual result** | Not run as a complete acceptance journey. Controlled event-statistics UI passed for 12 views, five sign-ups and three attended, and for empty data. Authenticated retrieval and the complete committee journey were not executed. Evidence: UI-PB-O3-01, UI-PB-O3-02. Dependencies: B02, B05. |

## Decisions required before full execution

1. Actual student/committee accounts, registered device setup, real event IDs, QR/session generation and isolated reset/verification methods.
2. Exact three-month deadline calculation (start/end reference, calendar months versus fixed duration, timezone and equality at the deadline).
3. Numeric limits for sync latency, live count updates and QR timing observation; timestamp precision at the attendance-duration boundary.
4. Checkout-completion timestamp, duration eligibility, reason/audit fields and any authorisation requirements beyond the current C7 wording.
5. A4 anomaly/repeated-failure thresholds, review location, processing and point treatment during review.
6. O3 metric definitions (unique views, sign-ups/participant inclusion, overall totals) Person B owns O3 under the established split.
7. X2 still claims that a forwarded photo always expires before use. A fresh relay within 10 seconds is not disproved by an expiry test; clarify the realistic claim.
8. Whether old IN-at-checkout semantics remain supported; UAT-S8-04 is supplementary until agreed.

## Execution and defect recording

For each run, record `Test ID | app commit | test source/method | device/API | data IDs | execution timestamp | actual result | status | evidence | defect/blocker | retest`.

- Passed: executed and expected behaviour verified.
- Failed: observed behaviour contradicts the agreed expectation.
- Blocked: execution was attempted but a required dependency/setup was unavailable.
- Not run: no execution attempted. A design or static source observation is not an executed failure.

Keep component/readiness runs separate from full UAT coverage. A fake success callback, injected sample points value, skipped test or placeholder check cannot establish real attendance, server sync or points awards.

Person A assembles the shared test-plan PDF using both partners' cases. Person B assembles the final report using both partners' actual executions and failure reports. The brief originally expected a 1 December release candidate and a 7 December submission. Atif reports a possible extension to 14 December; confirm the amended deadline/time in Moodle. The final assessed snapshot is still to be agreed.
