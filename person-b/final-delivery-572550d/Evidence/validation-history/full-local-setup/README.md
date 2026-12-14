# Local harness development history

These are preliminary harness attempts, not the final product defect count. 12:18:02: invalid dummy API key shape prevented Functions calls (Auth itself worked). 12:19:37: focused diagnostic identified SDK key-format rejection. 12:22:15: 8 passed / 4 failed; three actual feature assertions failed and LoginPage hit an Espresso keyboard-dismiss window-focus error. 12:23:29: pre-granting notification permission alone did not repair that helper. The unnecessary Espresso closeSoftKeyboard call was removed, then the entire 12-method suite reran at 12:27:15 with 9 passes / 3 actual feature failures.

Only Evidence/full-local-results.json supplies the additional 12 unique methods in the final summary. These earlier attempts remain transparent history and must not be added to that denominator.
