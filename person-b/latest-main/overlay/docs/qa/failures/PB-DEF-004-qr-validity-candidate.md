# PB-DEF-004: token helper accepts QR codes beyond 10 seconds

Observed 9 December 2026 on **unmerged attendance-qr / b285e68**, not a deployed verifier. Requirement X2 says each QR is valid for 10 seconds and must remain valid after biometrics.

Reproduce: generate a valid IN code at controlled boundary 3,000,000 ms. Call production AttendanceToken.isValidNow with the same event/secret/code at +10,001 ms and +29,999 ms. Expected: both reject under X2. Actual: both accept; the helper uses a 15-second slot and also accepts the previous slot. Two assertions failed in the completed candidate run.

Status: Open candidate requirement mismatch. Expiry needs the agreed rule and validation at completion time; simply changing rotation to 10 seconds while accepting a previous slot can still extend validity beyond 10 seconds. No actual biometric invocation, sealed attendance replay, deployed server acceptance or points award was tested. [Raw/structured outcomes and scope](../branch-tests/attendance-qr/execution-2026-12-09.md).
