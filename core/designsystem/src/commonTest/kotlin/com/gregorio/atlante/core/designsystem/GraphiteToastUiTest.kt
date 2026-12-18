package com.gregorio.atlante.core.designsystem

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.*
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.gregorio.atlante.core.designsystem.tokens.GraphiteTokens
import kotlin.test.Test
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class GraphiteToastUiTest {
    @Test
    fun success_expires_four_seconds_after_appearance() = runComposeUiTest {
        mainClock.autoAdvance = false
        val state = GraphiteToastState()
        state.show("Saved sample", "Close notice", GraphiteToastTone.Success)
        setContent { GraphiteToastHost(state, GraphiteTokens.lightColors) }
        mainClock.advanceTimeByFrame()
        mainClock.advanceTimeBy(3_500)
        onNodeWithText("Saved sample").assertExists()
        mainClock.advanceTimeBy(1_000)
        onNodeWithText("Saved sample").assertDoesNotExist()
        onNodeWithContentDescription("Close notice").assertDoesNotExist()
    }

    @Test
    fun identical_replacement_restarts_time_and_ignores_stale_dismissals() = runComposeUiTest {
        mainClock.autoAdvance = false
        val state = GraphiteToastState()
        state.show("Saved sample", "Close notice", GraphiteToastTone.Success)
        setContent { GraphiteToastHost(state, GraphiteTokens.lightColors) }
        mainClock.advanceTimeByFrame()
        val previousToast = state.currentToast!!
        mainClock.advanceTimeBy(2_000)
        runOnIdle { state.show("Saved sample", "Close notice", GraphiteToastTone.Success) }
        mainClock.advanceTimeByFrame()
        runOnIdle { state.dismiss(previousToast) }
        mainClock.advanceTimeBy(2_500)
        onAllNodesWithText("Saved sample").assertCountEquals(1)
        mainClock.advanceTimeBy(2_000)
        onNodeWithText("Saved sample").assertDoesNotExist()
    }

    @Test
    fun replacement_cancels_old_expiry_and_errors_persist_until_closed() = runComposeUiTest {
        mainClock.autoAdvance = false
        val state = GraphiteToastState()
        state.show("Saved sample", "Close notice", GraphiteToastTone.Success)
        setContent { GraphiteToastHost(state, GraphiteTokens.lightColors) }
        mainClock.advanceTimeByFrame()
        mainClock.advanceTimeBy(2_000)
        runOnIdle { state.show("Caller supplied error", "Close notice", GraphiteToastTone.Error) }
        mainClock.advanceTimeByFrame()
        onNodeWithText("Saved sample").assertDoesNotExist()
        mainClock.advanceTimeBy(60_000)
        onNodeWithText("Caller supplied error").assertExists()
        onNodeWithContentDescription("Close notice").performClick()
        mainClock.advanceTimeByFrame()
        onNodeWithText("Caller supplied error").assertDoesNotExist()
        runOnIdle { state.show("Caller supplied error", "Close notice", GraphiteToastTone.Error) }
        mainClock.advanceTimeByFrame()
        runOnIdle { state.show("Saved sample", "Close notice", GraphiteToastTone.Success) }
        mainClock.advanceTimeByFrame()
        onNodeWithText("Caller supplied error").assertDoesNotExist()
        onAllNodesWithText("Saved sample").assertCountEquals(1)
        mainClock.advanceTimeBy(4_500)
        onNodeWithText("Saved sample").assertDoesNotExist()
    }

    @Test
    fun close_paint_targets_and_layout_follow_the_approved_mobile_mapping() = runComposeUiTest {
        val dark = mutableStateOf(false)
        val state = GraphiteToastState()
        state.show("Caller supplied error", "Close notice", GraphiteToastTone.Error)
        var target = 0f
        setContent {
            target = with(androidx.compose.ui.platform.LocalDensity.current) {
                maxOf(44.dp, LocalViewConfiguration.current.minimumTouchTargetSize.width).toPx()
            }
            GraphiteToastHost(
                state,
                if (dark.value) GraphiteTokens.darkColors else GraphiteTokens.lightColors,
                modifier = Modifier.width(360.dp),
            )
        }
        for (isDark in listOf(false, true)) {
            runOnIdle { dark.value = isDark }
            val colors = if (isDark) GraphiteTokens.darkColors else GraphiteTokens.lightColors
            val close = onNodeWithContentDescription("Close notice")
            close.assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
            val closeNode = close.fetchSemanticsNode()
            assertTrue(closeNode.touchBoundsInRoot.width >= target - 1f)
            assertTrue(closeNode.touchBoundsInRoot.height >= target - 1f)
            val image = close.captureToImage().toPixelMap()
            assertTrue((0 until image.width).any { x ->
                (0 until image.height).any { y -> image[x, y] == colors.bgCanvas }
            }, "Close glyph must use the canvas paint in dark=$isDark")
            val toast = onNodeWithText("Caller supplied error").onParent().fetchSemanticsNode()
            val message = onNodeWithText("Caller supplied error").fetchSemanticsNode()
            val density = toast.layoutInfo.density.density
            assertTrue(closeNode.boundsInRoot.left >= message.boundsInRoot.right + 8f * density - 1f)
            assertTrue(toast.boundsInRoot.height >= target + 24f * density - 1f)
            assertTrue(kotlin.math.abs(toast.boundsInRoot.right - closeNode.boundsInRoot.right - 12f * density) <= 1f)
        }
    }
}
