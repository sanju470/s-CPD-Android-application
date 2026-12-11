# Repository update review — 9 December 2026

## MDP repository

[eunicetws/Group-K-Scpd-Tracker](https://github.com/eunicetws/Group-K-Scpd-Tracker): main is unchanged at `17f35ee6ec92dfde5d072bbf3845fa5acb9f6fd6` since the 7 December review. Fetch discovered an unmerged **attendance-qr** branch, commit `b285e6819cd53a91f35850de7370d4e584985624` (8 December 2026, 04:33 UTC+8), one additional commit touching eight files (+539 lines). User Stories are unchanged, including C4's 10-second rotation and X2's 10-second validity/recheck rule.

The branch adds HMAC-based local tokens, payload parsing, ZXing QR rendering, a real stateful projector screen, a temporary demo activity and 18 developer checks. The new APIs are referenced by that demo/projector code, not wired into MainApp/ApprovedEventPages. The demo uses a synthetic event/secret; per-event backend provisioning and the server verifier are not added in this diff. Student and committee attendance routes remain placeholders.

We tested this candidate in a separate checkout rather than silently replacing the main-based assessment snapshot. App/test builds succeeded and **26 method checks completed: 21 passed, 5 failed**. See [the complete execution record](branch-tests/attendance-qr/execution-2026-12-09.md).

Two actual projector-control checks and all 18 developer helper checks passed. Three independent requirement assertions fail: QR unchanged at the 10-second boundary; token still valid after 10.001 seconds; previous-slot grace accepts it at 29.999 seconds. The two real attendance-entry placeholders also fail readiness. These are actual local helper/UI observations, not proof that a deployed backend accepts expired records.

## Partner repository

[sanju470/s-CPD-Android-application](https://github.com/sanju470/s-CPD-Android-application): fetched main remains `0a532a4`; Person-A remains `4c2cdef`. No partner-authored source/package changes were found. The prepared local person-b branch starts from Person-A and contains the existing Person B handover commit `21c8726`. The Git push preflight now succeeds with the computer's Git credentials, so the reviewed update can be published to person-b.

Person A's original files are preserved. Updated Person B materials remain under person-b in that repository, with source attribution and raw evidence. The partner repository is a QA handover repository, not a standalone Android checkout.

## Changes made to QA work

- Added five candidate-only checks and seven-field designs. The source is stored under docs/qa/branch-tests/attendance-qr so main builds do not try to compile APIs they do not contain.
- Added a repeat script targeting a separate QR checkout, 26-method outcomes, independent HMAC vectors and SHA-256 evidence.
- Added branch-specific rotation/validity failure reports and retested the existing entry-point blocker on the candidate.
- Linked this partial evidence in the current 36-case plan/JSON without inventing complete UAT passes or changing acceptance expectations.
- Updated the partner-facing handover and v3 working package. Preserve the candidate's ZXing dependency; the main-based overlay build file is a reference, not a file to blindly overwrite the candidate with.

## What can proceed and what still needs MDP

Projector controls, deterministic token rules and payload behaviour now have additional account-free evidence. Keep the existing local attendance persistence/UI setup for main-based C7/C6 checks. Neither a QR demo nor a supplied account completes the missing scanner, biometric validation, session opening/closing, online Prepare event, sealed offline records, sync deadlines, awards/reversals or suspicious-record processing.

Ask MDP to confirm whether the unchanged **10-second** requirement still applies; if so, the 15-second slot/grace implementation needs adjustment. We retained the 10-second acceptance oracle. Agree a finished/merged assessment snapshot before full attendance UAT. The optional club participant metric and reported deadline extension remain pending their earlier confirmations; no new agreement is inferred from this feature branch.
