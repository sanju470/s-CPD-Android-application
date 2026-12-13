# Received Person A evidence - 13 December run

Source: PersonA_Submission_572550d.zip received 14 December 2026. All 108 supplied checksum entries verified; all ten Kotlin files and the plan are identical to those already merged. This folder adds the previously missing primary evidence without duplicating the source suite.

The nine XML files and four CSV/summary files are copied byte-for-byte. receipt.json records each original archive path/hash and the export decisions. XML and classified CSV have the same 73 class/method keys. All classified outcomes agree with the independent 14 December rerun.

The representations are deliberately kept distinct: XML contains 48 passing testcases and 25 failure elements. Those 25 comprise seven assertion failures, nine prerequisite assumptions and nine missing-feature assumptions. The partner tool's results.csv reports 48/16/9 after its interpretation of assumptions; results_classified.csv additionally reclassifies three unsuccessful supplied-account checks as blocked, yielding 48 passed / 13 failed / 12 blocked. Nine classified failures are source-inspection missing-feature markers, not executed UI failures. The 14 December rerun's Android status codes are 48 passed / 4 failed / 21 skipped because no credentials were passed to the three Person A login/role methods. Do not merge the runs or call every XML failure an independent application defect.

One supplied login logcat exposes the account email. It is omitted, along with unreviewed videos, protobuf/device data and unnecessary runner scripts. These omissions do not change the imported primary XML/CSV results. The original ZIP remains with the user, identified by its recorded SHA-256. The supplied password was not found by the known-value text scan.
