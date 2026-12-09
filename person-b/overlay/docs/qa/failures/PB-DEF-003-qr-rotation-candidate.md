# PB-DEF-003: QR rotates every 15 seconds rather than required 10

Observed 9 December 2026 on **unmerged attendance-qr / b285e68**, not current main. Requirement C4 still says refresh every 10 seconds.

Reproduce: run PersonBQrBranchTest.projector_rotatesAtRequiredTenSecondBoundary. Synthetic event/secret; issuedAt=3,000,000 ms. Generate displays at +9,999 ms and +10,000 ms. Expected: payload changes at 10 seconds. Actual: payload is identical; AttendanceToken.SLOT_MILLIS is 15,000. Assertion failed in the completed 26-method run.

Status: Open candidate requirement mismatch. Ask MDP to implement the unchanged 10-second rule or obtain a formal requirements change; do not silently alter this expectation. This helper check does not establish mirroring/camera/backend behaviour. [Execution evidence](../branch-tests/attendance-qr/execution-2026-12-09.md).
