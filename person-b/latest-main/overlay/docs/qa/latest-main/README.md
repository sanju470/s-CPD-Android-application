# Person B on latest MDP main — 11 December 2026

**Use this overlay for MDP commit `c83f0b05083daff85028fdef72b7d8e391bea9aa`.** It ports Person B's tests to the latest main requested by Atif. This is an assessment snapshot, not a confirmed release candidate. Older 17f35ee and unmerged b285e68 results remain historical and must not be transferred to this build.

## Completed runs

| Layer | Passed | Failed | Skipped |
|---|---:|---:|---:|
| Local/component instrumentation (22 methods) | 19 | 3 | 0 |
| Live student/read-only instrumentation (5 methods) | 4 | 1 | 0 |
| Existing MDP unit regression (58 methods) | 58 | 0 | 0 |

The local run includes 5 existing MDP ProfileContentTest methods. All 8 local persistence/connected-editor checks passed after migration. The live account successfully logged in, obtained a server session, read its profile, displayed stored points/event totals and read its own participant records. The server query returned **0 participant records**, so there is no completed attendance fixture for genuine history/award tests. Empty query readability is not an attendance-history acceptance pass.

The four failed methods concern the student scanner placeholder (signed out and signed in), committee Attendance placeholder, and the existing club participant-count interpretation discrepancy. The latter remains a candidate observation pending MDP's definition of participants. Do not skip these assertions to obtain green results.

## What changed

- ParticipationManager is still the object name, but its package moved to events (file ParticipantsManager.kt). Its reader/count APIs are now coroutines.
- The collection is now **participants**, replacing participations in these test fixtures and queries.
- SignUps replaces EventPerson; Participants replaces Participation; course replaces school in statistics input.
- Committee event UI moved under ui.events.club; readiness uses ApprovedEventFooter and editor tests use ParticipantsPage/EventPeoplePageFirebase.
- Tests retain their original business expectations. No production Kotlin was edited.
- app/build.gradle.kts adds the optional local runner selection and restores the missing instrumented-test Compose BOM. Without the BOM, clean test builds failed resolving ui-test-junit4 with no version. [Review/apply the test-only patch](test-build.patch); preserve unrelated project changes.

## Apply and run

Use a fresh/separate MDP checkout pinned to the commit above. Copy this overlay's app/src/androidTest files and docs/qa into it, then apply/review the build patch. Do not mix old Person A or Person B source files from the 17f35ee overlay into this checkout: the APIs differ. Current MDP unit/profile test sources are already in that checkout and remain MDP-authored.

Start Medium_Phone_API_37.0 in Android Studio. For local tests, start the disposable Firestore service in one PowerShell window:

```powershell
powershell.exe -NoProfile -ExecutionPolicy Bypass -File ".\docs\qa\local-emulator\start-local-firestore.ps1"
```

Wait for All emulators ready. In another PowerShell window at the MDP checkout:

```powershell
powershell.exe -NoProfile -ExecutionPolicy Bypass -File ".\docs\qa\latest-main\run-person-b-latest.ps1" -Suite Local
```

For actual student login/read-only tests, the Firestore emulator is not used:

```powershell
powershell.exe -NoProfile -ExecutionPolicy Bypass -File ".\docs\qa\latest-main\run-person-b-latest.ps1" -Suite StudentReadOnly
```

Enter the approved account privately when prompted; the password input is masked. The runner transfers it to an app-private temporary file instead of command arguments, redacts email/password from saved output, requests revocation of its current auth session, signs out locally and removes private input. The exact live test run used the same script with private stdin input and the already-built/installed normal-runner APK after fixing runner transport compatibility; no credentials are in the repository. The optional stdin mode reads input before child processes can consume it. SkipBuildAndInstall is for an already matching installed runner, and registration/project checks remain active.

Local mode uses demo-sqa-local, localhost:8085 and the dedicated early-init runner; writes go only to the disposable local DB. Live mode guards the supplied Firebase project and normal runner, performs login/session calls and server reads, and never invokes booking, event, attendance or points writes. Device notification work is cancelled/permission revoked for the test run to avoid scheduled test notifications. Authentication session changes are expected side effects of login. No camera, biometric, offline-sync or ledger outcome is claimed.

The scripts save UTF-8 transcripts and non-secret environment metadata under docs/qa/evidence. They preserve failed requirement assertions. A normal build/ADB exit code is not a business pass. Stop the local Firestore service with Ctrl+C after local testing.

## Evidence and next work

- [Complete current execution report](execution-2026-12-11.md)
- [Five supplementary live test designs](live-test-cases.md)
- [Structured runs/source hashes](../evidence/latest-main-2026-12-11.json)
- [Current 36-case acceptance plan](../person-b-test-plan.md)

Committee access, a second student, seeded genuine attendance/ledger data and approved shared-backend write/reset procedures are still missing. Student and committee attendance routes remain unfinished on this code. Full QR/biometric/offline/points journeys remain incomplete. Ask MDP for the completed implementation/fixtures and confirm the final assessment snapshot before combining final coursework reports.
