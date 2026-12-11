# Local account-free integration checks

Baseline: MDP `17f35ee`. These supplement the 36 Person B full UAT designs. All fixtures are disposable local documents; no deployed account/authorisation is represented. Expected results are fixed independently of the returned values. Actual outcomes are recorded in the dated local-results record.

## LOCAL-PB-C7-01

| Lecture field | Detail |
|---|---|
| ID | LOCAL-PB-C7-01 |
| Description | Update an existing booking with attendance times without losing metadata. |
| Pre-conditions | Local demo emulator running; one generated booking row exists. |
| Procedure | Seed attended=false with registration timestamp and marker; call production saveAttendance; read document from server. |
| Test data | qa-booked; fixed check-in; checkout 25 minutes later; preserve marker. |
| Expected result | attended=true; exact timestamps saved; original UID/event/registration/marker retained. |
| Actual result | See dated local-results record; full C7 not inferred. |

## LOCAL-PB-C7-02

| Lecture field | Detail |
|---|---|
| ID | LOCAL-PB-C7-02 |
| Description | Create attendance for a person without a prior booking row. |
| Pre-conditions | Local demo emulator; generated row does not exist. |
| Procedure | Confirm absent; call production saveAttendance; read from server. |
| Test data | qa-walkin; check-in and checkout 25 minutes apart. |
| Expected result | One row with correct UID/event, attended=true, registration timestamp and checkout. |
| Actual result | See dated local-results record; no live eligibility decision tested. |

## LOCAL-PB-C7-03

| Lecture field | Detail |
|---|---|
| ID | LOCAL-PB-C7-03 |
| Description | Clearing a previously saved checkout removes its stored value. |
| Pre-conditions | Local demo attendance row has both timestamps. |
| Procedure | Save both times; save same row with null checkout; read from server. |
| Test data | qa-clear; checkout=null on second save. |
| Expected result | checkOut field removed; checkIn retained; attended flag remains true under current manager contract. |
| Actual result | See dated local-results record; this is not evidence of award eligibility. |

## LOCAL-PB-C7-04

| Lecture field | Detail |
|---|---|
| ID | LOCAL-PB-C7-04 |
| Description | Repeated manual attendance edits update one row and reload correctly. |
| Pre-conditions | Local demo emulator; unique generated event ID. |
| Procedure | Save attendance twice with revised checkout; query server row count; reload through production participation reader. |
| Test data | qa-repeat; initial stay 25 minutes, revised stay 30 minutes. |
| Expected result | Exactly one row; reader returns revised checkout and no error. |
| Actual result | See dated local-results record; QR replay/ledger deduplication is not tested. |

## LOCAL-PB-C6-01

| Lecture field | Detail |
|---|---|
| ID | LOCAL-PB-C6-01 |
| Description | Attended count excludes unmarked bookings and a different event. |
| Pre-conditions | Local demo emulator; generated event with one attended and one unattended row, plus another event's attended row. |
| Procedure | Seed records; invoke production countAttended; inspect returned value and error. |
| Test data | Target event: attended flags true/false; control event: true. |
| Expected result | Count=1; error=null. |
| Actual result | See dated local-results record; live UI refresh is not inferred. |

## LOCAL-PB-C7-05

| Lecture field | Detail |
|---|---|
| ID | LOCAL-PB-C7-05 |
| Description | Complete a checkout through the real Firebase-connected attendance screen. |
| Pre-conditions | Local demo row has check-in and no checkout; local user profile; page hosted directly without login. |
| Procedure | Open Participants and Edit; enter valid checkout; save; observe refreshed row; read server document. |
| Test data | QA Local Student; check-in 1 Dec 2026 10:00; checkout 10:25 in emulator timezone. |
| Expected result | Editor closes; table shows 01/12/26 10:25; persisted checkout equals the entered time; attended=true. |
| Actual result | See dated local-results record; deployed role authorisation and QR check-in not tested. |

## LOCAL-PB-C7-06

| Lecture field | Detail |
|---|---|
| ID | LOCAL-PB-C7-06 |
| Description | Reject invalid checkout text without a database write. |
| Pre-conditions | Same local connected page and absent checkout. |
| Procedure | Edit checkout to invalid text and Save; inspect message and server document. |
| Test data | not-a-date. |
| Expected result | Format error displayed; editor remains; no checkout field is written. |
| Actual result | See dated local-results record. |

## LOCAL-PB-C7-07

| Lecture field | Detail |
|---|---|
| ID | LOCAL-PB-C7-07 |
| Description | Reject a checkout before check-in through the connected page. |
| Pre-conditions | Local participant checked in at 10:00; no checkout. |
| Procedure | Edit checkout to 09:59 and Save; inspect message and server document. |
| Test data | 1 Dec 2026, check-in 10:00, requested checkout 09:59. |
| Expected result | Chronology error shown; editor remains; no checkout stored; original check-in preserved. |
| Actual result | See dated local-results record. |
