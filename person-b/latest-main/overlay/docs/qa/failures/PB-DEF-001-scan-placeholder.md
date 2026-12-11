# PB-DEF-001: student Scan QR entry point stops at a placeholder

First recorded: 30 November 2026. Reproduced on the 6 December public snapshot for both student and committee routes. MDP has not confirmed an assessment release candidate.

## Context

- Application commit: `e3e67e76c94188fc6664b941c5f84c66de912119`.
- Device: Medium_Phone_API_37.0 Android emulator, serial emulator-5554.
- Test: `com.example.myapplication.PersonBReadinessTest.scanTab_doesNotStopAtComingSoon` (RDY-PB-01).
- Related user capabilities: S7 check-in and S8 checkout; offline capture S9 also depends on an implemented scanning flow.
- Suggested impact: high for student attendance readiness because scanning cannot be entered from this tab. This is not an assertion about untested backend correctness or all possible separate activity routes.

## Preconditions and scope

MainApp is rendered directly using the instrumented Compose rule. Firebase is signed out locally, and no account, booking or authentic QR is injected. Hosting MainApp directly deliberately bypasses login so the navigation prerequisite can be checked without unavailable test credentials.

This is an entry-point readiness failure, not a completed end-to-end S7/S8 execution. The full acceptance cases remain Not run until their preconditions and flow are available.

## Reproduction

1. Build/install the debug app and Android test APK from this source plus `PersonBReadinessTest.kt`.
2. Run the readiness class on the emulator, or render MainApp in an equivalent instrumented harness.
3. Tap the bottom navigation item with content description Scan QR.
4. Inspect the displayed content.

## Expected and actual

Expected readiness condition: the attendance entry point should proceed beyond a coming-soon placeholder to implemented scanning/session/permission handling. Absence of the placeholder alone would still not prove that QR processing works.

Actual: the UI displays **Scan QR page coming soon**. The test fails because one matching text node exists.

Relevant runner evidence:

```text
test=scanTab_doesNotStopAtComingSoon
java.lang.AssertionError: Failed: assertDoesNotExist.
Reason: Did not expect any node but found '1' node that satisfies:
Text contains 'Scan QR page coming soon'
INSTRUMENTATION_STATUS_CODE: -2
Tests run: 2, Failures: 1
```

Full evidence: [runner transcript](../evidence/readiness-2026-11-30-instrumentation.txt) and [structured summary](../evidence/readiness-2026-11-30.json).

Source corroboration: `ui/mainApp.kt` routes `AppTab.Scan` to `PlaceholderTab("Scan QR")`.

## Suggested next action and retest

Ask MDP which snapshot provides the connected student scanner, or request integration into the agreed assessment build. Keep the readiness assertion in place; do not skip it or change it to expect the placeholder merely to obtain a green suite.

After integration, rerun RDY-PB-01, then execute S7/S8 using authorised accounts, bookings, real QR/session fixtures and biometric verification. Do not mark the business stories passed solely because the placeholder is removed.

This report is prepared locally; it has not been sent to MDP or published as an issue.

## Retest: 6 December 2026

- App commit: `26f2d02c360112acab6b56e99910337faa9b4ca0`.
- App and test APKs built successfully. The first instrumentation launch hit a startup ANR before cases ran; the separate readiness retry completed with three actual outcomes.
- RDY-PB-01, student: **Failed**. Current placeholder text is **Check In Coming soon**.
- RDY-PB-03, committee: **Failed**. Current placeholder text is **Attendance Coming soon**.
- RDY-PB-02, Profile: **Passed**, confirming a connected profile route with a signed-out message, not points award/history correctness.

Evidence: [complete readiness transcript](../evidence/readiness-2026-12-06-instrumentation.txt) and [structured outcomes](../evidence/readiness-2026-12-06.json).

The new MainApp requires an explicit role. Tests now supply STUDENT or COMMITTEE and assert that no coming-soon placeholder is shown, independent of its exact title/capitalisation. The test-host bypass of login remains explicit; no real enrolled account/session was represented.

Source corroboration: `MainApp` sets student scan to `ComingSoon("Check In")` and committee scan to `ComingSoon("Attendance")`. Impact now also covers readiness for committee QR/session and missing-checkout management (C4/C5/C7/C11), without claiming those full cases were executed.

Status: **Open on this snapshot**. Ask MDP for the completed routes or a different assessment source snapshot; do not treat renamed placeholders as a fix.


## Retest: 7 December 2026

App `17f35ee`. Student scan still shows Check In Coming soon. Committee attendance is now inside ApprovedEventPages rather than the global Scan tab; its Attendance footer still shows Attendance Coming soon. Both assertions remain failed. The committee fixture's missing clubId was repaired before the targeted confirmation; that earlier fixture exception is not an application defect. See [latest results](../partner-integration/latest-results-2026-12-07.md) and its linked transcripts. Status: Open on this snapshot.


## Candidate retest: 9 December 2026

Unmerged attendance-qr / b285e68 adds a projector demo but does not replace the normal routes. RDY-PB-01 still fails with Check In Coming soon; RDY-PB-03 still fails with Attendance Coming soon. RDY-PB-02 Profile passes. Status remains Open on the candidate as well as the unchanged main snapshot. [Completed evidence](../branch-tests/attendance-qr/execution-2026-12-09.md).


## Latest-main authenticated retest: 11 December 2026

On c83f0b0, successful student LoginPage/Firebase Auth/createSession is followed by Scan Attendance Coming soon. The authenticated entry assertion fails in LIVE-PB-SCAN-01, alongside the direct-hosted signed-out student and committee Attendance failures. This confirms that the student entry blocker persists with valid login. Profile/server reads passed. [Current runs](../latest-main/execution-2026-12-11.md).
