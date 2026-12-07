# Account-free attendance persistence testing

These tests run the app's existing ParticipationManager against a disposable **local Firestore emulator**, project `demo-sqa-local`. No MDP student/committee login or Firebase CLI login is needed. The normal app login is not bypassed in application code; a separate instrumented test invokes the real manager.

The opt-in `LocalFirestoreTestRunner` initialises demo Firebase before FirebaseInitProvider runs, disables collection/persistent disk cache and connects only to `127.0.0.1:8085` through `adb reverse`. It never deletes/recreates an active FirebaseApp. This avoids a startup race with Firebase Installations found in Atif's first manual persistence run. This configuration ends with that process. Run each local class in its own instrumentation invocation, separate from other suites. The script builds with `-PqaLocalFirestore=true` to register this runner and passes `-e qaLocalFirestore true` to enable the local checks. Generic builds retain AndroidJUnitRunner; local checks without the explicit runtime flag skip.

Local rules deliberately permit test fixture reads/writes. They are **not deployed security rules** and do not prove role permissions. The root Firebase configuration and application Kotlin code are unchanged; app/build.gradle.kts now has an opt-in test-runner selection. Never deploy this local rules file.

## Repeat the tests on Windows

Requires Android Studio/SDK, its configured Android emulator, Node/npm and Java 21 or newer (the installed Android Studio JBR is used). The first start downloads the pinned Firebase CLI and emulator binary.

From the MDP checkout, in one PowerShell terminal:

```powershell
.\docs\qa\local-emulator\start-local-firestore.ps1
```

Wait for **All emulators ready**. Start `Medium_Phone_API_37.0` in Android Studio Device Manager. In a second terminal:

```powershell
.\docs\qa\local-emulator\run-local-attendance-tests.ps1
.\docs\qa\local-emulator\run-local-attendance-tests.ps1 -Suite ConnectedUi
```

Use `-Device emulator-5556` if your emulator has another ID. Each invocation builds/installs the APKs, runs its five persistence or three connected-UI checks, saves a dated runner transcript and removes its ADB port mapping. Read the runner outcomes; ADB's exit code alone does not prove tests passed. An interrupted cold-start launch should be retained separately and retried; do not count it as a business-case result. Stop the Firestore terminal with Ctrl+C after testing. Local data is disposable; each test also deletes only its own generated rows.

## What this adds

Five persistence checks cover existing-booking updates, new attendance rows, clearing checkout, repeated edits/reload and event-scoped attended counts. Three connected-UI checks exercise EventPeoplePageFirebase with actual validation and transactions: save/reload a valid checkout; reject invalid text; reject checkout before check-in. No onSave callback is faked in these three checks. These provide partial C7/C6 evidence. Read `test-plan.md` and the dated results alongside the existing full acceptance plan.

This does not implement the missing QR, biometric, offline sealed-record sync, points award/reversal or suspicious-record services. Simulating an award response would not test those missing services. Authentication, deployed server authorisation and the full C7 journey from a logged-in committee account still need their own evidence. Existing rule/unit tests and controlled UI checks remain useful separate layers.

Official reference: [Connect an Android app to the Firestore emulator](https://firebase.google.com/docs/emulator-suite/connect_firestore). Demo projects have no live Firebase resources.
