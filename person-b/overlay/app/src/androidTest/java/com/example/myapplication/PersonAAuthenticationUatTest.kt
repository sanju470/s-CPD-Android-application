package com.example.myapplication

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.isEditable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.myapplication.ui.login.LoginPage
import com.example.myapplication.ui.theme.MyApplicationTheme
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * COMP3033 SQA CW2 — Person A (Batch B: Authentication & Access)
 * Requirements covered: S1 (empty credential validation on LoginPage).
 *
 * Note (RISK-08): LoginPage.kt uses BasicTextField / BasicSecureTextField without testTag modifiers,
 * so editable fields are located in declaration order via isEditable() (0 = Email, 1 = Password).
 * Live Firebase credential tests (UAT-S1-01, UAT-S1-04) require an MDP-approved test Firebase project
 * and are tracked in 05b-execution-manifest.md.
 */
@RunWith(AndroidJUnit4::class)
class PersonAAuthenticationUatTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun uat_S1_02_emptyEmail_showsErrorAndStaysOnLogin() {
        var loginSucceeded = false
        composeTestRule.setContent {
            MyApplicationTheme {
                LoginPage(onLoginSuccess = { loginSucceeded = true })
            }
        }

        // Leave Email (index 0) empty; enter Password (index 1)
        composeTestRule.onAllNodes(isEditable())[1].performTextInput("SomePassword123")
        composeTestRule.onNodeWithText("Login").performClick()

        composeTestRule.onNodeWithText("Enter your email and password").assertIsDisplayed()
        composeTestRule.onNodeWithText("Login").assertIsDisplayed()
        assertFalse("Login must not succeed with empty email", loginSucceeded)
    }

    @Test
    fun uat_S1_03_emptyPassword_showsErrorAndStaysOnLogin() {
        var loginSucceeded = false
        composeTestRule.setContent {
            MyApplicationTheme {
                LoginPage(onLoginSuccess = { loginSucceeded = true })
            }
        }

        // Enter Email (index 0); leave Password (index 1) empty
        composeTestRule.onAllNodes(isEditable())[0].performTextInput("student@test.unm.edu.my")
        composeTestRule.onNodeWithText("Login").performClick()

        composeTestRule.onNodeWithText("Enter your email and password").assertIsDisplayed()
        composeTestRule.onNodeWithText("Login").assertIsDisplayed()
        assertFalse("Login must not succeed with empty password", loginSucceeded)
    }
}
