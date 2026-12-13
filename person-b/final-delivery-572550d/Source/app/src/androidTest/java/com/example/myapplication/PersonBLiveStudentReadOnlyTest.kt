package com.example.myapplication

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.espresso.Espresso
import androidx.test.platform.app.InstrumentationRegistry
import androidx.work.WorkManager
import com.example.myapplication.events.ParticipantsManager
import com.example.myapplication.login.authentication.AuthManager
import com.example.myapplication.login.session.SecureSessionStore
import com.example.myapplication.login.session.SessionApi
import com.example.myapplication.ui.MainApp
import com.example.myapplication.ui.login.LoginPage
import com.example.myapplication.ui.theme.MyApplicationTheme
import com.example.myapplication.ui.user.Profile
import com.google.android.gms.tasks.Task
import com.google.android.gms.tasks.Tasks
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.MemoryCacheSettings
import com.google.firebase.firestore.Source
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import org.junit.*
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.rules.TestName
import org.junit.runners.MethodSorters
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * Opt-in UI/authentication + read-only checks on the MDP-supplied student account.
 * Credentials arrive through an app-private file, never through source/ADB arguments.
 * No booking, attendance, event, user or points writes are performed. Auth sessions
 * are necessarily created and the suite's current session is revoked at cleanup.
 */
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class PersonBLiveStudentReadOnlyTest {
    companion object {
        private const val PRIVATE_FILE = "qa-student-credentials.json"
        private lateinit var email: String
        private lateinit var password: String
        private var enabled = false
        private var loginPrerequisiteAttempted = false
        private var loginPrerequisiteAvailable = false
        private val db get() = FirebaseFirestore.getInstance()

        @JvmStatic @BeforeClass fun loadPrivateRuntimeCredentials() {
            assumeTrue("Supply explicit qaLiveStudent=true and approved credentials via the private runner",
                InstrumentationRegistry.getArguments().getString("qaLiveStudent") == "true")
            assertEquals("Use normal AndroidJUnitRunner for live student tests",
                "androidx.test.runner.AndroidJUnitRunner",
                InstrumentationRegistry.getInstrumentation().javaClass.name)
            assertEquals("Unexpected Firebase project", "group-k-scpd-tracker-7a60f",
                FirebaseApp.getInstance().options.projectId)
            val context = InstrumentationRegistry.getInstrumentation().targetContext
            val privateFile = context.getFileStreamPath(PRIVATE_FILE)
            assertTrue("Approved private credentials were not supplied", privateFile.isFile)
            val data = try { JSONObject(privateFile.readText()) } catch (_: Exception) {
                throw AssertionError("Private credential input is not valid JSON")
            }
            email = data.optString("email")
            password = data.optString("password")
            assertTrue("Private credential input is incomplete", email.isNotBlank() && password.isNotEmpty())
            SecureSessionStore.init(context)
            FirebaseAuth.getInstance().signOut()
            SecureSessionStore.clear()
            db.firestoreSettings = FirebaseFirestoreSettings.Builder()
                .setLocalCacheSettings(MemoryCacheSettings.newBuilder().build()).build()
            assertEquals("firestore.googleapis.com", db.firestoreSettings.host)
            WorkManager.getInstance(context).cancelAllWork().result.get(20, TimeUnit.SECONDS)
            enabled = true
        }

        @JvmStatic @AfterClass fun revokeOnlyThisSessionAndRemovePrivateInput() {
            if (!enabled) return
            val session = SecureSessionStore.load()
            if (session != null) {
                val done = CountDownLatch(1)
                SessionApi.revoke(session) { done.countDown() }
                done.await(20, TimeUnit.SECONDS)
            }
            FirebaseAuth.getInstance().signOut()
            SecureSessionStore.clear()
            InstrumentationRegistry.getInstrumentation().targetContext
                .getFileStreamPath(PRIVATE_FILE).delete()
            email = ""; password = ""
        }
    }

    @get:Rule val compose = createComposeRule()
    @get:Rule val name = TestName()
    private fun <T> await(task: Task<T>): T = Tasks.await(task, 35, TimeUnit.SECONDS)
    private fun uid(): String = FirebaseAuth.getInstance().currentUser?.uid
        ?: throw AssertionError("Student session is not authenticated")

    @Before fun ensureLoginForIndependentReadChecks() {
        if (!name.methodName.startsWith("student01_") && loginPrerequisiteAttempted && !loginPrerequisiteAvailable) {
            assumeTrue("BLOCKED: initial supplied-account login failed; dependent live checks were not retried", false)
        }
        if (name.methodName.startsWith("student01_") || FirebaseAuth.getInstance().currentUser != null) return
        val done = CountDownLatch(1)
        var ok = false
        AuthManager.logIn(Role.STUDENT, email, password) { success, _ -> ok=success; done.countDown() }
        assertTrue("Student authentication callback timed out", done.await(75, TimeUnit.SECONDS))
        assertTrue("Approved student authentication failed; inspect account/network separately", ok)
    }

    // LIVE-PB-LOGIN-01: actual LoginPage -> AuthManager -> Firebase Auth + createSession.
    @Test fun student01_loginUi_createsStudentSession() {
        loginPrerequisiteAttempted = true
        var role: Role? = null
        compose.setContent { MyApplicationTheme { LoginPage(onLoginSuccess = { role=it }) } }
        compose.onAllNodes(hasSetTextAction())[0].performClick().performTextInput(email)
        compose.onAllNodes(hasSetTextAction())[1].performClick().performTextInput(password)
        Espresso.closeSoftKeyboard()
        compose.onNodeWithText("Login", useUnmergedTree = true).performScrollTo().performClick()
        compose.waitUntil(90_000) {
            role != null || compose.onAllNodesWithText("Incorrect Email or Password").fetchSemanticsNodes().isNotEmpty()
        }
        assertEquals("Live student LoginPage did not return the Student role", Role.STUDENT, role)
        assertNotNull("Firebase user missing after login", FirebaseAuth.getInstance().currentUser)
        assertNotNull("Server session was not saved", SecureSessionStore.load())
        assertEquals(Role.STUDENT, SecureSessionStore.loadRole())
        loginPrerequisiteAvailable = true
    }

    // LIVE-PB-PROFILE-01: server read of this UID only; no profile modifications.
    @Test fun student02_ownProfile_isReadableFromServer() {
        val profile = await(db.collection("users").document(uid()).get(Source.SERVER))
        assertTrue("The approved account has no readable user document", profile.exists())
        assertTrue("Own profile response does not match the authenticated UID", profile.id == uid())
        assertTrue("Own profile has no display name", !profile.getString("name").isNullOrBlank())
    }

    // LIVE-PB-PROFILE-02: renderer consistency; does NOT establish award calculation.
    @Test fun student03_profileUi_matchesPersistedPointsAndEventTotals() {
        val profile = await(db.collection("users").document(uid()).get(Source.SERVER))
        assertTrue("Own profile is unavailable", profile.exists())
        val points = profile.getLong("scpd_points") ?: 0L
        val total = profile.getLong("total_events") ?: 0L
        compose.setContent { MyApplicationTheme { Profile(role = Role.STUDENT) } }
        compose.waitUntil(40_000) {
            compose.onAllNodesWithText("Total Scpd Points:", substring=true).fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Total Scpd Points: $points").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Total Events Joined: $total").performScrollTo().assertIsDisplayed()
    }

    // LIVE-PB-HISTORY-01: successful scoped read; empty data is NOT an attendance pass.
    @Test fun student04_participantReader_matchesServerScopedRecordCount() {
        val user = uid()
        val server = await(db.collection("participants").whereEqualTo("uid",user).get(Source.SERVER))
        val production = runBlocking { withTimeout(35_000) { ParticipantsManager.getSignUps(user) } }
        assertEquals("Production reader count differs from the server query", server.size(), production.size)
        assertTrue("Reader returned another user's record", production.all { it.uid == user })
        val observations = JSONObject().put("ownParticipantRecordCount",server.size())
            .put("hasCompletedAttendanceFixture",server.documents.any {
                it.getBoolean("attended")==true && it.getTimestamp("checkOut")!=null
            })
        InstrumentationRegistry.getInstrumentation().targetContext
            .getFileStreamPath("qa-student-fixture-observations.json").writeText(observations.toString())
    }

    // LIVE-PB-SCAN-01: signed-in entry check; retain the failure while scanner is absent.
    @Test fun student05_authenticatedScan_doesNotStopAtComingSoon() {
        compose.setContent { MyApplicationTheme { MainApp(role=Role.STUDENT) } }
        compose.onNodeWithContentDescription("Scan QR").performClick()
        compose.onAllNodesWithText("coming soon",substring=true,ignoreCase=true).assertCountEquals(0)
    }
}
