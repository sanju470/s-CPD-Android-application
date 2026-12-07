# Requirements and ownership update: 30 November 2026

Source: public `main`, commit `e3e67e76c94188fc6664b941c5f84c66de912119`. This is the working source snapshot, not an MDP-confirmed release candidate. MDP accounts and an agreed snapshot have not been provided, as confirmed by Atif today.

## Why the earlier handover needs this update

The November 23 handover was based on `a62d939fb7dec934d0636a9b7d953b782e3aa138`. Requirements have since changed and story identifiers were reused for different features. Link a test to both its story and source version.

| Area | Previous IDs | Current IDs |
|---|---|---|
| Booking clash warning | S5 | S6 |
| Check-in | S6 | S7 |
| Checkout | S7 | S8 |
| Offline capture | S8 | S9 |
| Automatic sync/status/reasons | S9 | S10 |
| Points/history | S10 | S11 |
| Points removal reason | S11 | S12 |
| Reminders | S12 | S13 |
| Duplicate attendance | Part of X4 | X5 |
| Missing checkout | X5 | X6 |
| Missed sync deadline | X6 | X7 |

Current S4 is booking cancellation. Current S5 is full/available booking presentation. The former waitlist-notification criterion has been removed from the current requirements.

## Proposed updated split

- **Person A**: S1-S6 and S13; C1-C3, C8, plus new C9 (committee login), C10 (pending event editing) and C12 (membership/president permissions); A1/A3 and X1.
- **Person B**: S7-S12; C4-C7; A2/A4; X2-X7. New C11 (opening/closing QR sessions) fits Person B's attendance area. O3 (club/event statistics) continues the optional statistics area formerly described under C7. Confirm these new allocations together.
- **O1/O2** (student/committee calendars): explicitly agree shared-plan ownership or justify any exclusion. Their event/reminder dependencies fit Person A's existing area, but this is a proposal, not an agreement from the partner.
- Current S2 has no priority value; ask MDP to specify one while retaining coverage.

These allocations preserve feature ownership rather than copying obsolete story ranges. Person A still leads shared infrastructure and test-plan assembly; Person B leads final-report assembly. Both own their own design, automation, execution and defect details.

## Changed acceptance rules

- QR rotation/validity: 10 seconds. Token must still be valid after the biometric check.
- Minimum attendance: configurable by club; default 20 minutes.
- Offline sync allowance: three months. Define the precise deadline calculation with MDP.
- Final sync labels: Success / Failed. Late records show Sync deadline passed and receive no points.
- Check-in registration restriction applies to registration-only events.
- C7 is now must-have committee completion of a missing checkout, rather than an analytics criterion. The prior average-stay statistic is not a current O3 acceptance requirement.
- Profile is connected in MainApp. Scan still displays a coming-soon placeholder in this snapshot.

## Common test-case format

Use Lecture 05, printed slide 38 / PDF page 41:

1. ID
2. Description
3. Pre-conditions
4. Procedure
5. Test data
6. Expected result
7. Actual result (filled only after execution)

Include linked story and priority as metadata; keep status, commit, device, evidence and defect links in execution records. Person B's [updated plan](person-b-test-plan.md) includes 36 cases in this format and a crosswalk from the earlier test IDs. Its [JSON source](person-b-test-cases.json) is available for LLM/tool use.

## Draft message for the partner

> I updated our working copy to the latest public main and converted my cases to Lecture 05's seven-field template. The requirements have changed: our old student IDs shifted, QR validity is 10 seconds, minimum stay defaults to 20 minutes, and offline sync allows three months. Your student scope is now S1-S6 plus S13; mine is S7-S12. New C9/C10/C12 fit your existing area; C11 fits my attendance area. O1/O2 calendars and O3 statistics need explicit scope agreement. Please use this change note alongside the original handover so we don't link tests to the wrong story. We still need MDP's accounts and confirmation of the assessment snapshot.

This message is prepared for human review/send; it has not been sent.
