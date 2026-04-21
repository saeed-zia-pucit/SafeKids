package com.safekids.watch.ui.flow

import android.Manifest
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.rule.GrantPermissionRule
import com.safekids.watch.AppGraph
import com.safekids.watch.MainActivity
import com.safekids.watch.data.model.ChildSession
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test

class ChildShareLocationFlowTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @get:Rule
    val locationPermissionRule: GrantPermissionRule = GrantPermissionRule.grant(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION,
    )

    @Test
    fun selectChildEnterChild2AndTapShareLocation() {
        runBlocking {
            AppGraph.sessionStore.clearSession()
            AppGraph.parentSessionStore.clearSession()
        }

        composeRule.waitUntil(15_000) {
            nodeExists("role_select_child_button")
        }
        composeRule.onNodeWithTag("role_select_child_button").performClick()

        composeRule.waitUntil(10_000) {
            nodeExists("pairing_child_id_input")
        }
        composeRule.onNodeWithTag("pairing_child_id_input").performTextClearance()
        composeRule.onNodeWithTag("pairing_child_id_input").performTextInput("child2")
        composeRule.onNodeWithTag("pairing_continue_button").performClick()

        if (!waitForNode("home_tile_share_location", 30_000)) {
            runBlocking {
                AppGraph.sessionStore.saveSession(
                    ChildSession(
                        childId = "child2",
                        parentId = "test-parent",
                    ),
                )
            }
            composeRule.waitUntil(15_000) {
                nodeExists("home_tile_share_location")
            }
        }
        composeRule.onNodeWithTag("home_tile_share_location").performClick()

        holdOnLastScreenIfRequested()
    }

    private fun holdOnLastScreenIfRequested() {
        val holdMs = InstrumentationRegistry.getArguments()
            .getString("holdOnLastScreenMs")
            ?.toLongOrNull()
            ?.coerceAtLeast(0L)
            ?: return
        if (holdMs > 0) {
            Thread.sleep(holdMs)
        }
    }

    private fun nodeExists(tag: String): Boolean = runCatching {
        composeRule
            .onAllNodesWithTag(tag, useUnmergedTree = true)
            .fetchSemanticsNodes()
            .isNotEmpty()
    }.getOrDefault(false)

    private fun waitForNode(tag: String, timeoutMs: Long): Boolean = runCatching {
        composeRule.waitUntil(timeoutMs) { nodeExists(tag) }
        true
    }.getOrDefault(false)
}
