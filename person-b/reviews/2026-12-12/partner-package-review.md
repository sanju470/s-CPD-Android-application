# Partner package review - 12 December 2026

The received `PersonA_Deliverables` folder is an exact duplicate of the ZIP already uploaded to [Person-a-(sub), commit 7abfa9b](https://github.com/sanju470/s-CPD-Android-application/commit/7abfa9b7ad305839e8161eff823920ffaee461f0). All 11 files match byte for byte, with no missing or extra files. Keep that branch as the source of the package; no duplicate PDFs or Kotlin sources are added here. [Machine-readable comparison](comparison.json).

This is a document/source review, not an independent execution of Person A's tests. Existing Person B evidence remains unchanged. The PDF page numbers below are physical PDF pages; the files themselves remain in the partner's ZIP.

## What the newer package resolves

- All 55 `@Test` methods are now supplied in seven classes, plus one shared helper. The earlier review's missing-source concern is resolved for the supplied RC suite.
- The revised 22-page test plan includes explicit Test data fields. The contributor is identified as Sanjivan. Keep planned steps/expected results separate from execution observations, linked by case ID and run ID when merging the lecture-format record.
- The nine-page report distinguishes its chosen baseline results from supplementary latest-main results and distinguishes raw failures from cases reclassified as blocked. Preserve those distinctions.

The 55 source methods comprise AccessControl 8, Authentication 8, Booking 10, DeviceSecurity 2, EventDiscovery 6, EventLifecycle 18 and Reminder 3. Method count does not establish 55 complete acceptance journeys: component fixtures and assumption-based markers have narrower scopes.

## Changes needed before the combined submission

### 1. Require callback completion in the login helper

In `UAT_Source/PersonAUatTestHelpers.kt`, `awaitResult` defaults to `(false, "timed out")` and ignores the Boolean returned by `latch.await`. `PersonAAccessControlUatTest.uat_A3_02_studentAccount_cannotObtainCommitteeRole` only asserts `success == false`. A timeout can therefore produce a false pass for A3-02.

Require the latch to complete before returning, for example with `check(latch.await(timeoutSeconds, TimeUnit.SECONDS)) { "Authentication callback timed out" }`. The negative test should also require the expected authorization refusal, rather than accepting any failed login. C9-02 already checks the refusal message, so the timeout does not silently pass that method. Apply the helper correction to both the RC and latest-main copies, then rerun the affected role tests with role-verified fixtures. Do not rewrite historical raw results as though the correction existed then.

This review leaves the partner's sources untouched and does not add a second competing copy of their suite.

### 2. Supply the referenced source and execution evidence

`UAT_Source/README.md` describes `rc-86bae68/` and `latest-d23571a/`, but the delivered directory is flat and contains neither directory. Its Kotlin imports include the old `ui.events` and `ui.clubs.Club` locations. The reported latest-main port is not included; do not copy this flat suite into d23571a and claim compatibility.

The README/report also refer to a PowerShell runner, Compose BOM init script, raw XML/CSV/HTML results, screenshots and recordings under `qa/person-a/`. None is in this ZIP or the current tracked Person A tree. Request the actual ported suite, runner/init script and referenced evidence. The code screenshots appended to the report support source inspection; they do not replace execution evidence.

Keep separate evidence indexes for each run. The official-baseline result table currently uses evidence IDs whose index points mainly to the supplementary latest-main run. In particular, latest role-test failures cannot substantiate the earlier baseline passes. Add concrete actual observations where the report currently says only that the expected result was met.

### 3. Confirm the fixture roles before alleging privilege escalation

The report describes the supplied account obtaining a committee session on latest main. An account supplied for student testing is not proof of student-only membership. MDP must confirm a student-only account and a committee account, including the expected role assignments. Treat C9-02/A3-02 as blocked by the ambiguous fixture until that is resolved; do not claim a confirmed authorization defect from this package alone.

Do not put account passwords or session identifiers into the public repository or screenshots.

### 4. Align the assessed version and preserve run boundaries

| Work | Snapshot | Evidence status |
| --- | --- | --- |
| Person A selected baseline | 86bae68 | Partner reports 37 passed / 11 failed / 7 blocked; not independently rerun here |
| Person A supplementary run | d23571a | Partner reports raw 35 passed / 13 failed / 7 blocked, classified 35 / 11 / 9; port/raw evidence missing from this package |
| Person B last verified run, 11 December | c83f0b0 | 19 passed / 3 failed local instrumentation; 4 passed / 1 failed live checks; 58 unit passes, kept as distinct layers |
| MDP main reviewed on 12 December | d23571a | New club/package/backend changes reviewed statically; no fresh Person B execution in this review |

MDP main moved from c83f0b0 to [d23571a](https://github.com/eunicetws/Group-K-Scpd-Tracker/commit/d23571a34c6b178cf59f5a147f92c688d7707fb5). Among other changes, club models/statistics and the committee statistics screen moved packages, and membership/session-related code changed. Person B's c83 overlay needs a compatibility review/port and a new run before it can be labelled d23571a evidence.

There is still no recorded MDP confirmation of an official release candidate in our handover. Label 86bae68 as the chosen coursework baseline unless that confirmation arrives. For the planned 13 December merge, agree one assessed snapshot, or explicitly present separate version/run tables. Do not sum component, unit and live checks into one acceptance pass rate or carry results forward across versions.

### 5. Reconcile shared requirement ownership

The revised plan calls C12 and O1-O3 unallocated. O3 is already in Person B's scope. Five proposed C12/O1/O2 designs are in [the shared coverage register](../../latest-main/overlay/docs/qa/partner-integration/shared-coverage-gaps.md). Agree an owner and include those designs, or justify their exclusion; do not leave them silently uncovered or duplicate O3 ownership.

## Publication and verification

- Compared every received file against the ZIP at the exact partner commit using SHA-256.
- Inspected both PDFs through extracted text and rendered pages; neither PDF was edited.
- Inspected source annotations, callback logic, imports and the tracked branch inventory.
- Updated only this review, its comparison record, a draft partner message, the Person B entry-point README and publication manifest.
- No new app tests, production operations or account logins were performed for this duplicate-package review. Prior failures and blocked journeys remain open; no results have been upgraded.
