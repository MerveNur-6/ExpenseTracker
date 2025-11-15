package com.example.expensetracker

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MainAppTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    // Automated UI test: checks that clicking "Author" shows your snackbar
    @Test
    fun authorMenuShowsSnackbar() {
        // 1. open the overflow menu in the TopAppBar
        composeTestRule
            .onNodeWithContentDescription("More menu")
            .performClick()

        // 2. click "Author"
        composeTestRule
            .onNodeWithText("Author")
            .performClick()

        // 3. assert snackbar text with your name/group
        composeTestRule
            .onNodeWithText("Merve Nur Tosun — Group Mkdfu-22")
            .assertExists()
    }

    // Navigation test: open Stats and verify Stats screen is shown
    @Test
    fun navigateToStatsScreen() {
        // 1. open menu
        composeTestRule
            .onNodeWithContentDescription("More menu")
            .performClick()

        // 2. tap Stats
        composeTestRule
            .onNodeWithText("Stats")
            .performClick()

        // 3. verify the Stats screen top bar is visible
        composeTestRule
            .onNodeWithText("Stats")
            .assertExists()
    }
}
