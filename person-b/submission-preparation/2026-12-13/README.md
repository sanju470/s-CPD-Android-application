# Person B report and final case records - 13 December 2026

**Superseded for delivery:** use the [combined 14 December package](../../final-delivery-572550d/README.md), which aligns both contributions to 572550d and includes fresh execution records. This dated contribution is preserved as historical evidence.

Prepared from the recorded 11 December runs on **c83f0b05083daff85028fdef72b7d8e391bea9aa**. This is Person B's contribution for group-report assembly, not a new test run or the final combined coursework ZIP.

- [Readable report PDF](output/pdf/PersonB_Final_Report_Contribution.pdf)
- [Editable report Markdown](person-b-report.md)
- [All 36 acceptance-case records](acceptance-results.md), with [CSV](acceptance-results.csv) and [JSON](acceptance-results.json)
- [27 method-level outcomes](method-results.csv), including five existing MDP profile checks
- [Evidence index with SHA-256 values](evidence-index.csv)
- [Combined-report assembly draft](combined-report-draft.md)
- [Current lecture-format designs](../../latest-main/overlay/docs/qa/person-b-test-plan.md)
- [Source/build and run instructions](../../latest-main/README.md)

## What is finished

Every planned Person B case has a reconciled full-journey status, actual observation, partial-method links, dependency references and retest note. The report includes the two distinct entry failures, the candidate club-metric discrepancy, all 27 supplementary method outcomes, the 58 separate MDP unit passes, evidence provenance and an appropriately limited quality conclusion. No new app execution occurred during preparation.

**Complete-journey status: 0 Passed / 0 Failed / 0 Blocked / 36 Not run.** This is intentionally conservative. There is no recorded complete attempt of those designs, so failed entry prerequisites and unavailable fixtures are not retrospectively counted as 36 attempted Blocked cases. Their limitations are explicit. The source plan/JSON now points to the result register and preserves the previous versions in its archive.

Supplementary outcomes remain **19 passed / 3 failed local instrumentation** (14/3 Person B plus 5/0 MDP profile), **4/1 live student**, and **58/0 existing MDP unit regression**. These layers do not become a full-UAT pass total.

## What still prevents a final combined submission

1. An agreed assessed snapshot. This evidence is c83f0b0; the last reviewed newer main was d23571a on 12 December. No newer-build execution is claimed.
2. Person A's matching source/runner/raw evidence, corrected timeout-sensitive role test, and role-verified fixtures or an explicit limitation. The earlier review records exactly what was missing; this preparation did not recheck or change Person A's branch.
3. C12/O1/O2 coverage reconciliation with Person A. O3 stays with Person B under the original split.
4. Merge the partners' records, reconcile counts by build/layer/run, render the combined report and test-plan PDFs, then package the Kotlin UI source and both PDFs using confirmed group IDs. Check the actual Moodle deadline/time.

App defects do not have to be fixed to report them. A newer assessed build requires compatibility review and fresh execution, not a change of labels on old results.

## Rebuilding this contribution

Run `python build_report.py` from an environment with ReportLab. The script reads the fixed evidence JSON, verifies recorded input hashes and generates the registers, editable report and PDF. It also adds structured results to the c83f0b0 plan/JSON while preserving the 11 December versions. It does not access Firebase, launch an emulator, log in, alter production Kotlin or execute app tests. The original plan's API and date metadata are retained as historical context.

Older downloadable ZIPs and their manifests remain historical, unchanged packages; use this folder and the current tracked plan for the 13 December report preparation.
