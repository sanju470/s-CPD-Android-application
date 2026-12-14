package com.example.myapplication

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import androidx.work.WorkManager
import com.example.myapplication.events.properties.Event
import com.example.myapplication.events.properties.EventStatus
import com.example.myapplication.login.authentication.AuthManager
import com.example.myapplication.login.session.SecureSessionStore
import com.example.myapplication.login.session.SessionApi
import com.example.myapplication.ui.MainApp
import com.example.myapplication.ui.club.committee.ClubStatisticsPageFirebase
import com.example.myapplication.ui.events.club.ApprovedEventFooter
import com.example.myapplication.ui.events.club.EventPeoplePageFirebase
import com.example.myapplication.ui.events.club.EventStatisticsPageFirebase
import com.example.myapplication.ui.login.LoginPage
import com.example.myapplication.ui.theme.MyApplicationTheme
import com.example.myapplication.ui.user.Profile
import com.google.android.gms.tasks.Tasks
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import com.google.firebase.functions.FirebaseFunctions
import org.json.JSONObject
import org.junit.*
import org.junit.Assert.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/** Real Auth SDK + pinned session functions + local Firestore + connected screens.
 * Only disposable fixtures; no mocked authentication/session/save callback.
 * Emulator allow-all rules do not establish deployed Firestore authorization.
 */
class PersonBFullLocalFirebaseTest {
    companion object {
        private lateinit var fixture: JSONObject
        private const val INPUT = "qa-full-local.json"
        private val db get() = FirebaseFirestore.getInstance()
        private val functions get() = FirebaseFunctions.getInstance("us-central1")
        @JvmStatic @BeforeClass fun guardLocalEnvironment() {
            val instrumentation = InstrumentationRegistry.getInstrumentation()
            assertTrue("Use the full local runner", instrumentation is FullLocalFirebaseTestRunner)
            assertEquals("demo-sqa-full", FirebaseApp.getInstance().options.projectId)
            assertEquals("127.0.0.1:8085", db.firestoreSettings.host)
            assertFalse(db.firestoreSettings.isSslEnabled)
            val context = instrumentation.targetContext
            fixture = JSONObject(context.getFileStreamPath(INPUT).readText())
            SecureSessionStore.init(context)
            WorkManager.getInstance(context).cancelAllWork().result.get(20, TimeUnit.SECONDS)
        }
        @JvmStatic @AfterClass fun removePrivateInput() {
            InstrumentationRegistry.getInstrumentation().targetContext.getFileStreamPath(INPUT).delete()
        }
    }
    @get:Rule val compose = createComposeRule()

    @Before fun startSignedOut() { FirebaseAuth.getInstance().signOut(); SecureSessionStore.clear() }
    @After fun endOnlyLocalSession() {
        SecureSessionStore.load()?.let { id ->
            val done = CountDownLatch(1); SessionApi.revoke(id) { done.countDown() }; done.await(15, TimeUnit.SECONDS)
        }
        FirebaseAuth.getInstance().signOut(); SecureSessionStore.clear()
    }
    private fun login(alias: String, role: Role): Pair<Boolean,String?> {
        val user=fixture.getJSONObject(alias); val done=CountDownLatch(1)
        var answer: Pair<Boolean,String?> = Pair(false,null)
        AuthManager.logIn(role,user.getString("email"),user.getString("password")) { ok,message -> answer=Pair(ok,message);done.countDown() }
        assertTrue("Local authentication callback timed out",done.await(45,TimeUnit.SECONDS))
        return answer
    }
    private fun requireLogin(alias: String,role: Role) {
        val answer=login(alias,role);assertTrue("Local auth/session prerequisite failed: ${answer.second}",answer.first)
        assertEquals(fixture.getJSONObject(alias).getString("uid"),FirebaseAuth.getInstance().currentUser?.uid)
        assertEquals(role,SecureSessionStore.loadRole());assertNotNull(SecureSessionStore.load())
    }
    private fun event(id: String): Event {
        val doc=Tasks.await(db.collection("events").document(id).get(Source.SERVER),20,TimeUnit.SECONDS)
        assertTrue("Missing local event fixture",doc.exists())
        return Event(id=id,clubId=doc.getString("clubId")!!,title=doc.getString("title")!!,
            startTime=doc.getLong("startTime")!!,endTime=doc.getLong("endTime")!!,
            views=(doc.getLong("views")?:0).toInt(),targetParticipants=(doc.getLong("targetParticipants")?:0).toInt(),
            capacity=(doc.getLong("capacity")?:0).toInt(),bookedCount=(doc.getLong("bookedCount")?:0).toInt(),status=EventStatus.APPROVED)
    }
    private fun stat(label: String,value: String) {
        compose.onAllNodesWithText(label)[0].performScrollTo().assertIsDisplayed()
        assertTrue("Expected $label=$value",compose.onAllNodes(hasText(value) and hasAnySibling(hasText(label))).fetchSemanticsNodes().isNotEmpty())
    }

    // FULL-PB-AUTH-01: actual LoginPage -> Auth SDK -> real local createSession -> session store.
    @Test fun studentLoginUi_createsLocalServerSession() {
        val user=fixture.getJSONObject("student");var role:Role?=null
        compose.setContent { MyApplicationTheme { LoginPage(onLoginSuccess={role=it}) } }
        compose.onAllNodes(hasSetTextAction())[0].performClick().performTextInput(user.getString("email"))
        compose.onAllNodes(hasSetTextAction())[1].performClick().performTextInput(user.getString("password"))
        compose.onNodeWithText("Login",useUnmergedTree=true).performScrollTo().performClick()
        compose.waitUntil(45_000) { role!=null || compose.onAllNodesWithText("Incorrect Email or Password").fetchSemanticsNodes().isNotEmpty() }
        assertEquals("Local LoginPage must produce Student",Role.STUDENT,role)
        assertEquals(user.getString("uid"),FirebaseAuth.getInstance().currentUser?.uid)
        assertNotNull(SecureSessionStore.load())
    }
    // FULL-PB-AUTH-02: seeded student-only role is denied by unmodified server membership code.
    @Test fun studentOnlyAccount_isDeniedCommitteeSession() {
        val answer=login("student",Role.COMMITTEE)
        assertFalse("Student-only account unexpectedly got committee session",answer.first)
        assertTrue("Expected committee refusal, not arbitrary login failure",answer.second?.contains("not a committee",true)==true)
        assertNull(SecureSessionStore.load())
    }
    // FULL-PB-AUTH-03: real committee lookup against seeded active club.
    @Test fun committeeAccount_receivesActiveClubSession() {
        requireLogin("committee",Role.COMMITTEE);assertTrue("Expected an active authorised club",SecureSessionStore.loadClubId() in setOf("qa-full-club","qa-period-club"))
    }
    // FULL-PB-AUTH-04: inactive-club fixture isolates the actual server refusal.
    @Test fun inactiveClubAccount_isRefused() {
        val answer=login("inactive",Role.COMMITTEE);assertFalse(answer.first)
        assertTrue("Expected active-club refusal",answer.second?.contains("active",true)==true)
    }
    // FULL-PB-PROFILE-01: seeded persisted totals, not an attendance-award calculation.
    @Test fun authenticatedProfile_rendersLocalStoredTotals() {
        requireLogin("student",Role.STUDENT)
        compose.setContent { MyApplicationTheme { Profile(role=Role.STUDENT) } }
        compose.waitUntil(25_000) { compose.onAllNodesWithText("Total Scpd Points:",substring=true).fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithText("Total Scpd Points: 10").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Total Events Joined: 1").performScrollTo().assertIsDisplayed()
    }
    // FULL-PB-SCAN-01: keep a real failure when the signed-in route is still a placeholder.
    @Test fun authenticatedStudent_scanEntryIsImplemented() {
        requireLogin("student",Role.STUDENT)
        compose.setContent { MyApplicationTheme { MainApp(role=Role.STUDENT) } }
        compose.onNodeWithContentDescription("Scan QR").performClick()
        compose.onAllNodesWithText("coming soon",substring=true,ignoreCase=true).assertCountEquals(0)
    }
    // FULL-PB-COMMITTEE-01: valid local committee context, production approved-event container.
    @Test fun authenticatedCommittee_attendanceEntryIsImplemented() {
        requireLogin("committee",Role.COMMITTEE);val selected=event("qa-full-event")
        compose.setContent { MyApplicationTheme { ApprovedEventFooter(selected,"qa-full-club") } }
        compose.onNodeWithContentDescription("Attendance").performClick()
        compose.onAllNodesWithText("coming soon",substring=true,ignoreCase=true).assertCountEquals(0)
    }
    // FULL-PB-C7-01: authenticated local fixture -> real editor/parser/transaction -> server re-read.
    @Test fun committeeCompletesForgottenCheckout_onConnectedScreen() {
        requireLogin("committee",Role.COMMITTEE);val selected=event("qa-forgotten-event")
        val ref=db.collection("participants").document("qa-forgotten-event_qa-full-student")
        Tasks.await(ref.update("checkOut",com.google.firebase.firestore.FieldValue.delete()),20,TimeUnit.SECONDS)
        val start=Tasks.await(ref.get(Source.SERVER),20,TimeUnit.SECONDS).getTimestamp("checkIn")!!.toDate().time
        val format=SimpleDateFormat("yyyy-MM-dd HH:mm",Locale.US);val entered=format.format(Date(start+25*60_000L))
        val expected=format.parse(entered)!!.time
        compose.setContent { MyApplicationTheme { EventPeoplePageFirebase(selected,"qa-full-club") } }
        compose.waitUntil(25_000) { compose.onAllNodesWithText("Participants (1)").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithText("Participants (1)").performClick();compose.onNodeWithText("Edit").performClick()
        compose.onNode(hasSetTextAction() and hasText("Check out")).performTextReplacement(entered)
        compose.onNodeWithText("Save").performClick()
        compose.waitUntil(25_000) { compose.onAllNodesWithText("Save").fetchSemanticsNodes().isEmpty() }
        val saved=Tasks.await(ref.get(Source.SERVER),20,TimeUnit.SECONDS)
        assertEquals("Connected checkout did not persist",expected,saved.getTimestamp("checkOut")!!.toDate().time)
        assertTrue(saved.getBoolean("attended")==true)
    }
    // FULL-PB-O3-01: authenticated wrapper loads a controlled server event/participant fixture.
    @Test fun eventStatistics_loadsServerFixtureAfterCommitteeLogin() {
        requireLogin("committee",Role.COMMITTEE);val selected=event("qa-full-event")
        compose.setContent { MyApplicationTheme { EventStatisticsPageFirebase(selected) } }
        compose.waitUntil(25_000) { compose.onAllNodes(hasText("3") and hasAnySibling(hasText("Number of Participants"))).fetchSemanticsNodes().isNotEmpty() }
        stat("Views","12");stat("Number of Sign Ups","5");stat("Number of Participants","3")
    }
    // FULL-PB-O3-02: genuine local authenticated aggregate wrapper, including the missing year count.
    @Test fun clubStatistics_loadsMonthAndYearCountsFromServer() {
        requireLogin("committee",Role.COMMITTEE)
        val done=CountDownLatch(1);var switched=false
        AuthManager.switchRole(Role.COMMITTEE,"qa-period-club") { ok,_ -> switched=ok;done.countDown() }
        assertTrue(done.await(25,TimeUnit.SECONDS));assertTrue(switched)
        compose.setContent { MyApplicationTheme { ClubStatisticsPageFirebase("qa-period-club") } }
        compose.waitUntil(25_000) { compose.onAllNodes(hasText("3") and hasAnySibling(hasText("Total events"))).fetchSemanticsNodes().isNotEmpty() }
        stat("Total events","3");stat("Total Events","1")
        assertEquals("O3 needs distinct month and year event counts",2,compose.onAllNodesWithText("Total Events").fetchSemanticsNodes().size)
    }
    // FULL-PB-SESSION-01: server session validity and access token, no token values published.
    @Test fun localSession_validatesAndIssuesAccessToken() {
        requireLogin("student",Role.STUDENT);val id=SecureSessionStore.load()!!
        val valid=Tasks.await(functions.getHttpsCallable("validateSession").call(mapOf("sessionId" to id)),20,TimeUnit.SECONDS).data as Map<*,*>
        assertEquals("STUDENT",valid["role"])
        val token=Tasks.await(functions.getHttpsCallable("getAccessToken").call(mapOf("sessionId" to id)),20,TimeUnit.SECONDS).data as Map<*,*>
        assertTrue("Access token missing",(token["accessToken"] as? String)?.isNotBlank()==true)
    }
    // FULL-PB-SESSION-02: real revoke endpoint prevents subsequent validation.
    @Test fun revokedLocalSession_isRejected() {
        requireLogin("student",Role.STUDENT);val id=SecureSessionStore.load()!!
        Tasks.await(functions.getHttpsCallable("revokeSession").call(mapOf("sessionId" to id)),20,TimeUnit.SECONDS)
        var denied=false
        try { Tasks.await(functions.getHttpsCallable("validateSession").call(mapOf("sessionId" to id)),20,TimeUnit.SECONDS) }
        catch(e:java.util.concurrent.ExecutionException) {
            denied=(e.cause as? com.google.firebase.functions.FirebaseFunctionsException)?.code==com.google.firebase.functions.FirebaseFunctionsException.Code.PERMISSION_DENIED
        }
        assertTrue("Revoked session was not denied",denied)
    }
}
