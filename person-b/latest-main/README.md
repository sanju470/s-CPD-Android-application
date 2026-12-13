# Latest-main Person B handover — 11 December 2026

**Historical snapshot:** the [final combined delivery prepared 14 December](../final-delivery-572550d/README.md) aligns both contributions to 572550d and contains newer execution evidence. This folder remains the original c83f0b0 handover; do not transfer its results to a different build.

Use this folder for **MDP c83f0b0**, not the older person-b/overlay (17f35ee). The old overlay and v2/v3 packages remain historical evidence. This folder is QA source/docs, not a standalone Android app.

**13 December preparation:** the [report contribution and 36-case result register](../submission-preparation/2026-12-13/README.md) reconciles the available evidence without a new app run. The tracked plan/JSON now includes explicit complete-journey statuses; the original 11 December versions are archived. The existing v4 ZIP is unchanged historical content, not a regenerated 13 December package.

- [Run instructions](overlay/docs/qa/latest-main/README.md)
- [Current results and raw evidence](overlay/docs/qa/latest-main/execution-2026-12-11.md)
- [36 lecture-format acceptance designs](overlay/docs/qa/person-b-test-plan.md)
- [New live checks](overlay/docs/qa/latest-main/live-test-cases.md)
- [Test-only build patch](overlay/docs/qa/latest-main/test-build.patch)

Verified: **19/3 local instrumentation, 4/1 live student checks, 58/0 unit regression** (passed/failed). All eight local database/editor methods passed. Actual student login/session, profile read, persisted totals UI and own participant reader passed. Student's participant query has 0 rows: no real attendance/history/award fixture was tested. Scanner remains a placeholder after actual login; committee Attendance is also a placeholder. Club participant metric is still a candidate discrepancy.

Apply overlay/app/src/androidTest and overlay/docs/qa to a clean/separate MDP checkout pinned to `c83f0b05083daff85028fdef72b7d8e391bea9aa`; review/apply the build patch. The provided app/build.gradle.kts is a reference. Do not overlay old Person A imports or old MDP unit/profile sources from the historical package onto this checkout. Existing MDP regression sources already live at the correct paths in the base commit; the 55-case Person A suite must be obtained from its author and ported/reviewed separately.

No production Kotlin was edited. ParticipationManager moved packages and uses participants/coroutine readers; SignUps/course models and club event UI imports were adapted. The local runner still isolates fake writes in demo-sqa-local. The live runner uses runtime prompts/app-private input and credential-redacted UTF-8 evidence; no credentials or personal profile screenshots are included. Authentication sessions are created and cleanup requests revocation/signs out; business data is read-only.

Keep failed assertions and pending full UAT cases explicit. Ask for committee access, second student, seeded attended/ledger fixtures and approved backend write/reset procedures before full tests. Latest main was selected by Atif for this run, not confirmed by MDP as the final release candidate. The unmerged QR prototype timing results remain separate historical evidence.
