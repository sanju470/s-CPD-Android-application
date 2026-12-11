# Person A plan/report review — 11 December 2026

Reviewed Sanjivan's current remote branch `Person-a-(sub)` at `fbaf875f42a76b33c257f757003c52c0445fa34f`: submission/TestPlan_PersonA.pdf (10 pages) and submission/TestCaseReport_PersonA.pdf (15 pages). Both were extracted and visually inspected, including all-page contact sheets and full-size sample case tables. No partner PDFs or remote branches were edited.

## Overall finding

The reports distinguish controlled UI tests, live authentication, local logic and unimplemented/blocked features. They explicitly say bookings/events were not persisted in shared Firestore and that passing UI cases do not prove backend security. The layout is readable in the inspected pages and the document separates defects from blocked resources. The main corrections below concern reproducibility, the exact lecture fields and version/status wording.

The partner **reports** 55 cases with 37 passed, 11 failed and 7 blocked. That is not independently verified here: the referenced 55-test sources, runner and raw evidence are absent from the checked Git branch. The report splits the 11 failures into 3 executed functional failures and 8 absent-feature/code checks; keep that distinction visible in any group totals.

## Fix before combining on 13 December

### 1. Publish the actual latest source and raw evidence

The branch's tracked submission folder currently contains only the two PDFs. Its README says submission/app/src/androidTest contains source, but that directory is not in the tracked tree. The PDFs refer to qa/person-a/run-persona.ps1, results.csv, summary.txt, seven JUnit XML/HTML reports, an execution record, defect reports and re-verification notes; these are also absent from this branch.

The ZIP under archive/2026-12-07-rev1 is the original **29-method** suite (seven test classes plus helper), not the claimed 55-method suite. It cannot reproduce the new report. Upload the actual current Kotlin files, runner, official-run evidence and re-verification evidence to clearly labelled current paths, then update README/PDF links to those paths. Preserve attribution and exclude credentials. This is a packaging/reproducibility gap, not an assertion that the partner's runs did not happen.

### 2. Restore an explicit Test data field

The lecture's seven case fields are ID, Description, Pre-conditions, Procedure, Test data, Expected result and Actual result (Lecture 05, printed slide 38 / PDF page 41).

The plan tables currently use ID, Description, Pre-conditions, Test steps, Expected result and Level. The case report's seven columns use ID, scenario, preconditions, steps, expected, actual and status/evidence. **Test data is not an explicit field in either.** Status/evidence and test level are useful additional information, but do not replace Test data.

Add concrete non-secret inputs and fixtures: account alias/role, event ID/status, capacity/booked count, date/time boundaries, EPF fixture and seeded record state. Values already embedded in descriptions/preconditions can be moved into the field. Keep passwords out. For the plan's Actual result field, use Not run at design time or a clear reference to the corresponding execution report rather than a prediction presented as an observation.

### 3. Confirm the assessment snapshot before retesting or merging results

The PDFs test commit **86bae68** (7 December). They acknowledge MDP confirmation is pending, so call this an **assessment snapshot / proposed release candidate**, not a confirmed release candidate. Atif confirms no version has yet been agreed.

MDP main is now **c83f0b05083daff85028fdef72b7d8e391bea9aa**, fetched 11 December: 26 commits and 77 changed files since our main-based 17f35ee snapshot. Changes include event UI package moves, ParticipationManager moved to the events package (file ParticipantsManager.kt), participant models and coroutine APIs, forms, discovery, login and profile code. This is wider than the later admin/course/calendar-only change described in the old report.

Choose the supplied ZIP or an exact Git commit with MDP, record a ZIP hash if applicable, and keep that baseline consistent across A and B. Do not silently transfer old passes/failures to current main. If the agreed build changes, first adapt imports/fixtures to its APIs and rerun affected cases. Our own older Person B tests also need compatibility work before they can target this new main.

### 4. Make the headline counts describe their actual scope

Recommended summary: **55 cases assessed: 37 passed, 3 executed functional failures, 8 not implemented/code checks, 7 blocked.** If 55 JUnit methods were invoked, state that separately and retain their raw runner status/reason. A skipped/assumption-based marker is not an executed device-enrolment or security workflow.

Use the same definitions and levels throughout: the case report's first page calls every test a Compose UI test, while page 3 correctly explains that reminder/device-security classes do not all use ComposeTestRule. Keep component, live-auth, code-inspection and blocked results distinguishable when combining with Person B's local database tests. The report's 77% figure must retain its denominator and limits; it is not a system-wide end-to-end pass rate.

### 5. Close joint coverage and document metadata

The current Person A scope does not include C12 or O1/O2. Five existing designs already cover those gaps in [shared-coverage-gaps.md](partner-integration/shared-coverage-gaps.md); agree ownership and include or explicitly justify exclusions in the group submission. Do not add the old 46-case Person A revision to the new 55-case plan as though they were different suites. Maintain an ID crosswalk for changed/new IDs and a clear requirement-to-case mapping.

Check author/group details before merging: the plan cover currently names Kabilan; confirm the intended Person A author name. Make the tested date, planned date, status definitions and canonical plan/report filenames consistent. In the plan, headings still describe S1-01 as blocked without an account, while the summary reports a later live pass; label those headings as historical baseline expectations or update them to the final run.

## Useful secondary improvements

- Review S6-02's dependency: a back-to-back booking boundary can potentially be tested independently of the overlapping-booking failure, given suitable fixtures. Do not mark it Blocked solely because S6-01 failed without explaining why the boundary scenario itself cannot execute.
- C8-02 and A3-01 are similar approval-escalation scenarios. They can trace to both requirements, but make shared coverage explicit rather than implying two independent security mechanisms were tested.
- Say no committee test account has been supplied, rather than no committee account exists. Missing local firestore.rules also does not establish whether deployed rules exist; it means their source/configuration has not been provided for this assessment.

## What the newly supplied setup enables

The supplied Firebase project ID matches the existing local configuration: group-k-scpd-tracker-7a60f. No second Android Studio installation or replacement Firebase project is needed merely because setup instructions were forwarded. A supplied project ZIP was not found among the matching files checked in Downloads; its contents/version have not been verified.

A student account can support approved student-login and read-only student/profile/discovery checks, plus the negative attempt to obtain a committee role. It does not replace a positive committee account, a second distinct student for the one-seat race, seeded attended records or an agreed environment/write/reset policy. The provided instructions do not identify a tested commit or authorise arbitrary shared-backend writes.

Current main still routes student attendance to ComingSoon("Scan Attendance") and committee event attendance to ComingSoon("Attendance"). ReminderRules remains 30 minutes. These are source observations on c83f0b0, not fresh runtime results. The unmerged QR prototype review from 9 December remains a separate branch-specific result.

No credentials were copied into this review, source files or Git commits. No live login, shared-backend write or independent rerun of the partner's claimed 55 tests was performed as part of this document review. Ask for the missing current sources/evidence and agreed snapshot first.

## Suggested reply to Sanjivan

Bro, I checked the latest PDFs. Before we combine on the 13th, can you push the actual 55-test Kotlin files, run script and raw results/XML evidence? The current submission folder only has the PDFs, and the archived ZIP is the older 29-test version. Also add an explicit Test data field to match the lecture template, and keep the executed failures, missing features and blocked cases separate in the totals. Your results are for 86bae68; MDP main has now changed significantly, so we should confirm one assessment build with them and keep both our results tied to it. Let's also settle C12/O1/O2 coverage and check the cover names. The student account helps, but we still need committee access and approved fixtures for the remaining integration cases.
