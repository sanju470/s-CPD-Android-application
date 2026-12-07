# Manual run review and Firebase setup fix — 7 December 2026

## Your submitted outputs

- Persistence: build/install succeeded, but the process aborted with **FirebaseApp was deleted** before any completed test-method outcome. This is an SQA harness startup failure, not five failed attendance cases.
- ConnectedUi: **3 tests passed**, 65.476 seconds. The actual page saved/refreshed a valid checkout and rejected invalid/early checkout inputs.

## Cause and correction

The old BeforeClass deleted the automatically initialised default FirebaseApp and replaced it with demo configuration. Firebase Installations could still be using the old instance in a background task. That produced an intermittent crash even though earlier runs had passed.

The corrected setup uses a separate **LocalFirestoreTestRunner** and test Application to initialise demo Firebase before FirebaseInitProvider runs. It does not delete an active FirebaseApp. The dedicated test Application supplies its own Application context during this early startup phase, so eager Firebase components can register their lifecycle callbacks safely.

The script builds with `-PqaLocalFirestore=true` and invokes that runner. The default build continues to select AndroidJUnitRunner. Local suites still require the explicit runtime flag and assert the demo project plus localhost endpoint. Application Kotlin code and the root Firebase configuration are unchanged; app/build.gradle.kts changes only opt-in instrumentation-runner selection. Test bodies and expected outcomes were not weakened.

An intermediate early-runner attempt failed before methods with an unavailable Application context; its transcript is preserved as local-attendance-Persistence-20261207-160349-instrumentation.txt. That harness attempt is not counted as an attendance case result.

## Verified after the correction

Both groups were executed using the same Windows PowerShell entry commands supplied to Atif, including build, install, instrumentation invocation, outcome checking and port-map cleanup.

| Group | Actual result | Evidence |
|---|---|---|
| Persistence | **5 passed, 0 failed, 0 skipped** | [local-attendance-Persistence-20261207-160623-instrumentation.txt](../evidence/local-attendance-Persistence-20261207-160623-instrumentation.txt) |
| ConnectedUi | **3 passed, 0 failed, 0 skipped** | [local-attendance-ConnectedUi-20261207-160706-instrumentation.txt](../evidence/local-attendance-ConnectedUi-20261207-160706-instrumentation.txt) |

These re-execute the existing eight local checks; they are not eight additional unique tests. Earlier 58 unit passes and the separate 43-method combined record remain historical evidence; they were not rerun for this test-infrastructure change. Missing QR/offline/points services and deployed authorisation limits remain unchanged.

## Repeat

Use the same commands in [README.md](README.md). No manual Firebase deletion, password, new account, app login or data reset is required. The script automatically builds and uses the corrected runner. Keep the database terminal running until both groups finish. Expected final lines are `OK (5 tests)` and `OK (3 tests)`.

Evidence: [user persistence output](../evidence/user-submitted-Persistence-2026-12-07.txt), [user screen output](../evidence/user-submitted-ConnectedUi-2026-12-07.txt), [structured fixed results and source hashes](../evidence/firebase-setup-fix-2026-12-07.json).

Technical references: [Firebase initialisation lifecycle](https://firebase.google.com/docs/reference/android/com/google/firebase/FirebaseApp), [AndroidJUnitRunner.newApplication](https://developer.android.com/reference/androidx/test/runner/AndroidJUnitRunner). The opt-in runner and test Application are local harness code, not an assertion that Firebase itself has been fixed.
