# Unmerged QR candidate tests — 9 December 2026

These tests require MDP branch `attendance-qr`, reviewed at **b285e6819cd53a91f35850de7370d4e584985624**. Main remains **17f35ee** and does not contain these APIs. Keep PersonBQrBranchTest.kt in this documentation folder on the main-based overlay; copying it into main's Android test sources would break compilation.

The new branch adds HMAC token generation, QR payload parsing, a stateful projector and a temporary demo host. It does not connect the normal student scanner/committee Attendance route or implement server verification/offline awards. The requirements file is unchanged and specifies 10-second rotation/validity; the prototype implements 15-second slots plus previous-slot grace.

## Reproduce on Windows

1. Make a separate MDP checkout/worktree of `attendance-qr` at the reviewed commit. Keep the candidate's ZXing dependency. Configure its normal local Android SDK/Google services build files as for your existing MDP checkout; these machine/configuration files are not published here.
2. Start the Android emulator. No supplied account or Firestore emulator is required by these tests.
3. From the main-based MDP checkout containing the QA overlay, run:

```powershell
powershell.exe -NoProfile -ExecutionPolicy Bypass -File ".\docs\qa\branch-tests\attendance-qr\run-qr-candidate-checks.ps1" -Project "C:\path\to\separate\MDP-QR-checkout"
```

The runner copies this candidate-only test plus PersonBReadinessTest into the separate checkout, builds/installs its app/test APKs, and executes these classes with the normal AndroidJUnitRunner:

- AttendanceTokenTest: 18 existing MDP developer checks, including their current 15-second/grace contract.
- PersonBQrBranchTest: 5 supplementary SQA checks, including 3 acceptance-boundary assertions and 2 actual projector UI checks.
- PersonBReadinessTest: 3 direct-hosted entry-point checks.

Read the runner outcomes, not the build/ADB exit code. Requirement assertion failures are intentionally retained; do not change the 10-second oracle to get green results unless the requirement is formally changed. A cold launch that aborts before method results is setup evidence and can be retried separately without counting extra business failures.

The timing tests invoke the actual local helper at controlled timestamps. They do not exercise the camera, biometric API, a sealed attendance record, backend acceptance, point awards or wall-clock networking. The projector tests use a synthetic event/secret and the actual stateful screen. They do not prove online Prepare event, offline provisioning or screen mirroring.

See the dated repository review and structured execution record for the completed outcomes. The 36 full Person B UAT designs remain separate from these supplementary checks.
