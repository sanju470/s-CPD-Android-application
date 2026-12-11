# What Atif needs to do next

We can continue without supplied accounts for local component/integration testing. That work now includes five real database checks and three real connected-screen checks, all passed, plus 58 existing unit checks passed. No passwords or live cloud access were needed.

Your submitted screen run passed all three checks. The persistence startup crash was a harness race, now corrected and verified with five passes. See [the manual-run review](manual-run-review-2026-12-07.md). Use the current scripts or v2 package.

## Your remaining work

1. **Review the evidence you will explain.** Read [the short local results](results-2026-12-07.md). Be able to explain the fixture (check-in 10:00, checkout 10:25), the real database save/reload and the two rejected inputs. Full acceptance tests and partial local checks must remain distinguishable in your report.
2. **Repeat or demonstrate the local checks.** Follow [README.md](README.md). There is no login step. You can watch the emulator during the connected-UI tests; the scripts capture the outcome. Start the local database if it is not already running, and keep its terminal open until both groups finish.
3. **Share the updated package with your partner.** Combine these Person B results with Person A's evidence and agree the C12/O1/O2 allocation. The previous 43-method record still contains failures/skips; do not convert every designed case to Passed.
4. **Get two concrete MDP answers.** Does club participants mean actual attendees or bookings? Which commit/build includes the finished student QR and committee attendance/session routes? Accounts alone will not fix the missing implementations. If deployed accounts remain unavailable, ask for an agreed seeded local testing setup when those services exist.
5. **Finish the report using honest statuses.** Include executed tests, reproducible failure reports, blocked features and environment limits. Confirm the official deadline/extension before final submission. The documentation and evidence are ready to use; the final coursework PDFs/submission are not produced by this working ZIP.

## Still waiting on implementation or a representative backend

Genuine QR/biometric checks; opening/closing rotating QR sessions; offline sealed attendance and sync deadlines; real point awards/reversals; suspicious attendance review; deployed role restrictions. We should not invent these services just to make acceptance tests green.

Suggested message to MDP (copy/send yourself):

> We have completed local attendance save/reload and connected-screen validation tests without supplied accounts. On 17f35ee the student Check In and committee Attendance routes still show Coming soon. Please identify the build/commit with QR/session/offline/points processing, and confirm whether club statistics participants means bookings or actual attended students. If deployed accounts are unavailable, can we agree on a seeded local emulator setup for the implemented services?


## New QR prototype: 9 December 2026

The existing local database/screen tests remain useful on unchanged main. For the new unmerged QR prototype, [additional account-free checks now exist](../branch-tests/attendance-qr/README.md). The completed run has 21 passes / 5 failures: local QR timing differs from the current 10-second requirement and normal attendance routes remain incomplete. Keep those branch-specific tests separate; read [the repository review](../repo-review-2026-12-09.md) before applying them.
