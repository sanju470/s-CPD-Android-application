package com.example.myapplication

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.myapplication.login.authentication.AuthManager
import com.example.myapplication.login.session.SecureSessionStore
import com.example.myapplication.ui.login.LoginPage
import com.example.myapplication.ui.theme.MyApplicationTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * COMP3033 SQA CW2 - Person A: S1 Student login and device enrolment (Rev 3, 10 Dec 2026).
 *
 * Evidence levels:
 *  - S1-02, S1-02b, S1-03: UI component (validation happens before Firebase is called).
 *  - S1-04: UI + live Firebase Auth (needs internet; a failed login changes no data).
 *  - S1-01: UI + live Firebase Auth + session function; needs studentEmail/studentPassword arguments.
 *    Navigation from LoginPage to Discover is done by MainActivity and is not covered here.
 *  - S1-05..S1-07: no device enrolment exists (KeystoreManager only encrypts the stored session id;
 *    functions/index.js registers no device key), so these are skipped as NOT IMPLEMENTED.
 */
@RunWith(AndroidJUnit4::class)
class PersonAAuthenticationUatTest {

    @get:Rule
    val rule = createComposeRule()

    private var loggedInRole: Role? = null

    @Before
    fun setUp() {
        // MainActivity does this at start-up; the login flow needs it to save the session
        SecureSessionStore.init(InstrumentationRegistry.getInstrumentation().targetContext)
    }

    @After
    fun tearDown() {
        if (loggedInRole != null) {
            InstrumentationRegistry.getInstrumentation().runOnMainSync { AuthManager.logOut() }
        }
    }

    private fun showLogin() {
        rule.setContent {
            MyApplicationTheme {
                LoginPage(onLoginSuccess = { role -> loggedInRole = role })
            }
        }
    }

    // Field 0 = Email, field 1 = Password (the only editable fields on the page)
    private fun typeEmail(text: String) = rule.onAllNodes(hasSetTextAction())[0].performTextInput(text)
    private fun typePassword(text: String) = rule.onAllNodes(hasSetTextAction())[1].performTextInput(text)
    private fun tapLogin() = rule.onNodeWithText("Login").performClick()

    private fun waitForText(text: String, timeoutMs: Long = 20_000) {
        rule.waitUntil(timeoutMs) {
            rule.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
        }
    }

    // UAT-S1-01: valid student details log in (live)
    @Test
    fun uat_S1_01_validStudentLogin_succeedsAsStudent() {
        PersonAUatTestHelpers.requireArgs("studentEmail", "studentPassword")
        showLogin()
        typeEmail(PersonAUatTestHelpers.arg("studentEmail")!!)
        typePassword(PersonAUatTestHelpers.arg("studentPassword")!!)
        tapLogin()
        rule.waitUntil(30_000) { loggedInRole != null }
        assertEquals(Role.STUDENT, loggedInRole)
        assertTrue(rule.onAllNodesWithText("Incorrect Email or Password").fetchSemanticsNodes().isEmpty())
    }

    // UAT-S1-02: empty email is rejected and the user stays on the login page
    @Test
    fun uat_S1_02_emptyEmail_showsErrorAndStays() {
        showLogin()
        typePassword("AnyPassword1")
        tapLogin()
        rule.onNodeWithText("Enter your email and password").assertIsDisplayed()
        rule.onNodeWithText("Login").assertIsDisplayed()
        assertNull(loggedInRole)
    }

    // UAT-S1-02b (boundary): an email of only spaces counts as empty
    @Test
    fun uat_S1_02b_blankEmail_showsErrorAndStays() {
        showLogin()
        typeEmail("   ")
        typePassword("AnyPassword1")
        tapLogin()
        rule.onNodeWithText("Enter your email and password").assertIsDisplayed()
        assertNull(loggedInRole)
    }

    // UAT-S1-03: empty password is rejected and the user stays on the login page
    @Test
    fun uat_S1_03_emptyPassword_showsErrorAndStays() {
        showLogin()
        typeEmail("student@nottingham.edu.my")
        tapLogin()
        rule.onNodeWithText("Enter your email and password").assertIsDisplayed()
        rule.onNodeWithText("Login").assertIsDisplayed()
        assertNull(loggedInRole)
    }

    // UAT-S1-04: incorrect details are rejected by Firebase (needs internet)
    @Test
    fun uat_S1_04_incorrectCredentials_showsErrorAndStays() {
        showLogin()
        typeEmail("nobody.sqa.test@nottingham.edu.my")
        typePassword("WrongPass123")
        tapLogin()
        waitForText("Incorrect Email or Password")
        rule.onNodeWithText("Incorrect Email or Password").assertIsDisplayed()
        assertNull(loggedInRole)
    }

    // UAT-S1-05: first login enrols the phone to the account
    @Test
    fun uat_S1_05_firstLogin_enrolsDevice() {
        PersonAUatTestHelpers.notImplemented(
            "no device enrolment: KeystoreManager only encrypts the session id; no device key is sent to functions/index.js"
        )
    }

    // UAT-S1-06: logging in on a new phone asks for confirmation before replacing the old phone
    @Test
    fun uat_S1_06_newPhone_requiresConfirmation() {
        PersonAUatTestHelpers.notImplemented("no device replacement prompt in LoginPage or AuthManager.logIn")
    }

    // UAT-S1-07: a replacement phone cannot record attendance for 24 hours
    @Test
    fun uat_S1_07_replacementPhone_24HourAttendanceLock() {
        PersonAUatTestHelpers.notImplemented("no device enrolment time is stored, and Check In is a Coming Soon page")
    }
}
