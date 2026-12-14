# Repeat the pinned test run

Use a separate checkout of `eunicetws/Group-K-Scpd-Tracker` at **572550dfd3485a7ab6e6a6a7b6dbc0ad3595112b**. These sources intentionally match that snapshot, not later main. Android Studio/JBR, Android SDK API 37 and the supplied Gradle wrapper are required. Keep the original MDP Firebase configuration for explicitly authorised live checks; it is not part of this source-only delivery.

1. Copy `Source/app/src/debug/AndroidManifest.xml` into the matching debug path and the contents of `Source/app/src/androidTest/` into the matching path in the checkout. Preserve existing MDP tests; the supplied source filenames are distinct.
2. From the checkout, apply `git apply <path-to-delivery>/Harness/test-build.patch`. This restores the instrumentation Compose BOM and adds the opt-in local runner property. Production Kotlin is unchanged.
3. Start an API 37 Android emulator and verify `adb devices` reports it. The example runner uses `emulator-5554` by default.
4. From the checkout, run `gradlew.bat :app:assembleDebug :app:assembleDebugAndroidTest :app:testDebugUnitTest --max-workers=2 --console=plain`. This compiles the UI suite and separately runs existing MDP unit regressions.
5. Run the following suites separately using `powershell -ExecutionPolicy Bypass -File <delivery>/Harness/Run-Tests.ps1 -Project <checkout> -Suite <suite>`.

## Normal

`-Suite Normal` builds/installs with AndroidJUnitRunner and invokes the nine Person A classes, Person B readiness/statistics/projector classes and the existing MDP profile class, one class per instrumentation call. Person A live role/login methods receive no account arguments and are blocked rather than publishing private command-line credentials. The invalid-credentials UI test uses a deliberately fake account. Source-inspection markers are JUnit assumptions; the final report classifies them separately rather than claiming they executed missing UI.

## Local

Before `-Suite Local`, start the Firebase Firestore emulator on **127.0.0.1:8085**, project **demo-sqa-local**, with `firestore.local.rules` from this folder. A Firebase CLI example is `firebase emulators:start --only firestore --project demo-sqa-local --config <delivery>/Harness/firebase.json`. Use a compatible cached/emulator version; the recorded run used Firestore emulator 1.22.0. The two persistence/editor classes assert the demo project and local host before writing. The runner maps the emulator port with adb reverse and removes the mapping afterward.

Do not deploy these fixture rules. A local pass does not establish deployed permissions, real committee identity or authentic QR attendance.

## StudentReadOnly

`-Suite StudentReadOnly` rebuilds/installs the normal runner and prompts for the approved account. The password prompt is masked. Input is transferred through stdin into an app-private file, is redacted from exported output and is removed afterward. Authentication creates a session; the suite requests revocation and signs out during cleanup. No shared booking/event/attendance/profile/points records are written.

The suite tests the actual LoginPage/AuthManager/Firebase session path, own profile/server reads, persisted-total display, own participant reader and the authenticated scanner entry. Missing or rejected account prerequisites must remain visible. An empty participant read is not an attendance/history/award pass. Do not paste a password into source, a published command, screenshots or evidence.

## Evidence and outcomes

Raw transcripts are saved under the checkout's `docs/qa/evidence/`. An instrumentation process finishing successfully does not mean all assertions passed; inspect its per-method status codes. Preserve failed and skipped results. Match the class/method to the canonical PA-/PB- case key using `case-records.csv` and `method-results.csv`.

The included fresh delivery records use individual per-class transcripts and structured JSON. The convenience repeat runner concatenates each separately invoked class into one redacted transcript for the selected suite. This changes the output container, not the tests or their expected behaviour.

## Full local Firebase (new, no MDP account required)

See [FullLocalFirebase/README.md](FullLocalFirebase/README.md). This adds Auth and the unmodified pinned session functions to Firestore, and runs 12 additional checks. Keep the two demo suites separate because they intentionally use different project IDs.
