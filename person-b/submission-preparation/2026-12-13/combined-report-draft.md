# Combined SQA report - assembly draft

Prepared 13 December 2026. Coordinating contributor: Atif / Person B. This is the integration draft for the final group report, not a submission-ready document. It contains no invented Person A outcomes or group-wide pass rate.

## 1. Group and assessment metadata

Contributors: Atif (Person B), Sanjivan (Person A). Insert the confirmed SQA and MDP group IDs when supplied. Record the exact assessed application commit, requirements revision, device/API and each execution date. No official release-candidate confirmation is inferred from a branch name or a partner's chosen baseline.

**Snapshot decision pending:** Person B's verified run is c83f0b0. The 12 December review identifies Person A baseline/supplementary runs on other versions. If the team chooses one newer assessed build, both suites need compatible source and recorded execution on that build. If separate historical builds are retained, label them explicitly and explain the limitation rather than presenting a single-build acceptance conclusion.

## 2. Scope and method

Person A owns access/login, discovery, booking, event management and the related restrictions/reminders. Person B owns attendance/QR, offline sync, points/reversals, attendance exceptions and O3 statistics. Person A leads the shared test-plan assembly; Person B leads this report assembly. C12/O1/O2 have five existing proposed Person A designs awaiting inclusion/justified exclusion; O3 is not unallocated.

Use the approved user stories as the oracle. Compose component tests, local manager integration, live authentication/reads and existing MDP unit tests must retain their stated scope. Direct API calls, fake callbacks, empty reads and assumption-based skip markers do not establish complete UI acceptance journeys.

## 3. Person B execution and findings - prepared

Use [the editable Person B report](person-b-report.md) as the full text for this contribution. It contains environment/scope, counts, 36 case-level records, 27 supplementary methods, two entry failure reports, one candidate metric discrepancy and evidence hashes. Its [PDF](output/pdf/PersonB_Final_Report_Contribution.pdf) is suitable for partner review and assembly; avoid pasting screenshots of its text into the combined report.

Recorded build c83f0b0, runtime date 11 December:

| Layer | Passed | Failed | Not run | Interpretation |
| --- | --- | --- | --- | --- |
| Person B complete planned journeys | 0 | 0 | 36 | No complete case attempt is evidenced; prerequisites and partial coverage are separately recorded |
| Person B local supplementary methods | 14 | 3 | 0 | Component/readiness/isolated database/editor checks |
| Existing MDP profile methods | 5 | 0 | 0 | MDP component regressions |
| Person B live student methods | 4 | 1 | 0 | Actual UI authentication, own server reads and scanner entry |
| Existing MDP unit regression | 58 | 0 | 0 | Supplementary; excluded from UAT coverage |

No whole-journey pass rate is calculable from this record. The two student scanner failures corroborate one entry issue; do not count them as two independent defects. Committee entry is a direct-hosted container failure, not a deployed authorization result. The club metric remains a question pending definition agreement.

## 4. Person A execution and findings - evidence integration pending

Insert Person A's case-level outcomes only with the matching app/test commit, actual execution date, runner/setup, raw results and finding references. The 11-file received package was reviewed as an exact match of the ZIP at partner commit 7abfa9b on 12 December; it is not necessary to duplicate that ZIP into Person B's folder.

The existing [package review](../../reviews/2026-12-12/partner-package-review.md) records unresolved items. In particular, obtain the referenced latest-main source/runner/init script and raw evidence; fix the ignored callback timeout so A3-02 cannot falsely pass; confirm a genuine student-only fixture before interpreting committee access as a security defect; and use a separate evidence index for each build/run. Later work from Person A may resolve these items, but this preparation has not rechecked that branch or independently executed the suite.

Do not insert a placeholder zero result for Person A. Do not combine a reported result with verified results without a clear provenance label. Historical reports remain unchanged, including the record of any suspect test oracle/harness and any required retest.

## 5. Group result reconciliation - finish after integration

For every designed acceptance case, retain: requirement, owner, case ID, exact build, automated method(s), actual result, status, evidence, defect/dependency and retest. Check for duplicate IDs, duplicate ownership and cases missing an actual result. Count the final accepted records programmatically by build/layer/run. Compare the total to the combined plan; do not add superseded plan revisions or sum several executions of the same test as unique coverage.

Keep acceptance results separate from supplementary component/manager/read checks and MDP regressions. Explain untested requirements and justified exclusions. Report uncertainty honestly; app failure is a valid QA finding and does not require the SQA team to implement the missing feature.

## 6. Provisional quality conclusion

The currently verified Person B evidence supports selected UI rendering, login/read and local persistence behaviours. It does not establish complete attendance, sealed offline-sync, points/reversal or anomaly-processing acceptance. Student and committee attendance entries showed placeholders on the recorded snapshot; participant terminology also needs clarification. This conclusion applies to c83f0b0 only. A group-wide conclusion remains pending Person A integration and the assessment-snapshot decision.

## 7. Assembly and submission checks

- Resolve the assessed version and any required retests.
- Integrate Person A's actual results/findings and account for all current user stories, including C12/O1/O2 and Person B's O3.
- Merge the report text into one editable document, remove integration instructions and pending sections once resolved, and generate the final report PDF.
- Generate the combined test-plan PDF from the lecture-format designs. Review both PDFs page by page for readable tables, correct IDs/counts and working evidence references.
- Include source-only Kotlin UI tests with the required helpers and concise reproducible setup; do not include credentials, local account input, APKs, caches or a claim that unit tests fulfil UAT.
- Put the two PDFs and source in one `COMP3033-Assignment2-SQAGroup<N>-MDPGroup<M>.zip` using confirmed IDs. Verify ZIP contents and Moodle's actual deadline/time; one member uploads for the group.

These checks are preparation guidance. The supplied coursework brief, rather than this draft, defines the required deliverables.
