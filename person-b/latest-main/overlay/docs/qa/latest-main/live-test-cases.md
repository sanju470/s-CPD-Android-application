# Supplementary live student checks — 11 December 2026

These five checks ran on c83f0b0. They supplement the 36 Person B designs; they are not the partner's 55-test suite.

## LIVE-PB-LOGIN-01

| Lecture field | Detail |
|---|---|
| ID | LIVE-PB-LOGIN-01 |
| Description | Real student login creates a saved Student session |
| Pre-conditions | Approved private student account, internet, normal runner and target Firebase project |
| Procedure | Open real LoginPage; enter runtime credentials; tap Login; inspect callback/auth/session state |
| Test data | Approved account alias only; credentials supplied through app-private runtime input |
| Expected result | Student role returned, Firebase user exists and server session saved |
| Actual result | Passed |

## LIVE-PB-PROFILE-01

| Lecture field | Detail |
|---|---|
| ID | LIVE-PB-PROFILE-01 |
| Description | Student can read their own server profile |
| Pre-conditions | Actual authenticated student session |
| Procedure | Read users/{own UID} with Source.SERVER; verify existence, matching UID and a display name |
| Test data | Authenticated UID internally; personal fields are not published |
| Expected result | Own profile is readable and associated with the signed-in student |
| Actual result | Passed |

## LIVE-PB-PROFILE-02

| Lecture field | Detail |
|---|---|
| ID | LIVE-PB-PROFILE-02 |
| Description | Profile screen displays persisted points and event totals consistently |
| Pre-conditions | Readable own profile and authenticated student session |
| Procedure | Read totals from server; open real Profile wrapper; compare rendered totals |
| Test data | Existing scpd_points/total_events fields; absent values follow current UI zero fallback |
| Expected result | Displayed totals match stored values; no award calculation inferred |
| Actual result | Passed |

## LIVE-PB-HISTORY-01

| Lecture field | Detail |
|---|---|
| ID | LIVE-PB-HISTORY-01 |
| Description | Production reader can read scoped participant data |
| Pre-conditions | Authenticated student; no seed/write operation |
| Procedure | Query participants by own UID from server; call production getSignUps; compare count and scope |
| Test data | Observed 0 participant rows; no completed attendance fixture |
| Expected result | Read completes and scopes records correctly; empty data is not history acceptance |
| Actual result | Passed for read availability; history/award journeys remain blocked |

## LIVE-PB-SCAN-01

| Lecture field | Detail |
|---|---|
| ID | LIVE-PB-SCAN-01 |
| Description | Authenticated attendance entry must reach an implemented scanner |
| Pre-conditions | Successful real student login; direct-hosted MainApp using that authenticated state |
| Procedure | Open Scan QR; check for Coming soon placeholder |
| Test data | Approved student session; no QR capture, biometric or attendance write |
| Expected result | Scanner entry is implemented rather than a placeholder |
| Actual result | Failed: Scan Attendance Coming soon |
