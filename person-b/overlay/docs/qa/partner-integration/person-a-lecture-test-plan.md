# Person A cases in the common lecture format

Imported from Sanjivan's Person-A branch (4c2cdef), CSV source. Original package is preserved separately. This converts formatting, not the business oracle. Current method-level results are recorded separately; a mocked callback does not establish live backend persistence. The package's predicted passes and original deadline are not independently confirmed.

## UAT-S1-01

Linked requirement: S1. Testing priority: P1.

| Field | Detail |
|---|---|
| **ID** | UAT-S1-01 |
| **Description** | Valid student login navigates to Discover |
| **Pre-conditions** | App launched logged out; MDP test student account exists in test Firebase |
| **Procedure** | 1. Tap Go To Login. 2. Enter valid email and password. 3. Tap Login. |
| **Test data** | student.valid@test.unm.edu.my / ValidPass123! |
| **Expected result** | Session created via createSession; user navigates to Discover page. |
| **Actual result** | Complete-case result not inferred from the partner's unexecuted package. Consult the separate method-level runtime record; backend-dependent parts still require authorised fixtures. |

## UAT-S1-02

Linked requirement: S1. Testing priority: P1.

| Field | Detail |
|---|---|
| **ID** | UAT-S1-02 |
| **Description** | Empty email rejected on LoginPage |
| **Pre-conditions** | LoginPage displayed |
| **Procedure** | 1. Leave Email blank. 2. Enter non-empty Password. 3. Tap Login. |
| **Test data** | Email: ''; Password: 'SomePassword123' |
| **Expected result** | Error 'Enter your email and password' is displayed; user remains on LoginPage. |
| **Actual result** | Complete-case result not inferred from the partner's unexecuted package. Consult the separate method-level runtime record; backend-dependent parts still require authorised fixtures. |

## UAT-S1-03

Linked requirement: S1. Testing priority: P1.

| Field | Detail |
|---|---|
| **ID** | UAT-S1-03 |
| **Description** | Empty password rejected on LoginPage |
| **Pre-conditions** | LoginPage displayed |
| **Procedure** | 1. Enter valid Email. 2. Leave Password blank. 3. Tap Login. |
| **Test data** | Email: 'student@test.unm.edu.my'; Password: '' |
| **Expected result** | Error 'Enter your email and password' is displayed; user remains on LoginPage. |
| **Actual result** | Complete-case result not inferred from the partner's unexecuted package. Consult the separate method-level runtime record; backend-dependent parts still require authorised fixtures. |

## UAT-S1-04

Linked requirement: S1. Testing priority: P1.

| Field | Detail |
|---|---|
| **ID** | UAT-S1-04 |
| **Description** | Incorrect password rejected on LoginPage |
| **Pre-conditions** | LoginPage displayed; network online |
| **Procedure** | 1. Enter valid email and wrong password. 2. Tap Login. |
| **Test data** | Email: 'student.valid@test.unm.edu.my'; Password: 'WrongPassword!' |
| **Expected result** | Error 'Incorrect Email or Password' is displayed; user stays on LoginPage. |
| **Actual result** | Complete-case result not inferred from the partner's unexecuted package. Consult the separate method-level runtime record; backend-dependent parts still require authorised fixtures. |

## UAT-S1-05

Linked requirement: S1. Testing priority: P1.

| Field | Detail |
|---|---|
| **ID** | UAT-S1-05 |
| **Description** | First-time device enrolment on student login |
| **Pre-conditions** | Fresh student account with no enrolled device public key |
| **Procedure** | 1. Log in as student on Device A. 2. Inspect Keystore and Firestore users/{uid} device binding. |
| **Test data** | New test student account on Device A |
| **Expected result** | Device A is enrolled with signing key in Keystore and public key persisted to Firestore users/{uid}. |
| **Actual result** | Complete-case result not inferred from the partner's unexecuted package. Consult the separate method-level runtime record; backend-dependent parts still require authorised fixtures. |

## UAT-S1-06

Linked requirement: S1. Testing priority: P1.

| Field | Detail |
|---|---|
| **ID** | UAT-S1-06 |
| **Description** | New-device replacement confirmation dialog |
| **Pre-conditions** | Student account already enrolled on Device A |
| **Procedure** | 1. Log in on Device B. 2. Verify confirmation prompt appears. 3. Cancel once (remains on Device A), then retry and confirm. |
| **Test data** | Same student credentials on Device B |
| **Expected result** | Prompt requires explicit confirmation before replacing Device A's enrolment. |
| **Actual result** | Complete-case result not inferred from the partner's unexecuted package. Consult the separate method-level runtime record; backend-dependent parts still require authorised fixtures. |

## UAT-S1-07

Linked requirement: S1. Testing priority: P1.

| Field | Detail |
|---|---|
| **ID** | UAT-S1-07 |
| **Description** | 24-hour attendance lockout boundary after device replacement |
| **Pre-conditions** | Device B just replaced Device A; active check-in session open |
| **Procedure** | 1. Attempt attendance check-in on Device B within 24h. 2. Retry after 24h window. |
| **Test data** | Clock at T+23h59m and T+24h01m |
| **Expected result** | Rejected before 24h boundary; permitted after 24h boundary. |
| **Actual result** | Complete-case result not inferred from the partner's unexecuted package. Consult the separate method-level runtime record; backend-dependent parts still require authorised fixtures. |

## UAT-S2-01

Linked requirement: S2. Testing priority: P1.

| Field | Detail |
|---|---|
| **ID** | UAT-S2-01 |
| **Description** | Approved events visible while Pending/Rejected/Cancelled hidden |
| **Pre-conditions** | Dataset contains Approved, Pending, Rejected, Draft, and Cancelled events |
| **Procedure** | 1. Render/open Discover page with mixed-status events. 2. Inspect visible event titles. |
| **Test data** | 5 seeded events (1 per EventStatus) |
| **Expected result** | Only the APPROVED event appears; DRAFT, PENDING, REJECTED, and CANCELLED events do not exist on screen. |
| **Actual result** | Complete-case result not inferred from the partner's unexecuted package. Consult the separate method-level runtime record; backend-dependent parts still require authorised fixtures. |

## UAT-S2-02

Linked requirement: S2. Testing priority: P1.

| Field | Detail |
|---|---|
| **ID** | UAT-S2-02 |
| **Description** | Search approved events by name (case-insensitive) |
| **Pre-conditions** | SeeAllEventsPage open with multiple approved events |
| **Procedure** | 1. Open See All events. 2. Type 'robotics' into search box. |
| **Test data** | Events: 'Robotics Workshop', 'Debate Open'; Query: 'robotics' |
| **Expected result** | 'Robotics Workshop' is displayed; 'Debate Open' does not exist. |
| **Actual result** | Complete-case result not inferred from the partner's unexecuted package. Consult the separate method-level runtime record; backend-dependent parts still require authorised fixtures. |

## UAT-S2-03

Linked requirement: S2. Testing priority: P1.

| Field | Detail |
|---|---|
| **ID** | UAT-S2-03 |
| **Description** | Filter approved events by club in filter panel |
| **Pre-conditions** | SeeAllEventsPage open with events from Club A and Club B |
| **Procedure** | 1. Tap Filter icon. 2. Select 'CSS' under clubs. 3. Verify displayed list. |
| **Test data** | Club A ('CSS'), Club B ('Music Soc') |
| **Expected result** | Only Club A's approved event is displayed; Club B's event is hidden. |
| **Actual result** | Complete-case result not inferred from the partner's unexecuted package. Consult the separate method-level runtime record; backend-dependent parts still require authorised fixtures. |

## UAT-S2-04

Linked requirement: S2. Testing priority: P1.

| Field | Detail |
|---|---|
| **ID** | UAT-S2-04 |
| **Description** | Filter approved events by date range/day |
| **Pre-conditions** | SeeAllEventsPage open with events on two distinct dates |
| **Procedure** | 1. Open Filter panel. 2. Select date filter for Tomorrow. |
| **Test data** | Event 1 (Tomorrow), Event 2 (Next Week) |
| **Expected result** | Only Event 1 appears. [DEFECT DEF-03: No date filter control exists in SeeAllEventsPage.kt] |
| **Actual result** | Complete-case result not inferred from the partner's unexecuted package. Consult the separate method-level runtime record; backend-dependent parts still require authorised fixtures. |

## UAT-S2-05

Linked requirement: S2. Testing priority: P1.

| Field | Detail |
|---|---|
| **ID** | UAT-S2-05 |
| **Description** | Filter approved events by s-CPD points |
| **Pre-conditions** | SeeAllEventsPage open with 2-point and 5-point events |
| **Procedure** | 1. Open Filter panel. 2. Filter for 5 s-CPD points. |
| **Test data** | Event A (2 pts), Event B (5 pts) |
| **Expected result** | Only Event B appears. [DEFECT DEF-03: No points filter control exists in SeeAllEventsPage.kt] |
| **Actual result** | Complete-case result not inferred from the partner's unexecuted package. Consult the separate method-level runtime record; backend-dependent parts still require authorised fixtures. |

## UAT-S2-06

Linked requirement: S2. Testing priority: P1.

| Field | Detail |
|---|---|
| **ID** | UAT-S2-06 |
| **Description** | Empty state when search matches zero events |
| **Pre-conditions** | SeeAllEventsPage open with approved events |
| **Procedure** | 1. Type 'NonExistentEventXYZ999' in search box. |
| **Test data** | Query: 'NonExistentEventXYZ999' |
| **Expected result** | 'No events found' empty state text is displayed; no event cards shown. |
| **Actual result** | Complete-case result not inferred from the partner's unexecuted package. Consult the separate method-level runtime record; backend-dependent parts still require authorised fixtures. |

## UAT-S3-01

Linked requirement: S3. Testing priority: P1.

| Field | Detail |
|---|---|
| **ID** | UAT-S3-01 |
| **Description** | Successful student booking updates UI and capacity |
| **Pre-conditions** | Student logged in; Approved event with capacity=10, bookedCount=4 |
| **Procedure** | 1. Open EventDetailsPage. 2. Tap 'Sign Up' (spec: 'Book'). 3. Open Profile -> Events you have Registered. 4. Verify Firestore bookedCount. |
| **Test data** | Event 'Tech Talk' (capacity=10, booked=4) |
| **Expected result** | UI shows 'You have signed up for this event' & 'Cancel'; event appears in Profile; bookedCount becomes 5. [Note DISC-07: seat count not displayed on EventDetailsPage] |
| **Actual result** | Complete-case result not inferred from the partner's unexecuted package. Consult the separate method-level runtime record; backend-dependent parts still require authorised fixtures. |

## UAT-S3-02

Linked requirement: S3. Testing priority: P1.

| Field | Detail |
|---|---|
| **ID** | UAT-S3-02 |
| **Description** | Duplicate booking attempt rejected |
| **Pre-conditions** | Student already signed up for event |
| **Procedure** | 1. View already-booked event. 2. Attempt direct ParticipationManager.signUp again. |
| **Test data** | Same eventId and student uid |
| **Expected result** | UI hides Sign Up (shows Cancel); backend transaction throws 'You have already signed up' and bookedCount unchanged. |
| **Actual result** | Complete-case result not inferred from the partner's unexecuted package. Consult the separate method-level runtime record; backend-dependent parts still require authorised fixtures. |

## UAT-S3-03

Linked requirement: S3. Testing priority: P1.

| Field | Detail |
|---|---|
| **ID** | UAT-S3-03 |
| **Description** | Boundary: booking when remaining seats == 1 |
| **Pre-conditions** | Approved event with capacity=5, bookedCount=4 |
| **Procedure** | 1. Tap Sign Up. 2. Verify bookedCount=5 and EventRules.isFull == true. |
| **Test data** | Event 'Last Seat Workshop' (4/5 booked) |
| **Expected result** | Booking succeeds; capacity is now 5/5 (full) for other students. |
| **Actual result** | Complete-case result not inferred from the partner's unexecuted package. Consult the separate method-level runtime record; backend-dependent parts still require authorised fixtures. |

## UAT-S3-04

Linked requirement: S3. Testing priority: P1.

| Field | Detail |
|---|---|
| **ID** | UAT-S3-04 |
| **Description** | Concurrent last-seat booking race condition |
| **Pre-conditions** | Two independent authenticated student sessions (Student A, Student B); event with capacity=1, bookedCount=0 |
| **Procedure** | 1. Synchronize Student A and Student B with CountDownLatch. 2. Trigger ParticipationManager.signUp simultaneously from both sessions. |
| **Test data** | Event 'Final Seat' (0/1) |
| **Expected result** | Exactly 1 transaction succeeds (bookedCount==1); the other fails with 'This event is full' and displays error. |
| **Actual result** | Complete-case result not inferred from the partner's unexecuted package. Consult the separate method-level runtime record; backend-dependent parts still require authorised fixtures. |

## UAT-S4-01

Linked requirement: S4. Testing priority: P1.

| Field | Detail |
|---|---|
| **ID** | UAT-S4-01 |
| **Description** | Cancel booking removes event and restores seat |
| **Pre-conditions** | Student booked into event (capacity=10, bookedCount=5); attendance not signed |
| **Procedure** | 1. Open EventDetailsPage. 2. Tap 'Cancel'. 3. Verify Profile and Firestore bookedCount. |
| **Test data** | Booked event 'Tech Talk' |
| **Expected result** | UI reverts to 'Sign Up'; event removed from Profile; bookedCount decremented to 4; local WorkManager reminders cancelled. |
| **Actual result** | Complete-case result not inferred from the partner's unexecuted package. Consult the separate method-level runtime record; backend-dependent parts still require authorised fixtures. |

## UAT-S4-02

Linked requirement: S4. Testing priority: P1.

| Field | Detail |
|---|---|
| **ID** | UAT-S4-02 |
| **Description** | Cancellation rejected when attended == true |
| **Pre-conditions** | Participation record has attended=true |
| **Procedure** | 1. Tap Cancel on EventDetailsPage. |
| **Test data** | Event with attended=true |
| **Expected result** | ParticipationManager.cancel rejects with 'Your attendance is already signed'; booking remains. |
| **Actual result** | Complete-case result not inferred from the partner's unexecuted package. Consult the separate method-level runtime record; backend-dependent parts still require authorised fixtures. |

## UAT-S5-01

Linked requirement: S5. Testing priority: P1.

| Field | Detail |
|---|---|
| **ID** | UAT-S5-01 |
| **Description** | Full event shows disabled Full button |
| **Pre-conditions** | Unbooked student views event where capacity > 0 and bookedCount >= capacity |
| **Procedure** | 1. Open EventDetailsPage for full event. |
| **Test data** | Event with capacity=20, bookedCount=20 |
| **Expected result** | 'Full' button is displayed and disabled; 'Sign Up' button does not exist. |
| **Actual result** | Complete-case result not inferred from the partner's unexecuted package. Consult the separate method-level runtime record; backend-dependent parts still require authorised fixtures. |

## UAT-S5-02

Linked requirement: S5. Testing priority: P1.

| Field | Detail |
|---|---|
| **ID** | UAT-S5-02 |
| **Description** | Seat freed restores Sign Up button |
| **Pre-conditions** | Event transitions from bookedCount=20/20 to 19/20 |
| **Procedure** | 1. Refresh/recompose EventDetailsPage after another student cancels. |
| **Test data** | Event with capacity=20, bookedCount=19 |
| **Expected result** | 'Sign Up' button is displayed and enabled; 'Full' does not exist. |
| **Actual result** | Complete-case result not inferred from the partner's unexecuted package. Consult the separate method-level runtime record; backend-dependent parts still require authorised fixtures. |

## UAT-S6-01

Linked requirement: S6. Testing priority: P1.

| Field | Detail |
|---|---|
| **ID** | UAT-S6-01 |
| **Description** | Overlapping event booking blocked with clash warning |
| **Pre-conditions** | Student booked for Event A (14:00-16:00) |
| **Procedure** | 1. Open Event B. 2. Tap Sign Up. |
| **Test data** | Event B (15:00-17:00) on same date |
| **Expected result** | Clash warning displayed; booking is blocked and bookedCount unchanged. [DEFECT DEF-01: Overlap check missing in ParticipationManager.kt] |
| **Actual result** | Complete-case result not inferred from the partner's unexecuted package. Consult the separate method-level runtime record; backend-dependent parts still require authorised fixtures. |

## UAT-S6-02

Linked requirement: S6. Testing priority: P1.

| Field | Detail |
|---|---|
| **ID** | UAT-S6-02 |
| **Description** | Boundary: adjacent event (end == next start) allowed |
| **Pre-conditions** | Student booked for Event A (14:00-16:00) |
| **Procedure** | 1. Open Event C. 2. Tap Sign Up. |
| **Test data** | Event C (16:00-18:00) on same date |
| **Expected result** | Booking succeeds without clash warning. |
| **Actual result** | Complete-case result not inferred from the partner's unexecuted package. Consult the separate method-level runtime record; backend-dependent parts still require authorised fixtures. |

## UAT-S13-01

Linked requirement: S13. Testing priority: P3.

| Field | Detail |
|---|---|
| **ID** | UAT-S13-01 |
| **Description** | Event reminder fires 1 hour before booked event |
| **Pre-conditions** | Student booked event starting at T+1h; notification permission granted |
| **Procedure** | 1. Book event. 2. Inspect ReminderRules.reminders(event, now) and scheduled WorkManager delay. |
| **Test data** | Event startTime = now + 60 min |
| **Expected result** | Reminder scheduled at startTime - 60 min. [DEFECT DEF-04: ReminderRules.kt uses 30 min instead of 1 hour] |
| **Actual result** | Complete-case result not inferred from the partner's unexecuted package. Consult the separate method-level runtime record; backend-dependent parts still require authorised fixtures. |

## UAT-S13-02

Linked requirement: S13. Testing priority: P3.

| Field | Detail |
|---|---|
| **ID** | UAT-S13-02 |
| **Description** | Notification triggered when check-out window opens |
| **Pre-conditions** | Student checked into booked event; committee opens check-out window |
| **Procedure** | 1. Committee opens check-out window. 2. Observe student notifications. |
| **Test data** | Booked & checked-in event |
| **Expected result** | Student receives check-out open notification. [DEFECT DEF-04: No checkout reminder exists] |
| **Actual result** | Complete-case result not inferred from the partner's unexecuted package. Consult the separate method-level runtime record; backend-dependent parts still require authorised fixtures. |

## UAT-S13-03

Linked requirement: S13. Testing priority: P3.

| Field | Detail |
|---|---|
| **ID** | UAT-S13-03 |
| **Description** | Booking cancellation removes scheduled WorkManager reminders |
| **Pre-conditions** | Student booked event with WorkManager reminder enqueued |
| **Procedure** | 1. Schedule reminder via EventReminders.schedule. 2. Cancel via EventReminders.cancel. 3. Query WorkManager tags. |
| **Test data** | Event ID 'ev-rem-1' |
| **Expected result** | All pending WorkManager jobs tagged 'ev-rem-1' are cancelled. |
| **Actual result** | Complete-case result not inferred from the partner's unexecuted package. Consult the separate method-level runtime record; backend-dependent parts still require authorised fixtures. |

## UAT-C1-01

Linked requirement: C1. Testing priority: P1.

| Field | Detail |
|---|---|
| **ID** | UAT-C1-01 |
| **Description** | Valid committee event submission creates Pending event |
| **Pre-conditions** | Committee user on CreateEventPage with valid fields and EPF uploaded |
| **Procedure** | 1. Fill Title, Venue, Date/Time, Target, Category, Activity Type, EPF. 2. Tap Submit. |
| **Test data** | Valid NewEvent + future session + EPF PDF |
| **Expected result** | Event saved with status PENDING; UI displays 'Submitted for approval. Status: Pending approval.' |
| **Actual result** | Complete-case result not inferred from the partner's unexecuted package. Consult the separate method-level runtime record; backend-dependent parts still require authorised fixtures. |

## UAT-C1-02

Linked requirement: C1. Testing priority: P1.

| Field | Detail |
|---|---|
| **ID** | UAT-C1-02 |
| **Description** | Missing required fields show inline errors and block submission |
| **Pre-conditions** | Committee user on empty CreateEventPage |
| **Procedure** | 1. Leave required fields blank. 2. Tap Submit. |
| **Test data** | Blank Title, Venue, Sessions, Category, Activity Type |
| **Expected result** | Inline error messages ('Title is required', 'Venue is required', etc.) displayed; createEvent callback NOT invoked. |
| **Actual result** | Complete-case result not inferred from the partner's unexecuted package. Consult the separate method-level runtime record; backend-dependent parts still require authorised fixtures. |

## UAT-C1-03

Linked requirement: C1. Testing priority: P1.

| Field | Detail |
|---|---|
| **ID** | UAT-C1-03 |
| **Description** | End time before or equal to start time rejected |
| **Pre-conditions** | CreateEventPage with future start time and end time <= start time |
| **Procedure** | 1. Configure session with end <= start. 2. Tap Submit. |
| **Test data** | startTime = now+2h, endTime = now+1h |
| **Expected result** | Error 'End time must be after the start time' displayed; nothing sent. |
| **Actual result** | Complete-case result not inferred from the partner's unexecuted package. Consult the separate method-level runtime record; backend-dependent parts still require authorised fixtures. |

## UAT-C1-04

Linked requirement: C1. Testing priority: P2.

| Field | Detail |
|---|---|
| **ID** | UAT-C1-04 |
| **Description** | Valid fields without EPF blocked from submission |
| **Pre-conditions** | CreateEventPage with all text/date fields valid, no EPF attached |
| **Procedure** | 1. Tap Submit without uploading EPF. |
| **Test data** | Valid form, epf = null |
| **Expected result** | Error 'Upload the EPF' displayed; event is not submitted. |
| **Actual result** | Complete-case result not inferred from the partner's unexecuted package. Consult the separate method-level runtime record; backend-dependent parts still require authorised fixtures. |

## UAT-C2-01

Linked requirement: C2. Testing priority: P1.

| Field | Detail |
|---|---|
| **ID** | UAT-C2-01 |
| **Description** | Committee sees events grouped by Drafts/Pending/Approved/Denied |
| **Pre-conditions** | Club has events in DRAFT, PENDING, APPROVED, and REJECTED statuses |
| **Procedure** | 1. Open ClubEventsPage. |
| **Test data** | 4 club events (1 per status) |
| **Expected result** | Sections 'Drafts', 'Pending Approval', 'Approved', and 'Denied' (spec: Rejected) each display their corresponding event. |
| **Actual result** | Complete-case result not inferred from the partner's unexecuted package. Consult the separate method-level runtime record; backend-dependent parts still require authorised fixtures. |

## UAT-C2-02

Linked requirement: C2. Testing priority: P1.

| Field | Detail |
|---|---|
| **ID** | UAT-C2-02 |
| **Description** | Rejected event displays admin rejection reason and Resubmit button |
| **Pre-conditions** | Club event has status=REJECTED and rejectionReason='Insufficient venue details' |
| **Procedure** | 1. Open ClubEventReadOnlyPage for rejected event. |
| **Test data** | Rejected Event + rejectionReason |
| **Expected result** | Displays 'Denied' (spec: 'Rejected'), 'Comment from admin: Insufficient venue details', and 'Resubmit' button. |
| **Actual result** | Complete-case result not inferred from the partner's unexecuted package. Consult the separate method-level runtime record; backend-dependent parts still require authorised fixtures. |

## UAT-C2-03

Linked requirement: C2. Testing priority: P1.

| Field | Detail |
|---|---|
| **ID** | UAT-C2-03 |
| **Description** | Resubmit action transitions Rejected event back to Pending |
| **Pre-conditions** | Rejected event opened on ClubEventReadOnlyPage |
| **Procedure** | 1. Tap 'Resubmit'. 2. Verify callback / Firestore status. |
| **Test data** | Event status=REJECTED |
| **Expected result** | Resubmit triggered; Firestore status changes to PENDING and rejectionReason is cleared. |
| **Actual result** | Complete-case result not inferred from the partner's unexecuted package. Consult the separate method-level runtime record; backend-dependent parts still require authorised fixtures. |

## UAT-C3-01

Linked requirement: C3. Testing priority: P1.

| Field | Detail |
|---|---|
| **ID** | UAT-C3-01 |
| **Description** | Committee confirms cancellation of approved future event |
| **Pre-conditions** | Approved future event open on ClubEventReadOnlyPage |
| **Procedure** | 1. Tap 'Cancel event'. 2. Verify confirmation dialog 'Cancel this event?'. 3. Tap confirm 'Cancel event'. |
| **Test data** | Approved Event (endTime > now) |
| **Expected result** | Confirmation dialog appears; confirming invokes cancelEvent and updates status to CANCELLED. |
| **Actual result** | Complete-case result not inferred from the partner's unexecuted package. Consult the separate method-level runtime record; backend-dependent parts still require authorised fixtures. |

## UAT-C3-02

Linked requirement: C3. Testing priority: P1.

| Field | Detail |
|---|---|
| **ID** | UAT-C3-02 |
| **Description** | All booked students receive cancellation notification |
| **Pre-conditions** | Approved event with 2 booked students (Student A, Student B) |
| **Procedure** | 1. Committee cancels approved event. 2. Query Firestore notifications collection for Student A and Student B. |
| **Test data** | 2 participations for cancelled event |
| **Expected result** | Both Student A and Student B receive a cancellation notification. [DEFECT DEF-02: EventManager.cancelEvent does not create notifications] |
| **Actual result** | Complete-case result not inferred from the partner's unexecuted package. Consult the separate method-level runtime record; backend-dependent parts still require authorised fixtures. |

## UAT-C8-01

Linked requirement: C8. Testing priority: P1.

| Field | Detail |
|---|---|
| **ID** | UAT-C8-01 |
| **Description** | Committee UI offers no approve action and server refuses status=APPROVED write |
| **Pre-conditions** | Committee logged in viewing own Pending event |
| **Procedure** | 1. Inspect ClubEventReadOnlyPage for any Approve/Reject control. 2. Attempt direct Firestore update status='APPROVED' as committee UID. |
| **Test data** | Pending event owned by club |
| **Expected result** | No Approve button in UI; Firestore Security Rules reject the status update with PERMISSION_DENIED. |
| **Actual result** | Complete-case result not inferred from the partner's unexecuted package. Consult the separate method-level runtime record; backend-dependent parts still require authorised fixtures. |

## UAT-C9-01

Linked requirement: C9. Testing priority: P1.

| Field | Detail |
|---|---|
| **ID** | UAT-C9-01 |
| **Description** | Committee member with active club reaches CommitteeApp Events tab |
| **Pre-conditions** | User has COMMITTEE membership for an active club |
| **Procedure** | 1. Log in (or switch role via View As — see DEF-05). 2. Verify createSession returns clubId and CommitteeApp opens. |
| **Test data** | Active committee test account |
| **Expected result** | Session granted with valid clubId; Committee Events page loads. [Note DEF-05: LoginPage has no direct Committee login option] |
| **Actual result** | Complete-case result not inferred from the partner's unexecuted package. Consult the separate method-level runtime record; backend-dependent parts still require authorised fixtures. |

## UAT-C9-02

Linked requirement: C9. Testing priority: P1.

| Field | Detail |
|---|---|
| **ID** | UAT-C9-02 |
| **Description** | Non-committee or inactive-club user denied committee session |
| **Pre-conditions** | User without COMMITTEE membership or linked to club with isActive=false |
| **Procedure** | 1. Attempt committee session via SessionApi.create(Role.COMMITTEE, ...). |
| **Test data** | Student-only account / Inactive club committee account |
| **Expected result** | Server returns PERMISSION_DENIED ('You are not a committee of any club' or 'This club is not active') and UI shows error. |
| **Actual result** | Complete-case result not inferred from the partner's unexecuted package. Consult the separate method-level runtime record; backend-dependent parts still require authorised fixtures. |

## UAT-C10-01

Linked requirement: C10. Testing priority: P1.

| Field | Detail |
|---|---|
| **ID** | UAT-C10-01 |
| **Description** | Edit pending event keeps status as Pending approval |
| **Pre-conditions** | Pending event opened on ClubEventReadOnlyPage |
| **Procedure** | 1. Verify 'Edit' button is displayed. 2. Edit title and tap 'Save changes'. |
| **Test data** | Pending Event |
| **Expected result** | Edit button visible; saveChanges preserves status=PENDING. |
| **Actual result** | Complete-case result not inferred from the partner's unexecuted package. Consult the separate method-level runtime record; backend-dependent parts still require authorised fixtures. |

## UAT-C10-02

Linked requirement: C10. Testing priority: P1.

| Field | Detail |
|---|---|
| **ID** | UAT-C10-02 |
| **Description** | Approved event hides Edit button and rejects updateEvent transaction |
| **Pre-conditions** | Approved future event opened on ClubEventReadOnlyPage |
| **Procedure** | 1. Open ClubEventReadOnlyPage. 2. Check for 'Edit' and 'Cancel event' buttons. |
| **Test data** | Approved Event (endTime > now) |
| **Expected result** | 'Edit' button does NOT exist; 'Cancel event' button IS displayed; EventRules.canEdit(APPROVED) is false. |
| **Actual result** | Complete-case result not inferred from the partner's unexecuted package. Consult the separate method-level runtime record; backend-dependent parts still require authorised fixtures. |

## UAT-A1-01

Linked requirement: A1. Testing priority: P1.

| Field | Detail |
|---|---|
| **ID** | UAT-A1-01 |
| **Description** | Backend approval exposes event to students and updates club view |
| **Pre-conditions** | Pending event seeded in test Firebase; MDP-approved backend console/admin script |
| **Procedure** | 1. Admin sets status='APPROVED' in test Firestore. 2. Student refreshes Discover. 3. Committee refreshes ClubEventsPage. |
| **Test data** | Pending Event -> status='APPROVED' |
| **Expected result** | Event appears in student Discover and under club's Approved section. |
| **Actual result** | Complete-case result not inferred from the partner's unexecuted package. Consult the separate method-level runtime record; backend-dependent parts still require authorised fixtures. |

## UAT-A1-02

Linked requirement: A1. Testing priority: P1.

| Field | Detail |
|---|---|
| **ID** | UAT-A1-02 |
| **Description** | Backend rejection hides event from students and shows reason to club |
| **Pre-conditions** | Pending event seeded in test Firebase |
| **Procedure** | 1. Admin sets status='REJECTED' and rejectionReason in test Firestore. 2. Student refreshes Discover. 3. Committee opens event. |
| **Test data** | Pending Event -> status='REJECTED', rejectionReason='Overlaps exam week' |
| **Expected result** | Event absent from student Discover; club sees Denied/Rejected with 'Overlaps exam week'. |
| **Actual result** | Complete-case result not inferred from the partner's unexecuted package. Consult the separate method-level runtime record; backend-dependent parts still require authorised fixtures. |

## UAT-A3-01

Linked requirement: A3. Testing priority: P1.

| Field | Detail |
|---|---|
| **ID** | UAT-A3-01 |
| **Description** | Server-side Firestore rule blocks committee approval escalation |
| **Pre-conditions** | Authenticated committee user in test Firebase; Pending event exists |
| **Procedure** | 1. Execute direct Firestore update setting status='APPROVED' on events/{eventId} using committee FirebaseAuth token. |
| **Test data** | Committee UID + Pending eventId |
| **Expected result** | Firestore rejects write with PERMISSION_DENIED; event remains PENDING. |
| **Actual result** | Complete-case result not inferred from the partner's unexecuted package. Consult the separate method-level runtime record; backend-dependent parts still require authorised fixtures. |

## UAT-A3-02

Linked requirement: A3. Testing priority: P1.

| Field | Detail |
|---|---|
| **ID** | UAT-A3-02 |
| **Description** | Self-registration assigns student role with zero committee privileges |
| **Pre-conditions** | New email unregistered in test Firebase |
| **Procedure** | 1. Call AuthManager.signUp. 2. Attempt SessionApi.create(Role.COMMITTEE, null). |
| **Test data** | new.student@test.unm.edu.my |
| **Expected result** | Account created in users/{uid} with no COMMITTEE membership; createSession(COMMITTEE) fails with PERMISSION_DENIED. |
| **Actual result** | Complete-case result not inferred from the partner's unexecuted package. Consult the separate method-level runtime record; backend-dependent parts still require authorised fixtures. |

## UAT-X1-01

Linked requirement: X1. Testing priority: P1.

| Field | Detail |
|---|---|
| **ID** | UAT-X1-01 |
| **Description** | Check-in from unregistered second phone rejected |
| **Pre-conditions** | Student enrolled on Device A; Friend logs in on Device B; check-in QR open |
| **Procedure** | 1. Attempt QR check-in on Device B using Student's account. |
| **Test data** | Device A (enrolled) vs Device B (unregistered) |
| **Expected result** | Check-in rejected because Device B lacks the enrolled account signing key. |
| **Actual result** | Complete-case result not inferred from the partner's unexecuted package. Consult the separate method-level runtime record; backend-dependent parts still require authorised fixtures. |

## UAT-X1-02

Linked requirement: X1. Testing priority: P1.

| Field | Detail |
|---|---|
| **ID** | UAT-X1-02 |
| **Description** | Positive control: enrolled phone check-in accepted |
| **Pre-conditions** | Student enrolled on Device A; check-in QR open; >24h since enrolment |
| **Procedure** | 1. Scan active check-in QR on Device A and pass biometric check. |
| **Test data** | Device A (enrolled) |
| **Expected result** | Check-in signed with Device A key and accepted by backend. |
| **Actual result** | Complete-case result not inferred from the partner's unexecuted package. Consult the separate method-level runtime record; backend-dependent parts still require authorised fixtures. |

