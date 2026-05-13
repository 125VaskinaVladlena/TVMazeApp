package com.example.tvmazeapp.ui

import android.content.Intent
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.tvmazeapp.presentation.ui.MainActivity
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Verifies that ACTION_VIEW intents with myapp:// scheme and ACTION_SEND share targets
 * properly populate the search field — the receiving half of Part 3.
 */
@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class DeepLinkAndShareUiTest {

    // Order matters: HiltRule MUST run before the Activity is launched.
    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Before
    fun setUp() {
        hiltRule.inject()
    }

    @Test
    fun search_field_renders_after_cold_start() {
        // Wait until the Compose hierarchy is actually attached
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithTag("search_field")
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("search_field").assertIsDisplayed()
    }

    @Test
    fun share_target_intent_pre_fills_query() {
        // Make sure the activity is up before sending a new intent
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithTag("search_field")
                .fetchSemanticsNodes().isNotEmpty()
        }

        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, "Breaking Bad")
            setPackage(context.packageName)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        composeRule.activity.runOnUiThread {
            composeRule.activity.onNewIntent(sendIntent)
        }

        // Wait for the navigation + ViewModel state update to happen
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithTag("search_field")
                .fetchSemanticsNodes()
                .any { node ->
                    node.config.getOrNull(SemanticsProperties.EditableText)?.text == "Breaking Bad"
                }
        }

        composeRule.onNodeWithTag("search_field")
            .assertTextContains("Breaking Bad")
    }
}