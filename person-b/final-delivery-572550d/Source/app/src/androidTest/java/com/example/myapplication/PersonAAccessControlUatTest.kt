package com.example.myapplication

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.myapplication.events.properties.Event
import com.example.myapplication.events.properties.EventStatus
import com.example.myapplication.login.authentication.AuthManager
import com.example.myapplication.login.session.SecureSessionStore
import com.example.myapplication.ui.events.club.ClubEventReadOnlyPage
import com.example.myapplication.ui.events.student.DiscoverPage
import com.example.myapplication.ui.theme.MyApplicationTheme
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * COMP3033 SQA CW2 - Person A: C8 self-approval, C9 committee login, A1 admin approval visibility,
 * A3 role restriction (Rev 3, 10 Dec 2026).
 *
 * Evidence levels:
 *  - C8-01, A1-01, A1-02: UI component with fake events. For A1 the admin's console change is represented
 *    by the event's status in the fixture; the console step itself is not executed.
 *  - C9-01, C9-02, A3-02: live calls to Firebase Auth and the createSession function (no UI: the login
 *    screen has no committee option; committee access is the server check behind AuthManager.logIn(COMMITTEE)).
 *    They need committee / student test accounts passed as instrumentation arguments.
 *  - C8-02, A3-01: server-side write refusal. No Firestore security rules are in the repository, and a live
 *    write test on the shared project needs an MDP-approved test event: BLOCKED.
 */
@RunWith(AndroidJUnit4::class)
class PersonAAccessControlUatTest {

    @get:Rule
    val rule = createComposeRule()

    private var signedIn = false

    @Before
    fun setUp() {
        SecureSessionStore.init(InstrumentationRegistry.getInstrumentation().targetContext)
    }

    @After
    fun tearDown() {
        if (signedIn) {
            InstrumentationRegistry.getInstrumentation().runOnMainSync { AuthManager.logOut() }
        }
    }

    private fun exists(text: String) =
        rule.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()

    private fun showClubEvent(event: Event) {
        rule.setContent {
            MyApplicationTheme {
                ClubEventReadOnlyPage(
                    event = event,
                    posters = emptyList(),
                    files = emptyList(),
                    club = PersonAUatTestHelpers.sampleClubs["club_css"],
                    actualParticipants = 0
                )
            }
        }
    }

    // ---------- C8: committee cannot approve its own event ----------

    // UAT-C8-01: the committee's view of its pending event has no approve or reject action
    @Test
    fun uat_C8_01_committeeView_hasNoApproveOrRejectAction() {
        showClubEvent(PersonAUatTestHelpers.futureEvent(id = "p1", title = "Pending Hackathon", status = EventStatus.PENDING))
        rule.onNodeWithText("Pending approval").assertIsDisplayed()
        assertFalse("No Approve control", exists("Approve"))
        assertFalse("No Reject control", exists("Reject"))
        assertFalse("No Deny control", exists("Deny"))
    }

    // UAT-C8-02: the server refuses a committee account changing an event's approval status
    @Test
    fun uat_C8_02_serverRefusesCommitteeStatusChange() {
        PersonAUatTestHelpers.blocked(
            "no firestore.rules in the repository (firebase.json lists functions and storage only); " +
                "a live write test needs an MDP-approved test event on the shared project"
        )
    }

    // ---------- C9: committee login ----------

    // UAT-C9-01: a committee member of an active club gets a committee session for their club
    @Test
    fun uat_C9_01_committeeLogin_activeClub_getsClubSession() {
        PersonAUatTestHelpers.requireArgs("committeeEmail", "committeePassword")
        val (success, message) = PersonAUatTestHelpers.awaitResult { done ->
            AuthManager.logIn(
                Role.COMMITTEE,
                PersonAUatTestHelpers.arg("committeeEmail")!!,
                PersonAUatTestHelpers.arg("committeePassword")!!,
                done
            )
        }
        signedIn = success
        assertTrue("Committee login failed: $message", success)
        assertNotNull("Session must carry the club id", AuthManager.currentClubId())
    }

    // UAT-C9-02: an account that is not committee of any club is refused a committee session
    @Test
    fun uat_C9_02_nonCommitteeAccount_isRefused() {
        PersonAUatTestHelpers.requireArgs("studentEmail", "studentPassword")
        val (success, message) = PersonAUatTestHelpers.awaitResult { done ->
            AuthManager.logIn(
                Role.COMMITTEE,
                PersonAUatTestHelpers.arg("studentEmail")!!,
                PersonAUatTestHelpers.arg("studentPassword")!!,
                done
            )
        }
        signedIn = success
        assertFalse("A non-committee account must not get a committee session", success)
        assertTrue(
            "Expected the server's refusal message, got: $message",
            message != null && message.contains("not a committee", ignoreCase = true)
        )
    }

    // ---------- A1: admin approval and rejection (backend console) ----------

    // UAT-A1-01: once the admin sets Approved, students see the event and the committee sees "Approved"
    @Test
    fun uat_A1_01_approvedEvent_visibleToStudentsAndApprovedToCommittee() {
        val now = System.currentTimeMillis()
        val approved = PersonAUatTestHelpers.futureEvent(id = "a1", title = "Approved Robotics", status = EventStatus.APPROVED, now = now)
        var showStudentView by mutableStateOf(true)
        rule.setContent {
            MyApplicationTheme {
                if (showStudentView) {
                    DiscoverPage(events = listOf(approved), clubs = PersonAUatTestHelpers.sampleClubs, posters = emptyMap(), now = now)
                } else {
                    ClubEventReadOnlyPage(
                        event = approved, posters = emptyList(), files = emptyList(),
                        club = PersonAUatTestHelpers.sampleClubs["club_css"], actualParticipants = 0
                    )
                }
            }
        }
        assertTrue("Student Discover lists the approved event", exists("Approved Robotics"))

        rule.runOnIdle { showStudentView = false }
        rule.onNodeWithText("Approved").assertIsDisplayed()
    }

    // UAT-A1-02: once the admin sets Rejected with a reason, students never see it and the committee sees the reason
    @Test
    fun uat_A1_02_rejectedEvent_hiddenFromStudentsAndReasonShownToCommittee() {
        val now = System.currentTimeMillis()
        val rejected = PersonAUatTestHelpers.futureEvent(
            id = "r1", title = "Rejected Gala", status = EventStatus.REJECTED,
            rejectionReason = "Not eligible for s-CPD points", now = now
        )
        var showStudentView by mutableStateOf(true)
        rule.setContent {
            MyApplicationTheme {
                if (showStudentView) {
                    DiscoverPage(events = listOf(rejected), clubs = PersonAUatTestHelpers.sampleClubs, posters = emptyMap(), now = now)
                } else {
                    ClubEventReadOnlyPage(
                        event = rejected, posters = emptyList(), files = emptyList(),
                        club = PersonAUatTestHelpers.sampleClubs["club_css"], actualParticipants = 0
                    )
                }
            }
        }
        rule.onNodeWithText("Rejected Gala").assertDoesNotExist()

        rule.runOnIdle { showStudentView = false }
        rule.onNodeWithText("Denied").assertIsDisplayed()
        rule.onNodeWithText("Not eligible for s-CPD points").performScrollTo().assertIsDisplayed()
    }

    // ---------- A3: role restriction ----------

    // UAT-A3-01: the server refuses a committee account changing approval status
    @Test
    fun uat_A3_01_serverRefusesApprovalEscalation() {
        PersonAUatTestHelpers.blocked(
            "same dependency as C8-02: no Firestore rules in the repository and no approved test event for a write test"
        )
    }

    // UAT-A3-02: an ordinary (student-only) account cannot obtain a committee role
    // The app has no public sign-up screen (accounts are created by admin in AddUser), so the check is that a
    // student-only account is refused a COMMITTEE session by the server.
    @Test
    fun uat_A3_02_studentAccount_cannotObtainCommitteeRole() {
        PersonAUatTestHelpers.requireArgs("studentEmail", "studentPassword")
        val (success, message) = PersonAUatTestHelpers.awaitResult { done ->
            AuthManager.logIn(
                Role.COMMITTEE,
                PersonAUatTestHelpers.arg("studentEmail")!!,
                PersonAUatTestHelpers.arg("studentPassword")!!,
                done
            )
        }
        signedIn = success
        assertFalse("Student-only account obtained a committee session: $message", success)
        assertTrue(
            "Expected the server's committee refusal, got: $message",
            message != null && message.contains("not a committee", ignoreCase = true)
        )
    }
}
