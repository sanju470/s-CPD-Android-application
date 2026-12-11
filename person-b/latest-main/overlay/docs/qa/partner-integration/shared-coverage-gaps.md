# Shared backlog: requirements left unallocated by the partner package

Prepared 7 December 2026 against MDP commit 17f35ee. These are **five designs only, Not run**, with proposed fixtures and proposed Person A ownership because they concern membership access and calendars. Confirm ownership with Sanjivan. Person B already retains O3 statistics, C11 attendance session controls and X7 sync-deadline coverage.

Together with Person A's 46 and Person B's 36 designs, these provide **87 planned cases** across all 39 current requirement/scenario IDs. This is design coverage, not execution or complete automation coverage. S2's missing source priority still needs clarification. Calendar exclusion based on ComingSoon is now stale: both role calendars are connected in the latest source.

## UAT-C12-01: committee views and searches club people

Linked story: C12 (N).

| Field | Detail |
|---|---|
| **ID** | UAT-C12-01 |
| **Description** | Committee can view and search their club's member and committee lists. |
| **Pre-conditions** | Approved test committee account linked to QA Club A; isolated seeded member/committee data; authenticated UI available. |
| **Procedure** | 1. Open Committee & Members. 2. Inspect members and committee. 3. Search for the seeded person. 4. Search for a nonmatching name. |
| **Test data** | Proposed records: QA Student Alpha (member), QA Student Beta (committee), query Alpha, then NoMatchQA. Actual account/club IDs must be supplied. |
| **Expected result** | Correct people are listed; search restricts the displayed results appropriately; no-match search has an empty result. |
| **Actual result** | Not run. |

## UAT-C12-02: president manages people and club details

Linked story: C12 (N).

| Field | Detail |
|---|---|
| **ID** | UAT-C12-02 |
| **Description** | The president can perform the authorised membership and club-detail actions. |
| **Pre-conditions** | MDP-approved test backend, president account and disposable club/member fixtures; reset process agreed. |
| **Procedure** | 1. Add the seeded test member. 2. Verify membership after reloading. 3. Remove the member and verify removal. 4. Edit the club description and verify persistence. |
| **Test data** | QA President; QA Club A; QA Student Gamma; description QA updated description. No production records are to be changed. |
| **Expected result** | Each authorised change persists for the correct club and is visible after reload. |
| **Actual result** | Not run. |

## UAT-C12-03: non-president cannot make protected changes

Linked story: C12 (N).

| Field | Detail |
|---|---|
| **ID** | UAT-C12-03 |
| **Description** | Server refuses protected membership/club changes by a non-president. |
| **Pre-conditions** | Authorised test backend with deployed rules; non-president committee account; known untouched fixtures and controlled direct-request mechanism. |
| **Procedure** | 1. Inspect available UI actions. 2. Attempt each protected add/remove/edit request using the non-president session through the agreed test mechanism. 3. Inspect refusal and unchanged data. |
| **Test data** | QA Committee (not president); QA Club A; QA Student Gamma; attempted description Unauthorised QA change. |
| **Expected result** | Server denies the protected changes and data stays unchanged. Hidden buttons alone do not establish server enforcement. |
| **Actual result** | Not run. |

## UAT-O1-01: student calendar shows registered events and provides a reminder

Linked story: O1 (N).

| Field | Detail |
|---|---|
| **ID** | UAT-O1-01 |
| **Description** | Registered events appear on their calendar dates and the student receives the agreed upcoming-event notification. |
| **Pre-conditions** | Test student registered for two isolated events; controlled clock and notification permission/device state; reminder timing agreed. |
| **Procedure** | 1. Open Calendar in the event month. 2. Inspect the registered event dates and coloured indicators. 3. Select each date and inspect event details. 4. Advance controlled time to the agreed reminder point and observe notification delivery. |
| **Test data** | Proposed events QA Calendar A on 10 December and QA Calendar B on 11 December; an unregistered control event. Actual supported dates/IDs and the meaning of about to start require agreement. |
| **Expected result** | Registered events have coloured date indicators and correct detail association; the agreed upcoming-event notification is delivered. Visual indicator inspection and system notification steps must be documented if partly manual. |
| **Actual result** | Not run. |

## UAT-O2-01: committee calendar shows its club's events and provides a reminder

Linked story: O2 (N).

| Field | Detail |
|---|---|
| **ID** | UAT-O2-01 |
| **Description** | Committee calendar shows the selected club's events on their dates and supplies the agreed reminder. |
| **Pre-conditions** | Test committee linked to QA Club A, seeded events in Club A and a control Club B; agreed calendar inclusion and reminder timing policies. |
| **Procedure** | 1. Open committee Calendar. 2. Inspect the event dates and coloured indicators. 3. Select a date and inspect associated events. 4. Observe the reminder at the agreed controlled time. |
| **Test data** | QA Club A event on 10 December; QA Club B control event on the same date; actual IDs/times to be supplied. Clarify approved-only versus other event statuses for this story. |
| **Expected result** | The selected club's eligible events appear on the correct dates, with a delivered upcoming-event reminder. An unrelated club's event is not presented as belonging to QA Club A. |
| **Actual result** | Not run. |
