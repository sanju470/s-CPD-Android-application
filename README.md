# s-CPD SQA – Person A (COMP3033 CW2)
App under test: s-CPD by MDP Group K, commit 86bae68 (7 Dec 2026).
Person A scope: S1–S6, S13, X1, C1–C3, C8–C10, A1, A3 – 55 UAT cases.
Result: 55 tests executed: 37 passed, 11 failed, 7 blocked (run 2026-12-10_2002, re-verified 2026-12-11_1307). Defects DEF-01 to DEF-05.
## Layout
- submission/ – Person A deliverables: test plan PDF, test case report PDF, Kotlin Compose UI tests (source only)
- archive/ – superseded 7 Dec material, not for submission
## Run the tests
Copy submission/app/src/androidTest/... into the MDP project, start an emulator, then run
gradlew connectedDebugAndroidTest. Live login tests need test-account instrumentation args at run time; no credentials are stored in this repo.
