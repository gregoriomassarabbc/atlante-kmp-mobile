package com.gregorio.atlante.core.designsystem

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.AccessibilityManager
import androidx.compose.ui.platform.LocalAccessibilityManager
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import com.gregorio.atlante.core.designsystem.tokens.GraphiteTokens
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.verifyToastTimeout(recommendation: Long, expectedTimeout: Long) {
    mainClock.autoAdvance = false
    val state = GraphiteToastState()
    state.show("Saved sample", "Close notice", GraphiteToastTone.Success)
    val manager = object : AccessibilityManager {
        override fun calculateRecommendedTimeoutMillis(
            originalTimeoutMillis: Long,
            containsIcons: Boolean,
            containsText: Boolean,
            containsControls: Boolean,
        ): Long {
            assertEquals(4_000L, originalTimeoutMillis)
            assertTrue(containsIcons && containsText && containsControls)
            return recommendation
        }
    }
    setContent {
        CompositionLocalProvider(LocalAccessibilityManager provides manager) {
            GraphiteToastHost(state, GraphiteTokens.lightColors)
        }
    }
    mainClock.advanceTimeByFrame()
    mainClock.advanceTimeBy(expectedTimeout - 500)
    onNodeWithText("Saved sample").assertExists()
    mainClock.advanceTimeBy(1_000)
    onNodeWithText("Saved sample").assertDoesNotExist()
}
