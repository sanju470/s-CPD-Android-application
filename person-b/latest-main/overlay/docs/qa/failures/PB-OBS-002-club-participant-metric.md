# PB-OBS-002: club and event participant metrics disagree

Date: 7 December 2026. App: `17f35ee`. Requirement area: optional O3. **Candidate discrepancy; acceptance definition pending MDP confirmation.** Local finding; not sent or published.

Controlled input: one approved event, five participation records, three attended=true and two attended=false. EventStatistics correctly displays five signups and three actual participants. ClubStatistics.buildEventStats counts all five records; the club average participants row displays five. The test expected three actual attendees and failed. Source currently comments that all signups are used because attendance is not fully implemented.

Reproduce: run PersonBStatisticsAndAttendanceUiTest.clubStatistics_countsAttendedStudentsRatherThanEverySignup. No live Firestore writes are needed. Ask MDP whether club participants should mean bookings or actual attendance; align the implementation/label/acceptance oracle with the agreed answer. Keep the observed mismatch separate from confirmed acceptance failure until then. [Raw evidence](../evidence/combined-2026-12-07-retry-instrumentation.txt), [latest record](../partner-integration/latest-results-2026-12-07.md).


## Latest-main retest: 11 December 2026

On c83f0b0, the ported synthetic 5-booking/3-attended dataset still produces 5 club participants; the expected-3 assertion fails. Event statistics remains 5 signups/3 participants. Status remains candidate discrepancy pending the agreed club metric definition. [Current results](../latest-main/execution-2026-12-11.md).
