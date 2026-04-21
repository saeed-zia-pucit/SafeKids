package com.safekids.watch.ui.role

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class RoleSelectScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun roleButtons_areVisibleAndTriggerCallbacks() {
        var childClicks = 0
        var parentClicks = 0

        composeTestRule.setContent {
            RoleSelectScreen(
                onChooseChild = { childClicks++ },
                onChooseParent = { parentClicks++ },
            )
        }

        composeTestRule.onNodeWithTag("role_select_child_button").performClick()
        composeTestRule.onNodeWithTag("role_select_parent_button").performClick()

        assertEquals(1, childClicks)
        assertEquals(1, parentClicks)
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
}
