package com.aurora.calculator.presentation

import androidx.compose.ui.test.assertExists
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.aurora.calculator.MainActivity
import org.junit.Rule
import org.junit.Test

class CalculatorLaunchTest {
    @get:Rule val composeRule = createAndroidComposeRule<MainActivity>()

    @Test fun calculatorHomeShowsAURORABrand() {
        composeRule.onNodeWithText("AURORA").assertExists()
        composeRule.onNodeWithText("Beyond Numbers. Beyond Limits.").assertExists()
    }
}
