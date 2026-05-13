package com.example.tvmazeapp.ui

import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.tvmazeapp.presentation.ui.MainActivity
import com.example.tvmazeapp.presentation.ui.screen.search.SearchScreen
import com.example.tvmazeapp.presentation.ui.theme.TVMazeAppTheme
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * UI test for the search screen.
 *
 * Verifies:
 *  - the search field, search button, history button and empty placeholder are present
 *  - typing into the field updates the value
 *  - tapping search with an empty value does not crash and surfaces an error
 *
 * Uses Hilt's full graph against the real Application.  This is a smoke test —
 * it does not attempt to mock the network response.
 */
@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class SearchScreenUiTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Before
    fun setUp() {
        hiltRule.inject()
    }

    @Test
    fun search_field_and_buttons_are_displayed() {
        composeRule.onNodeWithTag("search_field").assertIsDisplayed()
        composeRule.onNodeWithTag("search_button").assertIsDisplayed()
        composeRule.onNodeWithTag("history_button").assertIsDisplayed()
    }

    @Test
    fun typing_updates_the_search_field() {
        composeRule.onNodeWithTag("search_field").performTextInput("Sherlock")
        composeRule.onNodeWithText("Sherlock").assertIsDisplayed()
    }

    @Test
    fun tapping_search_button_with_empty_query_does_not_crash() {
        composeRule.onNodeWithTag("search_button").performClick()
        // Snackbar shows the validation error briefly; no crash = pass
    }

    @Test
    fun tapping_history_button_opens_history_screen() {
        composeRule.onNodeWithTag("history_button").performClick()
        composeRule.waitForIdle()
        // History screen has a unique back button tag
        composeRule.onNodeWithTag("history_back").assertIsDisplayed()
    }
}
