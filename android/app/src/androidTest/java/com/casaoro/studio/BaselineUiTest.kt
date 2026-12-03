package com.casaoro.studio

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import org.junit.Rule
import org.junit.Test

class BaselineUiTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun bootstrapScreenShowsBrandTagline() {
        composeTestRule.setContent {
            StudioBootstrapScreen()
        }
        composeTestRule.onNodeWithText("Design it. See it. Talk to us.").assertIsDisplayed()
    }
}
