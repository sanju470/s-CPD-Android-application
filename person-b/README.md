# Person B — Atif's testing and handover

Updated 14 December 2026. This folder contains Person B's QA work and the reconciled combined test package. It is an **overlay for the MDP Android project**, not a standalone Android application. This branch starts from Person-A (`4c2cdef`); the existing Person A files are preserved.

## Final combined delivery: SQA Group 11 / MDP Group K

Use the [final delivery folder](final-delivery-572550d/README.md) and [submission ZIP](COMP3033-Assignment2-SQAGroup11-MDPGroupK.zip). The assessed commit is **572550d**, matching the supplied fixed partner package at Atif's request. The package contains one combined test-plan PDF, one combined final-report PDF, Kotlin source-only UI tests/helpers, repeat instructions and fresh evidence. All 109 designs are traced across the 39 current requirement/scenario IDs. PA-/PB- case prefixes keep overlapping statistics designs distinct.

MDP main was also rechecked at **5df82f5**; its newer scanner/device-key/offline changes are outside this selected cut-off. Person A's GitHub branch remains at 7abfa9b, so the newer fixed attachment is attributed separately. The final report preserves failures, source-inspection classifications and unexecuted journeys; it does not claim full acceptance. Earlier c83f0b0 reports and working ZIPs below remain historical.

**Latest receipt review:** `PersonA_Submission_572550d.zip` now supplies the missing XML/CSV evidence. All 108 checksum entries verify, the ten Kotlin files and plan are unchanged, and all 73 classified outcomes agree with the independently retained run. Primary evidence is included with a receipt; the account-email-bearing logcat and unreviewed videos/protobuf data are omitted. The plan now specifies all 39 implemented Person B supplementary methods and separately justifies 33 unexecuted case procedures; three original procedures have explicit local Firebase outcomes. **Full business-journey automation/execution is still incomplete.** See `SUBMISSION_STATUS.txt`; packaging and scope documentation do not resolve unavailable app/business-fixture prerequisites.

## Final deadline-day execution: 14 December

The supplied Student account works after removing a failing Espresso keyboard-dismiss helper: 4 live checks passed and 1 scanner-placeholder assertion failed. The scoped own participant query returned zero records. An additional isolated Auth/Firestore/unchanged-functions suite ran 12 new methods: 9 passed and 3 failed. Final Person B totals are **39 methods: 30 passed, 9 failed, 0 skipped**. PB-UAT-C7-01 and PB-UAT-O3-02 passed their local connected-screen procedures; PB-UAT-O3-01 failed the missing yearly count. The other 33 procedures remain unexecuted. Local outcomes do not establish complete launcher/deployed acceptance. See the final package and its submission checklist; older records below are historical.

## Report preparation and final case records: 13 December

Start with the [Person B report contribution and assembly handover](submission-preparation/2026-12-13/README.md). It contains the readable PDF, editable report, all 36 case statuses with partial-evidence/dependency links, all 27 supplementary method outcomes and the combined-report draft. This prepares Person B for group-report assembly using recorded **c83f0b0 / 11 December** evidence. No app tests were rerun and no results were carried forward to a newer build. The current plan/JSON is reconciled; older downloadable ZIPs remain historical.

The 36 complete acceptance journeys remain **Not run**; partial component checks and failed entry prerequisites are reported separately. An agreed snapshot, any required retests, Person A evidence integration and final combined PDF/ZIP assembly remain outstanding.

## Latest partner-package review: 12 December

The received 11-file Person A package exactly matches the ZIP on `Person-a-(sub)` at `7abfa9b`; no duplicate partner files were added. See the [review and merge checklist](reviews/2026-12-12/partner-package-review.md), [hash comparison](reviews/2026-12-12/comparison.json) and [draft message](reviews/2026-12-12/message-to-partner.txt). The review flags a timeout false-pass risk in A3-02, missing referenced latest-main sources/raw evidence, role-fixture confirmation and shared requirement ownership.

**MDP main is now d23571a. Person B's last verified execution remains c83f0b0 below.** No tests were rerun for this duplicate-package review. Agree the assessed version and port/retest affected sources before presenting our older results as evidence for the new main.

## Historical c83f0b0 tests: 11 December

**Start with [latest-main/README.md](latest-main/README.md)** for c83f0b0. This ports Person B to the latest schema/APIs and includes actual student authentication/read-only results: **19 passed / 3 failed local checks; 4 passed / 1 failed live checks; 58 unit passes**. All eight local database/editor methods passed. The student has no participant records, so genuine history/award tests remain unavailable. The scanner still shows Coming soon after successful login.

The older overlay and v2/v3 packages below are historical for 17f35ee/b285e68; do not copy their incompatible sources into the new main checkout. Latest-main contains only compatible Person B sources plus the small test-build patch, updated lecture plan, sanitized evidence and v4 package. No credentials are stored.

## Historical review: 9 December

MDP main and partner Person-A are unchanged. MDP now has an **unmerged attendance-qr prototype** at b285e68. We built/tested it separately: **26 methods, 21 passed / 5 failed**. Its projector controls work, but 15-second slots/previous-slot grace differ from the unchanged 10-second requirements. The normal student/committee attendance routes still show Coming soon.

- [Both-repository review](overlay/docs/qa/repo-review-2026-12-09.md)
- [Candidate execution and raw evidence](overlay/docs/qa/branch-tests/attendance-qr/execution-2026-12-09.md)
- [Candidate-only test instructions](overlay/docs/qa/branch-tests/attendance-qr/README.md)
- [Latest v3 working archive](account-free-sqa-working-package-2026-12-09-v3.zip)

Keep the candidate-only test under docs when using main; main lacks its APIs. Use a separate candidate checkout and preserve that checkout's ZXing dependency. Earlier 8 local integration passes, 58 unit passes and the 43-method results below retain their original dates/scopes and were not rerun on the candidate.

## Start here

- [Current Person B checklist](overlay/docs/qa/local-emulator/what-you-do-next.md)
- [Local test setup and commands](overlay/docs/qa/local-emulator/README.md)
- [Latest manual-run review and corrected results](overlay/docs/qa/local-emulator/manual-run-review-2026-12-07.md)
- [Person B's 36 lecture-format acceptance designs](overlay/docs/qa/person-b-test-plan.md)
- [Combined method-level results](overlay/docs/qa/partner-integration/latest-results-2026-12-07.md)
- [Combined LLM handover](overlay/docs/qa/partner-integration/HANDOVER-2026-12-07.md)
- [Downloadable v2 working package](account-free-sqa-working-package-2026-12-07-v2.zip)

## Verified results and limits

The corrected local setup passed **5 persistence tests and 3 connected-screen tests**, without supplied student/committee accounts. The screen tests use real production validation and Firestore transactions against the disposable local demo database, with no fake save callback. Atif's first database attempt exposed a harness startup race; the correction and original output are preserved.

Earlier, **58 existing MDP unit checks passed**. Separately, the combined 43-method baseline/targeted record has latest outcomes **37 passed, 4 failed, 2 skipped**. These are distinct layers/runs, not a claim that every planned acceptance case passed. The two skipped security methods are blocker markers. Remaining issues include QR placeholders, a one-hour/30-minute reminder mismatch, and a club participant-count definition discrepancy.

Person B's full attendance/offline/points acceptance journeys remain Not run as complete journeys. Local fixture tests do not establish login, deployed permissions, authentic QR/biometrics, sealed offline sync, points awards/reversals or suspicious-record processing. Some services are still missing in this app snapshot.

## Apply to the Android project

1. Use a separate checkout of [eunicetws/Group-K-Scpd-Tracker](https://github.com/eunicetws/Group-K-Scpd-Tracker) at commit `17f35ee6ec92dfde5d072bbf3845fa5acb9f6fd6`, or review compatibility with a later agreed snapshot.
2. Compare/copy `overlay/app/src/androidTest/` into that checkout and `overlay/docs/qa/` into its `docs/qa/`. The Person A source files in this overlay are attributed imports with local harness repairs recorded in the review. ProfileContentTest and the three unit-test sources are existing MDP regression code.
3. **Review/apply the small test-runner change** in [local-runner-build.patch](overlay/docs/qa/local-emulator/local-runner-build.patch). `overlay/app/build.gradle.kts` is a reference for comparison; preserve any unrelated changes in your checkout. This opt-in property selects LocalFirestoreTestRunner for local suites. Normal builds keep AndroidJUnitRunner.
4. Run the supplied scripts from the **MDP checkout**, not this QA-only repository. Start the local Firestore service in one PowerShell terminal, then run the persistence and ConnectedUi groups separately in another. See the linked README.

The v2 runner initialises demo Firebase before providers and does not delete an active FirebaseApp. Use v2/current sources rather than the earlier deletion-based setup. Application Kotlin behaviour and root Firebase configuration are unchanged. Local allow-all rules are test fixture infrastructure and must not be deployed as app security rules.

## Ownership and provenance

- Person B/Atif: attendance/offline/points/exception designs, readiness and new statistics/editor/local integration checks.
- Person A/Sanjivan: imported 46-case plan and original test package; imported/repaired sources remain identifiable by manifests.
- Five shared C12/O1/O2 designs propose Person A ownership, pending joint agreement. There are 87 combined acceptance designs across 39 IDs, not 87 automated passes.
- Original MDP baseline, partner commit, raw outcomes and source hashes are in the evidence files. Historic local absolute paths are reproduction metadata, not paths the partner must create.
- This is a working handover, not final coursework submission. Confirm the official deadline; Atif reports a possible extension to 14 December while the original partner package says 7 December.
