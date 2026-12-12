# Person B complete-journey result register

Prepared 13 December 2026 from 11 December evidence on `c83f0b05083daff85028fdef72b7d8e391bea9aa`. No app tests were rerun.

Not run means no complete case attempt is evidenced. Failed entry checks are recorded separately. A listed dependency does not establish that every dependent case was attempted; no dependent case is retrospectively marked Blocked or Failed.

**Full-journey outcomes: 0 Passed / 0 Failed / 0 Blocked / 36 Not run.**

| Dependency | Meaning |
| --- | --- |
| B01 | Student scanner entry displays Coming soon; authentic QR/biometric capture unavailable through that route. |
| B02 | Committee attendance entry is a placeholder in a directly hosted container; approved committee fixture/access not supplied. |
| B03 | Own live participant query returned zero rows; genuine attended, incomplete and ledger/reversal fixtures unavailable. |
| B04 | Authentic sealed offline records, controlled clock/network processing and verification/reset setup not supplied. |
| B05 | Metric inclusion rules and full authenticated club/event fixtures need agreement. |
| B06 | Controlled admin anomaly/reversal actions, review fixtures and processing thresholds not supplied. |

## UAT-S7-01 - Record a booked student check-in

| Field | Final record |
| --- | --- |
| Requirements | S7 |
| Status | Not run - complete journey |
| Actual result | Entry prerequisite failed. No authentic QR capture, biometric decision or accepted/rejected attendance was tested for this case. |
| Partial methods (executed 11 December) | RDY-PB-01, LIVE-PB-SCAN-01 |
| Dependencies | B01, B02 |
| Finding | PB-F01 |
| Retest | Not rerun during report preparation; agree snapshot and supply prerequisites before full-case execution. |

## UAT-S7-02 - Reject an unregistered student at a registration-only event

| Field | Final record |
| --- | --- |
| Requirements | S7 |
| Status | Not run - complete journey |
| Actual result | Entry prerequisite failed. No authentic QR capture, biometric decision or accepted/rejected attendance was tested for this case. |
| Partial methods (executed 11 December) | RDY-PB-01, LIVE-PB-SCAN-01 |
| Dependencies | B01, B02 |
| Finding | PB-F01 |
| Retest | Not rerun during report preparation; agree snapshot and supply prerequisites before full-case execution. |

## UAT-S7-03 - Reject a mismatching biometric during check-in

| Field | Final record |
| --- | --- |
| Requirements | S7 |
| Status | Not run - complete journey |
| Actual result | Entry prerequisite failed. No authentic QR capture, biometric decision or accepted/rejected attendance was tested for this case. |
| Partial methods (executed 11 December) | RDY-PB-01, LIVE-PB-SCAN-01 |
| Dependencies | B01, B02 |
| Finding | PB-F01 |
| Retest | Not rerun during report preparation; agree snapshot and supply prerequisites before full-case execution. |

## UAT-S7-04 - Reject check-in while the committee has closed it

| Field | Final record |
| --- | --- |
| Requirements | S7; C11 |
| Status | Not run - complete journey |
| Actual result | Entry prerequisite failed. No authentic QR capture, biometric decision or accepted/rejected attendance was tested for this case. |
| Partial methods (executed 11 December) | RDY-PB-01, LIVE-PB-SCAN-01 |
| Dependencies | B01, B02 |
| Finding | PB-F01 |
| Retest | Not rerun during report preparation; agree snapshot and supply prerequisites before full-case execution. |

## UAT-S8-01 - Record valid biometric-protected checkout

| Field | Final record |
| --- | --- |
| Requirements | S8 |
| Status | Not run - complete journey |
| Actual result | Entry prerequisite failed. No authentic QR capture, biometric decision or accepted/rejected attendance was tested for this case. |
| Partial methods (executed 11 December) | RDY-PB-01, LIVE-PB-SCAN-01 |
| Dependencies | B01, B02 |
| Finding | PB-F01 |
| Retest | Not rerun during report preparation; agree snapshot and supply prerequisites before full-case execution. |

## UAT-S8-02 - Reject checkout without check-in

| Field | Final record |
| --- | --- |
| Requirements | S8 |
| Status | Not run - complete journey |
| Actual result | Entry prerequisite failed. No authentic QR capture, biometric decision or accepted/rejected attendance was tested for this case. |
| Partial methods (executed 11 December) | RDY-PB-01, LIVE-PB-SCAN-01 |
| Dependencies | B01, B02 |
| Finding | PB-F01 |
| Retest | Not rerun during report preparation; agree snapshot and supply prerequisites before full-case execution. |

## UAT-S8-03 - Reject checkout after it is closed

| Field | Final record |
| --- | --- |
| Requirements | S8; C11 |
| Status | Not run - complete journey |
| Actual result | Entry prerequisite failed. No authentic QR capture, biometric decision or accepted/rejected attendance was tested for this case. |
| Partial methods (executed 11 December) | RDY-PB-01, LIVE-PB-SCAN-01 |
| Dependencies | B01, B02 |
| Finding | PB-F01 |
| Retest | Not rerun during report preparation; agree snapshot and supply prerequisites before full-case execution. |

## UAT-S8-04 - An IN token must not create an OUT attendance record

| Field | Final record |
| --- | --- |
| Requirements | S8; C4 |
| Status | Not run - complete journey |
| Actual result | Entry prerequisite failed. No authentic QR capture, biometric decision or accepted/rejected attendance was tested for this case. |
| Partial methods (executed 11 December) | RDY-PB-01, LIVE-PB-SCAN-01 |
| Dependencies | B01, B02 |
| Finding | PB-F01 |
| Retest | Not rerun during report preparation; agree snapshot and supply prerequisites before full-case execution. |

## UAT-S9-01 - Save an offline attendance scan as Pending

| Field | Final record |
| --- | --- |
| Requirements | S9 |
| Status | Not run - complete journey |
| Actual result | No case execution recorded. No authentic offline capture, timing/tamper/replay processing or sync result was verified. |
| Partial methods (executed 11 December) | None |
| Dependencies | B01, B04 |
| Finding | None established for this case |
| Retest | Not rerun during report preparation; agree snapshot and supply prerequisites before full-case execution. |

## UAT-S9-02 - Sync a genuine pending record within the three-month allowance

| Field | Final record |
| --- | --- |
| Requirements | S9 |
| Status | Not run - complete journey |
| Actual result | No case execution recorded. No authentic offline capture, timing/tamper/replay processing or sync result was verified. |
| Partial methods (executed 11 December) | None |
| Dependencies | B01, B04 |
| Finding | None established for this case |
| Retest | Not rerun during report preparation; agree snapshot and supply prerequisites before full-case execution. |

## UAT-S10-01 - Automatically synchronise valid pending attendance

| Field | Final record |
| --- | --- |
| Requirements | S10 |
| Status | Not run - complete journey |
| Actual result | No case execution recorded. No authentic offline capture, timing/tamper/replay processing or sync result was verified. |
| Partial methods (executed 11 December) | None |
| Dependencies | B01, B04 |
| Finding | None established for this case |
| Retest | Not rerun during report preparation; agree snapshot and supply prerequisites before full-case execution. |

## UAT-S10-02 - Explain a failed sync

| Field | Final record |
| --- | --- |
| Requirements | S10 |
| Status | Not run - complete journey |
| Actual result | No case execution recorded. No authentic offline capture, timing/tamper/replay processing or sync result was verified. |
| Partial methods (executed 11 December) | None |
| Dependencies | B01, B04 |
| Finding | None established for this case |
| Retest | Not rerun during report preparation; agree snapshot and supply prerequisites before full-case execution. |

## UAT-S11-01 - Credit an eligible verified attendance once

| Field | Final record |
| --- | --- |
| Requirements | S11 |
| Status | Not run - complete journey |
| Actual result | Own profile read and stored-total rendering passed; own participant count was zero. This does not verify the case-specific award, eligibility, incomplete status or removal reason. |
| Partial methods (executed 11 December) | LIVE-PB-PROFILE-01, LIVE-PB-PROFILE-02, LIVE-PB-HISTORY-01 |
| Dependencies | B01, B03 |
| Finding | None established for this case |
| Retest | Not rerun during report preparation; agree snapshot and supply prerequisites before full-case execution. |

## UAT-S11-02 - Missing checkout stays Incomplete with no award

| Field | Final record |
| --- | --- |
| Requirements | S11; X6 |
| Status | Not run - complete journey |
| Actual result | Own profile read and stored-total rendering passed; own participant count was zero. This does not verify the case-specific award, eligibility, incomplete status or removal reason. |
| Partial methods (executed 11 December) | LIVE-PB-PROFILE-01, LIVE-PB-PROFILE-02, LIVE-PB-HISTORY-01 |
| Dependencies | B01, B03 |
| Finding | None established for this case |
| Retest | Not rerun during report preparation; agree snapshot and supply prerequisites before full-case execution. |

## UAT-S11-03 - Reject a stay just below the default minimum

| Field | Final record |
| --- | --- |
| Requirements | S11 |
| Status | Not run - complete journey |
| Actual result | Own profile read and stored-total rendering passed; own participant count was zero. This does not verify the case-specific award, eligibility, incomplete status or removal reason. |
| Partial methods (executed 11 December) | LIVE-PB-PROFILE-01, LIVE-PB-PROFILE-02, LIVE-PB-HISTORY-01 |
| Dependencies | B01, B03 |
| Finding | None established for this case |
| Retest | Not rerun during report preparation; agree snapshot and supply prerequisites before full-case execution. |

## UAT-S11-04 - Award points at exactly the default minimum

| Field | Final record |
| --- | --- |
| Requirements | S11 |
| Status | Not run - complete journey |
| Actual result | Own profile read and stored-total rendering passed; own participant count was zero. This does not verify the case-specific award, eligibility, incomplete status or removal reason. |
| Partial methods (executed 11 December) | LIVE-PB-PROFILE-01, LIVE-PB-PROFILE-02, LIVE-PB-HISTORY-01 |
| Dependencies | B01, B03 |
| Finding | None established for this case |
| Retest | Not rerun during report preparation; agree snapshot and supply prerequisites before full-case execution. |

## UAT-S11-05 - Respect a club-defined minimum instead of defaulting to 20 minutes

| Field | Final record |
| --- | --- |
| Requirements | S11 |
| Status | Not run - complete journey |
| Actual result | Own profile read and stored-total rendering passed; own participant count was zero. This does not verify the case-specific award, eligibility, incomplete status or removal reason. |
| Partial methods (executed 11 December) | LIVE-PB-PROFILE-01, LIVE-PB-PROFILE-02, LIVE-PB-HISTORY-01 |
| Dependencies | B01, B03 |
| Finding | None established for this case |
| Retest | Not rerun during report preparation; agree snapshot and supply prerequisites before full-case execution. |

## UAT-S12-01 - Student sees removed points and the reason

| Field | Final record |
| --- | --- |
| Requirements | S12 |
| Status | Not run - complete journey |
| Actual result | Own profile read and stored-total rendering passed; own participant count was zero. This does not verify the case-specific award, eligibility, incomplete status or removal reason. |
| Partial methods (executed 11 December) | LIVE-PB-PROFILE-01, LIVE-PB-PROFILE-02, LIVE-PB-HISTORY-01 |
| Dependencies | B01, B03 |
| Finding | None established for this case |
| Retest | Not rerun during report preparation; agree snapshot and supply prerequisites before full-case execution. |

## UAT-C4-01 - Display and rotate a full-screen QR every 10 seconds

| Field | Final record |
| --- | --- |
| Requirements | C4 |
| Status | Not run - complete journey |
| Actual result | Committee entry prerequisite failed in a direct-hosted component. No authenticated projector/session/offline QR journey was executed. |
| Partial methods (executed 11 December) | RDY-PB-03 |
| Dependencies | B02, B04 |
| Finding | PB-F02 |
| Retest | Not rerun during report preparation; agree snapshot and supply prerequisites before full-case execution. |

## UAT-C4-02 - Mirror and scan a readable projector QR

| Field | Final record |
| --- | --- |
| Requirements | C4 |
| Status | Not run - complete journey |
| Actual result | Committee entry prerequisite failed in a direct-hosted component. No authenticated projector/session/offline QR journey was executed. |
| Partial methods (executed 11 December) | RDY-PB-03 |
| Dependencies | B02, B04 |
| Finding | PB-F02 |
| Retest | Not rerun during report preparation; agree snapshot and supply prerequisites before full-case execution. |

## UAT-C5-01 - Keep prepared event QR rotating offline

| Field | Final record |
| --- | --- |
| Requirements | C5 |
| Status | Not run - complete journey |
| Actual result | Committee entry prerequisite failed in a direct-hosted component. No authenticated projector/session/offline QR journey was executed. |
| Partial methods (executed 11 December) | RDY-PB-03 |
| Dependencies | B02, B04 |
| Finding | PB-F02 |
| Retest | Not rerun during report preparation; agree snapshot and supply prerequisites before full-case execution. |

## UAT-C5-02 - Block unprepared event projector mode offline

| Field | Final record |
| --- | --- |
| Requirements | C5 |
| Status | Not run - complete journey |
| Actual result | Committee entry prerequisite failed in a direct-hosted component. No authenticated projector/session/offline QR journey was executed. |
| Partial methods (executed 11 December) | RDY-PB-03 |
| Dependencies | B02, B04 |
| Finding | PB-F02 |
| Retest | Not rerun during report preparation; agree snapshot and supply prerequisites before full-case execution. |

## UAT-C6-01 - Update the live attendance count

| Field | Final record |
| --- | --- |
| Requirements | C6 |
| Status | Not run - complete journey |
| Actual result | Production count query passed on local synthetic records. Automatic UI updates following genuine accepted attendance and update latency were not tested. |
| Partial methods (executed 11 December) | LOCAL-PB-C6-01, RDY-PB-03 |
| Dependencies | B01, B02 |
| Finding | PB-F02 |
| Retest | Not rerun during report preparation; agree snapshot and supply prerequisites before full-case execution. |

## UAT-C7-01 - Committee completes a forgotten checkout

| Field | Final record |
| --- | --- |
| Requirements | C7; X6 |
| Status | Not run - complete journey |
| Actual result | Two callback component checks and seven local persistence/connected-editor checks passed. No deployed committee authorization or genuine forgotten-checkout journey was executed. |
| Partial methods (executed 11 December) | UI-PB-C7-01, UI-PB-C7-02, LOCAL-PB-C7-01, LOCAL-PB-C7-02, LOCAL-PB-C7-03, LOCAL-PB-C7-04, LOCAL-PB-C7-05, LOCAL-PB-C7-06, LOCAL-PB-C7-07 |
| Dependencies | B02, B03 |
| Finding | None established for this case |
| Retest | Not rerun during report preparation; agree snapshot and supply prerequisites before full-case execution. |

## UAT-A2-01 - Append a reversing ledger entry and update the total

| Field | Final record |
| --- | --- |
| Requirements | A2 |
| Status | Not run - complete journey |
| Actual result | No case execution recorded. No controlled reversal, anomaly classification, review-list or repeated-failure processing fixture was exercised. |
| Partial methods (executed 11 December) | None |
| Dependencies | B03, B06 |
| Finding | None established for this case |
| Retest | Not rerun during report preparation; agree snapshot and supply prerequisites before full-case execution. |

## UAT-A4-01 - Flag a network anomaly for review instead of automatically rejecting it

| Field | Final record |
| --- | --- |
| Requirements | A4 |
| Status | Not run - complete journey |
| Actual result | No case execution recorded. No controlled reversal, anomaly classification, review-list or repeated-failure processing fixture was exercised. |
| Partial methods (executed 11 December) | None |
| Dependencies | B03, B06 |
| Finding | None established for this case |
| Retest | Not rerun during report preparation; agree snapshot and supply prerequisites before full-case execution. |

## UAT-A4-02 - Show repeatedly failed attendance and its reasons in the review list

| Field | Final record |
| --- | --- |
| Requirements | A4 |
| Status | Not run - complete journey |
| Actual result | No case execution recorded. No controlled reversal, anomaly classification, review-list or repeated-failure processing fixture was exercised. |
| Partial methods (executed 11 December) | None |
| Dependencies | B03, B06 |
| Finding | None established for this case |
| Retest | Not rerun during report preparation; agree snapshot and supply prerequisites before full-case execution. |

## UAT-X2-01 - Reject an expired forwarded QR image

| Field | Final record |
| --- | --- |
| Requirements | X2 |
| Status | Not run - complete journey |
| Actual result | No case execution recorded. No authentic offline capture, timing/tamper/replay processing or sync result was verified. |
| Partial methods (executed 11 December) | None |
| Dependencies | B01, B04 |
| Finding | None established for this case |
| Retest | Not rerun during report preparation; agree snapshot and supply prerequisites before full-case execution. |

## UAT-X2-02 - Recheck QR validity after biometric verification

| Field | Final record |
| --- | --- |
| Requirements | X2 |
| Status | Not run - complete journey |
| Actual result | No case execution recorded. No authentic offline capture, timing/tamper/replay processing or sync result was verified. |
| Partial methods (executed 11 December) | None |
| Dependencies | B01, B04 |
| Finding | None established for this case |
| Retest | Not rerun during report preparation; agree snapshot and supply prerequisites before full-case execution. |

## UAT-X3-01 - Late capture is rejected even when syncing later

| Field | Final record |
| --- | --- |
| Requirements | X3 |
| Status | Not run - complete journey |
| Actual result | No case execution recorded. No authentic offline capture, timing/tamper/replay processing or sync result was verified. |
| Partial methods (executed 11 December) | None |
| Dependencies | B01, B04 |
| Finding | None established for this case |
| Retest | Not rerun during report preparation; agree snapshot and supply prerequisites before full-case execution. |

## UAT-X4-01 - Reject altered sealed attendance data

| Field | Final record |
| --- | --- |
| Requirements | X4 |
| Status | Not run - complete journey |
| Actual result | No case execution recorded. No authentic offline capture, timing/tamper/replay processing or sync result was verified. |
| Partial methods (executed 11 December) | None |
| Dependencies | B01, B04 |
| Finding | None established for this case |
| Retest | Not rerun during report preparation; agree snapshot and supply prerequisites before full-case execution. |

## UAT-X5-01 - Ignore duplicate attendance and prevent repeated awards

| Field | Final record |
| --- | --- |
| Requirements | X5 |
| Status | Not run - complete journey |
| Actual result | No case execution recorded. No authentic offline capture, timing/tamper/replay processing or sync result was verified. |
| Partial methods (executed 11 December) | None |
| Dependencies | B01, B04 |
| Finding | None established for this case |
| Retest | Not rerun during report preparation; agree snapshot and supply prerequisites before full-case execution. |

## UAT-X7-01 - Reject an upload after the three-month deadline

| Field | Final record |
| --- | --- |
| Requirements | X7; S9 |
| Status | Not run - complete journey |
| Actual result | No case execution recorded. No authentic offline capture, timing/tamper/replay processing or sync result was verified. |
| Partial methods (executed 11 December) | None |
| Dependencies | B01, B04 |
| Finding | None established for this case |
| Retest | Not rerun during report preparation; agree snapshot and supply prerequisites before full-case execution. |

## UAT-C11-01 - Committee opens and closes attendance by showing or hiding the QR

| Field | Final record |
| --- | --- |
| Requirements | C11 |
| Status | Not run - complete journey |
| Actual result | Committee entry prerequisite failed in a direct-hosted component. No authenticated projector/session/offline QR journey was executed. |
| Partial methods (executed 11 December) | RDY-PB-03 |
| Dependencies | B02, B04 |
| Finding | PB-F02 |
| Retest | Not rerun during report preparation; agree snapshot and supply prerequisites before full-case execution. |

## UAT-O3-01 - Show club statistics across events and periods

| Field | Final record |
| --- | --- |
| Requirements | O3 |
| Status | Not run - complete journey |
| Actual result | Controlled month navigation passed. Club participant-count check failed (five bookings versus three attended); expected metric needs confirmation. Authenticated aggregate journey not executed. |
| Partial methods (executed 11 December) | UI-PB-O3-03, UI-PB-O3-04 |
| Dependencies | B02, B05 |
| Finding | PB-O01 |
| Retest | Not rerun during report preparation; agree snapshot and supply prerequisites before full-case execution. |

## UAT-O3-02 - Show the correct views, sign-ups and participants for one event

| Field | Final record |
| --- | --- |
| Requirements | O3 |
| Status | Not run - complete journey |
| Actual result | Controlled event-statistics UI passed for 12 views, five sign-ups and three attended, and for empty data. Authenticated retrieval and the complete committee journey were not executed. |
| Partial methods (executed 11 December) | UI-PB-O3-01, UI-PB-O3-02 |
| Dependencies | B02, B05 |
| Finding | None established for this case |
| Retest | Not rerun during report preparation; agree snapshot and supply prerequisites before full-case execution. |
