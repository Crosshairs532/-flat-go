package com.rentnear.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import org.junit.Rule
import org.junit.Test

class ComposeAuthVerification {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun createAccountSignInAndOpenModuleOneProfile() {
        val email = "compose-${System.currentTimeMillis()}@example.com"
        val password = "DemoPassword7546"
        await("Welcome Back")
        compose.onNodeWithText("New to RentNear? Sign Up").performClick()
        setField(0, "Demo Test Account")
        setField(1, email)
        setField(2, password)
        setField(3, "WrongPassword")
        button("Create Account").performClick()
        await("Passwords do not match.")
        setField(3, password)
        button("Create Account").performClick()
        await("Account created. Sign in to continue.")
        setField(1, password)
        button("Sign In").performClick()
        await("Property Discovery")
        compose.onNodeWithContentDescription("Open profile").performClick()
        await("RentNear Demo User")
        compose.onNodeWithText("demo@example.com").assertIsDisplayed()
        compose.onNodeWithContentDescription("Back").performClick()
        await("Property Discovery")
    }

    private fun setField(index: Int, text: String) {
        compose.onAllNodes(hasSetTextAction())[index].performTextReplacement(text)
    }

    private fun button(text: String) = compose.onNode(hasText(text) and isEnabled() and androidx.compose.ui.test.hasClickAction())

    private fun await(text: String) {
        compose.waitUntil(timeoutMillis = 30_000) {
            compose.onAllNodes(hasText(text)).fetchSemanticsNodes().isNotEmpty()
        }
    }
}
