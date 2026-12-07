# 04 — COMP3033 Coursework 2: Person A User Acceptance Test Plan (s-CPD)

**Project:** s-CPD — Student Co-Curricular Points and Development System  
**Repository:** `https://github.com/eunicetws/Group-K-Scpd-Tracker`  
**Active Snapshot:** `Group-K-Scpd-Tracker-main.zip` (SHA-256: `267b504d8f3f238d8c863b213f1dd78012847813546a6ea78e645f8a566f7a1d`)  
**Author / Owner:** Sanjivan (Person A — Access, Event Management, Discovery, and Booking)  
**Partner:** Atif (Person B — Attendance, QR, Offline Synchronisation, and Points)  
**Date:** 7 December 2026  

---

## 1. Purpose and Testing Objective

This test plan defines the User Acceptance Tests (UATs) for **Person A's** assigned functional areas of the **s-CPD** Android application. Its objective is to verify, from the end-user's perspective (Student, Club Committee, and Administrator/s-CPD Office), whether the implemented system satisfies the agreed acceptance criteria in `docs/User Stories.md`.

Local unit tests authored by the MDP development team (`app/src/test/`) verify internal Kotlin functions in isolation and are **not** substitutes for User Acceptance Testing. Automated UATs in this plan use **Kotlin** and **Jetpack Compose UI Testing APIs** (`androidx.compose.ui.test.junit4`) under `app/src/androidTest/java/com/example/myapplication/`.

---

## 2. Scope, Ownership Boundaries, and Justified Exclusions

### 2.1 In Scope (Person A — 16 Requirements, 46 UATs)
- **Confirmed Must-have (13 requirements):** `S1`, `S2`, `S3`, `S4`, `S5`, `S6`, `C1`, `C2`, `C3`, `C8`, `A1`, `A3`, `X1`.
- **Confirmed Nice-to-have (1 requirement):** `S13` (Event and check-out reminders; checkout-window trigger coordinated with Atif).
- **Provisional Must-have Added in Latest Repo (2 requirements — subject to partner confirmation):** `C9` (Committee login/club check), `C10` (Edit pending event; block approved-event edits). Both fall directly within Person A's access and event-lifecycle domains.

### 2.2 Out of Scope — Owned by Person B (Atif)
- **Confirmed Person B (17 requirements):** `S7–S12` (QR check-in/out, offline attendance, sync status, points/history, points removal), `C4–C7` (Projector rotating QR, offline QR prep, live count, manual check-out completion), `A2` (invalidate record/ledger reversal), `A4` (suspicious attendance flagging), `X2–X6` (QR replay/photo/Room tampering/duplicates/forgot checkout).
- **Provisional Person B (2 requirements):** `C11` (open/close check-in/out), `X7` (3-month sync deadline).

### 2.3 Justified Exclusions & Unallocated New Requirements
1. **Waitlist functionality (Excluded):** Mentioned in the historical 23 November handover, but **absent** from the authoritative `docs/User Stories.md`. Excluded to avoid inventing unagreed acceptance criteria (`DISC-03`).
2. **Admin Mobile UI Screens (Excluded):** `docs/system-architecture.md` specifies that Admin approvals occur via the backend database console (`A1`). Although `ui/admin/AddCourse.kt`, `AddSchool.kt`, and `AddUser.kt` exist in source, they are unreachable from `MainActivity.kt`/`mainApp.kt` and have no user story.
3. **Unallocated Nice-to-Have Stories (`C12`, `O1`, `O2`, `O3`):** Newly added in `docs/User Stories.md` without handover allocation. Notably, `O1`/`O2` (Calendar) are wired to `ComingSoon("Calendar")` in `ui/mainApp.kt`. Tracked for group traceability; excluded from Person A automation unless scope is expanded.

---

## 3. SQA Methodology (COMP3033 Alignment)

### 3.1 Model-Driven Test Design (MDTD)
Every test case follows a strict traceability chain:  
`User Story → Acceptance Criterion → Scenario → Stable Test ID → Kotlin Compose Test → Execution Result → Evidence`.  
Full mapping is maintained in `03-person-a-traceability-matrix.csv`.

### 3.2 Equivalence Partitioning (EP)
Inputs and states are partitioned into valid and invalid classes derived directly from `docs/User Stories.md`:
- **Authentication (`S1`, `C9`):** Valid credentials / empty email / empty password / incorrect credentials; active committee club / no club / inactive club.
- **Event Status (`S2`, `C2`, `C10`, `A1`):** `DRAFT` / `PENDING` / `APPROVED` / `REJECTED` (`Denied`) / `CANCELLED`.
- **Booking State (`S3–S6`):** Available capacity / full capacity / already booked / overlapping schedule / non-overlapping schedule; unattended / attended.
- **Event Creation (`C1`):** Valid complete form + EPF / missing required fields / missing EPF / invalid session time order.
- **Role Permissions (`C8`, `A3`, `X1`):** Student / Committee / Admin; enrolled device / unregistered device.

### 3.3 Boundary Value Analysis (BVA)
Only requirement-defined boundaries are tested (no invented field-length limits):
- **Capacity boundaries (`S3`, `S5`):** `bookedCount = capacity - 1` (last seat), `bookedCount = capacity` (full), transition back to `capacity - 1` (seat reopened).
- **Schedule adjacency (`S6`):** Overlap (`14:00–16:00` vs `15:00–17:00`, rejected) vs exact adjacency (`14:00–16:00` vs `16:00–18:00`, allowed).
- **Event time validity (`C1`):** `endTime < startTime` and `endTime == startTime` (rejected) vs `endTime > startTime` (valid).
- **Reminder & lockout boundaries (`S1`, `S13`):** 24-hour post-replacement attendance lockout (`T+23h59m` vs `T+24h01m`); 1-hour pre-event reminder (`startTime - 60m`).

### 3.4 RIPR Model Application
Every UAT is engineered to satisfy all four RIPR conditions:
1. **Reach:** Navigates through real Jetpack Compose UI composables (`LoginPage`, `DiscoverPage`, `SeeAllEventsPage`, `EventDetailsPage`, `ClubEventsPage`, `ClubEventReadOnlyPage`, `CreateEventPage`).
2. **Infect:** Supplies fault-triggering inputs/states (e.g., blank fields, full capacity, overlapping time windows, rejected status, missing EPF).
3. **Propagate:** Executes real UI interactions (`performTextInput`, `performClick`, `performScrollTo`) and ViewModel/rule state transitions.
4. **Reveal:** Asserts concrete user-visible outcomes (`assertIsDisplayed`, `assertDoesNotExist`, `assertIsNotEnabled`, callback/persistence state) rather than mere screen load.

---

## 4. Test Environment, Data & Isolation Strategy

| Element | Specification |
| :--- | :--- |
| **Build Toolchain** | AGP `9.4.0`, Gradle `9.6.0`, Kotlin `2.4.0`, JDK `25` (Gradle daemon), Java `11` source compatibility, `compileSdk`/`targetSdk = 37`, `minSdk = 24`. |
| **Test Framework** | `androidx.compose.ui:ui-test-junit4` (Compose BOM `2026.02.01`), `AndroidJUnitRunner`. |
| **Firebase Policy** | **Never** run destructive automated tests against production data. Live end-to-end tests require an MDP-approved test Firebase project (`group-k-scpd-tracker-test` or isolated test accounts with seed/reset script). |
| **UI Isolation** | Deterministic Compose UATs (`createComposeRule()`) use `PersonAUatTestHelpers.kt` fixtures to verify UI journeys and state transitions without mutating production Firestore; live Firebase UATs are gated behind explicit test-account environment setup. |
| **Known Testability Constraint** | `LoginPage.kt` and `CreateEventPage.kt` lack Compose `testTag` modifiers (`RISK-08`). Tests use `isEditable()` and exact UI text/contentDescription matchers until MDP adds stable tags. |

---

## 5. Detailed Person A Test Cases by Feature Batch

### Batch B — Authentication & Device Security (`S1`, `X1`) — 9 UATs
- **UAT-S1-01 (P1):** Valid Student login → creates session via `createSession` and navigates to Discover page. *(Blocked: needs test Firebase & emulator)*
- **UAT-S1-02 (P1):** Empty email + non-empty password → displays `"Enter your email and password"` and remains on `LoginPage`. *(Automated)*
- **UAT-S1-03 (P1):** Valid email + empty password → displays `"Enter your email and password"` and remains on `LoginPage`. *(Automated)*
- **UAT-S1-04 (P1):** Incorrect password → displays `"Incorrect Email or Password"` and remains on `LoginPage`. *(Blocked: needs test Firebase & emulator)*
- **UAT-S1-05 (P1):** First-time device enrolment binds signing key to student account. *(Blocked: unimplemented — `DISC-12`)*
- **UAT-S1-06 (P1):** New-phone login prompts explicit confirmation before replacing old device. *(Blocked: unimplemented — `DISC-12`)*
- **UAT-S1-07 (P1):** Attendance blocked for 24h after device replacement (`T+23h59m` rejected, `T+24h01m` allowed). *(Blocked: unimplemented — `DISC-12`)*
- **UAT-X1-01 (P1):** Friend attempts QR check-in using student's login on unregistered second phone → rejected (no signing key). *(Blocked: unimplemented — `DISC-12`)*
- **UAT-X1-02 (P1):** Positive control: enrolled phone check-in accepted after biometric check. *(Blocked: unimplemented — `DISC-12`)*

### Batch C — Student Discovery & Booking (`S2–S6`) — 16 UATs
- **UAT-S2-01 (P1):** Mixed statuses (`DRAFT`, `PENDING`, `APPROVED`, `REJECTED`, `CANCELLED`) → only `APPROVED` event visible on `DiscoverPage`. *(Automated)*
- **UAT-S2-02 (P1):** Search by event name (`"robotics"`) on `SeeAllEventsPage` matches case-insensitively and hides non-matching events. *(Automated)*
- **UAT-S2-03 (P1):** Filter by club in `SeeAllEventsPage` filter panel shows only selected club's events. *(Automated)*
- **UAT-S2-04 (P1):** Filter approved events by date. *(Code-verified defect `DEF-03`: no date filter exists)*
- **UAT-S2-05 (P1):** Filter approved events by s-CPD points. *(Code-verified defect `DEF-03`: no points filter exists)*
- **UAT-S2-06 (P1):** Non-matching search displays `"No events found"` empty state. *(Automated)*
- **UAT-S3-01 (P1):** Tapping `"Sign Up"` (spec: `"Book"`) updates state to `"You have signed up for this event"` + `"Cancel"`, shows event in Profile, decrements available seats by 1. *(UI automated; live Firestore needs test Firebase; note `DISC-07`)*
- **UAT-S3-02 (P1):** Already-booked student cannot double-book (UI hides `"Sign Up"`, backend throws `"You have already signed up"`). *(UI automated)*
- **UAT-S3-03 (P1):** Boundary: booking the last available seat (`capacity - 1 → capacity`) succeeds and renders `"Full"` for other students. *(UI automated)*
- **UAT-S3-04 (P1):** Concurrency: two independent students attempt `ParticipationManager.signUp` simultaneously on last seat → exactly 1 succeeds, other receives `"This event is full"`. *(Requires 2 test accounts + test Firebase)*
- **UAT-S4-01 (P1):** Tapping `"Cancel"` removes booking from Profile, restores `"Sign Up"` button, increments available seats by 1, cancels local reminders. *(UI automated)*
- **UAT-S4-02 (P1):** Attempting `"Cancel"` after attendance is signed displays error and preserves booking. *(UI automated)*
- **UAT-S5-01 (P1):** Full event (`bookedCount >= capacity > 0`) replaces `"Sign Up"` with disabled `"Full"` button. *(Automated)*
- **UAT-S5-02 (P1):** When a seat opens (`bookedCount < capacity`), `"Sign Up"` button is restored and enabled. *(Automated)*
- **UAT-S6-01 (P1):** Booking `15:00–17:00` while already booked for `14:00–16:00` shows clash warning and blocks booking. *(Code-verified defect `DEF-01`: no overlap check exists)*
- **UAT-S6-02 (P1):** Boundary: booking adjacent `16:00–18:00` after `14:00–16:00` is allowed without warning. *(Blocked pending `DEF-01` fix & test Firebase)*

### Batch D — Committee Event Lifecycle (`C1–C3`, `C10`) — 11 UATs
- **UAT-C1-01 (P1):** Valid complete form + EPF → submits as `PENDING`, shows `"Submitted for approval. Status: Pending approval."`. *(Automated)*
- **UAT-C1-02 (P1):** Blank required fields → inline errors highlighted (`"Title is required"`, `"Venue is required"`, etc.) and submission blocked. *(Automated)*
- **UAT-C1-03 (P1):** End time before/equal to start time → `"End time must be after the start time"` highlighted and submission blocked. *(Automated)*
- **UAT-C1-04 (P2):** Valid fields without EPF → `"Upload the EPF"` error shown and submission blocked. *(Automated)*
- **UAT-C2-01 (P1):** `ClubEventsPage` displays events under `Drafts`, `Pending Approval`, `Approved`, and `Denied` (spec: `Rejected`). *(Automated)*
- **UAT-C2-02 (P1):** Rejected/Denied event displays `"Comment from admin: <reason>"` and `"Resubmit"` button. *(Automated)*
- **UAT-C2-03 (P1):** Tapping `"Resubmit"` triggers resubmission back to `PENDING` and clears rejection reason. *(Automated)*
- **UAT-C3-01 (P1):** Tapping `"Cancel event"` on an approved future event displays confirmation dialog (`"Cancel this event?"`), and confirming triggers cancellation to `CANCELLED`. *(Automated)*
- **UAT-C3-02 (P1):** Cancelling an approved event sends a notification to every booked student. *(Code-verified defect `DEF-02`: `EventManager.cancelEvent` sends no notifications)*
- **UAT-C10-01 (P1, Provisional):** Pending event displays `"Edit"` button and saving preserves `PENDING` status. *(Automated)*
- **UAT-C10-02 (P1, Provisional):** Approved event hides `"Edit"` button and only allows `"Cancel event"`. *(Automated)*

### Batch E — Role Permissions & Backend Approval (`C8`, `C9`, `A1`, `A3`) — 7 UATs
- **UAT-C8-01 (P1):** Committee event detail view contains no Approve/Reject controls; direct Firestore status mutation is rejected by server. *(UI automated; server test blocked by `ENV-04`)*
- **UAT-C9-01 (P1, Provisional):** Valid committee user with active club reaches Committee Events tab. *(Blocked by `ENV-04`; note `DEF-05`)*
- **UAT-C9-02 (P1, Provisional):** User with no club ID or inactive club receives `PERMISSION_DENIED` error. *(Error-mapping automated; live call blocked by `ENV-04`)*
- **UAT-A1-01 (P1):** Backend DB sets `status = "APPROVED"` → event appears in student Discover and club Approved section. *(Blocked by `ENV-04`)*
- **UAT-A1-02 (P1):** Backend DB sets `status = "REJECTED"` + reason → hidden from students; club sees Rejected/Denied + reason. *(Blocked by `ENV-04`)*
- **UAT-A3-01 (P1):** Server-side Firestore rules refuse committee attempt to update `status` to `APPROVED`. *(Blocked by `ENV-04` / `RISK-04`)*
- **UAT-A3-02 (P1):** App signup creates student role only; `createSession(COMMITTEE)` is refused by server. *(Blocked by `ENV-04`)*

### Batch F — Event Reminders (`S13`, Nice-to-Have) — 3 UATs
- **UAT-S13-01 (P3):** Reminder scheduled 1 hour before booked event start. *(Automated assertion exposing `DEF-04`: code schedules 30 min)*
- **UAT-S13-02 (P3):** Notification triggered when check-out window opens. *(Blocked: unimplemented — `DEF-04`)*
- **UAT-S13-03 (P3):** Cancelling a booking cancels WorkManager jobs tagged with `eventId`. *(Automated)*

---

## 6. Pass / Fail / Block Criteria
- **Passed:** Test executed on Android device/emulator (and test Firebase where required) and all expected oracle assertions succeeded.
- **Failed:** Test executed and observed behaviour contradicted the authoritative acceptance criterion.
- **Blocked:** Execution prevented by missing environment/SDK, missing test Firebase project/rules, or unimplemented feature.
- **Not run:** No execution attempted.
