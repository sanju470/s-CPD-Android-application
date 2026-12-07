# INT-DEF-002: reminder timing rule differs from S13

Date: 7 December 2026. App: `17f35ee`. Owner area: Person A, S13. Local finding; not sent or published.

Expected: reminder scheduled one hour before a booked event, per S13. Actual: ReminderRules returns 30 minutes before. Reproduced by PersonAReminderUatTest.uat_S13_01_reminderRule_mustScheduleOneHourBeforeBookedEvent using the real production rule. The one-hour assertion remains unchanged.

Status: Open requirement/rule mismatch. Decide with MDP whether to implement one hour or formally change the requirement. This rule test does not establish notification delivery, permissions, timezone or killed-app behaviour. [Runtime evidence](../evidence/combined-2026-12-07-retry-instrumentation.txt), [latest record](../partner-integration/latest-results-2026-12-07.md).
