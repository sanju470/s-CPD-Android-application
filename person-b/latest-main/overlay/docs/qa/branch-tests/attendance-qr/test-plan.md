# Supplementary QR prototype checks

Candidate: MDP attendance-qr / b285e68, 9 December 2026. These are five component/rule checks, separate from the original 36 Person B acceptance designs. The current C4/X2 requirements remain 10 seconds. All secrets/events are synthetic test fixtures. Actual outcomes are recorded separately in the dated execution record.

## QR-PB-C4-01

| Lecture field | Detail |
|---|---|
| ID | QR-PB-C4-01 |
| Description | Refresh the QR at the required 10-second boundary. |
| Pre-conditions | Candidate ProjectorLogic available; controlled local timestamps; no login needed. |
| Procedure | Generate projector display at issuedAt+9,999 ms and +10,000 ms; compare payloads. |
| Test data | issuedAt=3,000,000 ms, a boundary for both 10s and 15s intervals; QA event/secret; purpose IN. |
| Expected result | QR payload changes at the 10-second boundary (C4). |
| Actual result | See qr-candidate-2026-12-09.json; do not infer full projector/mirroring acceptance. |

## QR-PB-X2-01

| Lecture field | Detail |
|---|---|
| ID | QR-PB-X2-01 |
| Description | Reject a code verified after the 10-second validity limit. |
| Pre-conditions | Candidate AttendanceToken available; controlled times. |
| Procedure | Generate valid code at a slot boundary; confirm initially valid; verify it at +10,001 ms. |
| Test data | issuedAt=3,000,000 ms; same event/secret/purpose and original code. |
| Expected result | Original code is rejected after 10 seconds (X2). |
| Actual result | See dated structured results; biometric API and backend verification are outside this check. |

## QR-PB-X2-02

| Lecture field | Detail |
|---|---|
| ID | QR-PB-X2-02 |
| Description | Previous-slot grace must not allow an almost 30-second-old code. |
| Pre-conditions | Same controlled candidate helper setup. |
| Procedure | Generate code at slot boundary; verify original code at +29,999 ms. |
| Test data | Synthetic secret/event, purpose IN, original slot/code. |
| Expected result | Code is rejected because its age exceeds X2's 10-second limit. |
| Actual result | See dated results; this checks local helper grace, not a live replay or point award. |

## QR-PB-UI-01

| Lecture field | Detail |
|---|---|
| ID | QR-PB-UI-01 |
| Description | Backup code starts hidden, can be revealed and can be hidden again. |
| Pre-conditions | Direct-hosted real ProjectorScreen; synthetic event/secret. |
| Procedure | Confirm backup label absent; press Show backup code; inspect label; press Hide backup code. |
| Test data | QA prototype event; normal stateful screen controls. |
| Expected result | Backup label follows hidden, visible, hidden states. This is the prototype UI contract. |
| Actual result | See dated results; QR scanning/readability/mirroring is not asserted. |

## QR-PB-UI-02

| Lecture field | Detail |
|---|---|
| ID | QR-PB-UI-02 |
| Description | Switching to checkout hides the previously revealed backup and changes the heading. |
| Pre-conditions | Actual stateful ProjectorScreen, IN initially selected. |
| Procedure | Reveal backup; press Check-out; inspect backup state and screen heading. |
| Test data | Synthetic event/secret; no attendance record. |
| Expected result | Backup hidden; Show backup code button present; heading Scan to CHECK OUT. |
| Actual result | See dated results; no authenticated session open/close or student checkout is represented. |
