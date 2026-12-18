package com.gregorio.atlante.core.designsystem

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.background
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.InputModeManager
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.test.*
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.gregorio.atlante.core.designsystem.tokens.GraphiteTokens
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class GraphiteButtonUiTest {
    @Test
    fun pointer_highlight_and_keyboard_focus_do_not_come_from_touch_alone() = runComposeUiTest {
        lateinit var inputMode: InputModeManager
        val colors = GraphiteTokens.lightColors
        setContent {
            inputMode = LocalInputModeManager.current
            GraphiteButton("Sample focus", {}, colors, variant = GraphiteButtonVariant.Secondary)
        }
        val button = onNodeWithText("Sample focus")
        fun background() = button.captureToImage().let {
            it.toPixelMap()[it.width / 2, it.height / 4]
        }
        runOnIdle { inputMode.requestInputMode(InputMode.Touch) }
        button.performSemanticsAction(SemanticsActions.RequestFocus) { it() }
        assertEquals(colors.bgSurface, background())
        button.performMouseInput { enter(center) }
        waitForIdle()
        assertEquals(colors.bgSubtle, background())
        button.performMouseInput { exit() }
        runOnIdle { inputMode.requestInputMode(InputMode.Keyboard) }
        button.performSemanticsAction(SemanticsActions.RequestFocus) { it() }
        button.assertIsFocused()
        waitForIdle()
        val focused = button.captureToImage()
        assertEquals(colors.accentPrimary, focused.toPixelMap()[focused.width / 2, 1])
    }

    @Test
    fun all_button_variants_render_their_palette_in_each_mode() = runComposeUiTest {
        val dark = mutableStateOf(false)
        setContent {
            val colors = if (dark.value) GraphiteTokens.darkColors else GraphiteTokens.lightColors
            Column(Modifier.background(colors.bgCanvas)) {
                for (variant in GraphiteButtonVariant.entries) {
                    GraphiteButton("Sample $variant", {}, colors, variant = variant)
                }
            }
        }
        for (isDark in listOf(false, true)) {
            runOnIdle { dark.value = isDark }
            waitForIdle()
            val colors = if (isDark) GraphiteTokens.darkColors else GraphiteTokens.lightColors
            for ((variant, expected) in mapOf(
                GraphiteButtonVariant.Primary to colors.accentPrimary,
                GraphiteButtonVariant.Secondary to colors.bgSurface,
                GraphiteButtonVariant.Destructive to colors.feedbackDanger,
                GraphiteButtonVariant.Text to colors.bgCanvas,
            )) {
                val image = onNodeWithText("Sample $variant").captureToImage()
                assertEquals(expected, image.toPixelMap()[image.width / 2, image.height / 4])
            }
        }
    }

    @Test
    fun loading_blocks_all_activation_then_restores_the_action() = runComposeUiTest {
        val loading = mutableStateOf(true)
        var actions = 0
        setContent {
            GraphiteButton("Sample action", { actions++ }, GraphiteTokens.lightColors, loading = loading.value)
        }
        val button = onNodeWithContentDescription("Sample action")
        button.assertIsNotEnabled()
        onNode(hasProgressBarRangeInfo(ProgressBarRangeInfo.Indeterminate)).assertExists()
        button.performClick()
        button.performTouchInput { click() }
        button.performMouseInput { click() }
        onRoot().performKeyInput { pressKey(Key.Enter) }
        runOnIdle {
            assertEquals(0, actions)
            loading.value = false
        }
        onNodeWithText("Sample action").assertIsEnabled().performClick()
        onNode(hasProgressBarRangeInfo(ProgressBarRangeInfo.Indeterminate)).assertDoesNotExist()
        runOnIdle { assertEquals(1, actions) }
    }

    @Test
    fun compact_and_touch_variants_keep_targets_while_disabled() = runComposeUiTest {
        var actions = 0
        var minimumTarget = 0f
        setContent {
            minimumTarget = with(LocalDensity.current) {
                maxOf(44.dp, LocalViewConfiguration.current.minimumTouchTargetSize.height).toPx()
            }
            Column {
                for (variant in GraphiteButtonVariant.entries) {
                    for (size in GraphiteButtonSize.entries) {
                        GraphiteButton(
                            "$variant $size",
                            { actions++ },
                            GraphiteTokens.lightColors,
                            variant = variant,
                            size = size,
                            enabled = false,
                        )
                    }
                }
            }
        }
        for (variant in GraphiteButtonVariant.entries) {
            for (size in GraphiteButtonSize.entries) {
                val node = onNodeWithText("$variant $size")
                    .assertIsNotEnabled()
                    .performClick()
                    .fetchSemanticsNode()
                assertTrue(node.touchBoundsInRoot.height + 1f >= minimumTarget)
                assertTrue(node.touchBoundsInRoot.width + 1f >= minimumTarget)
            }
        }
        runOnIdle { assertEquals(0, actions) }
    }

    @Test
    fun large_text_grows_the_control_and_ellipsizes_without_vertical_overflow() = runComposeUiTest {
        val scale = mutableStateOf(1f)
        val label = "A deliberately long component label that cannot fit on one line"
        setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, scale.value)) {
                Column {
                    for (size in GraphiteButtonSize.entries) {
                        GraphiteButton(
                            "$size: $label",
                            {},
                            GraphiteTokens.lightColors,
                            modifier = Modifier.width(160.dp),
                            size = size,
                        )
                    }
                }
            }
        }
        val ordinaryHeights = GraphiteButtonSize.entries.associateWith {
            onNodeWithText("$it: $label").fetchSemanticsNode().boundsInRoot.height
        }
        runOnIdle { scale.value = 2f }
        waitForIdle()
        for (size in GraphiteButtonSize.entries) {
            val button = onNodeWithText("$size: $label")
            val layouts = mutableListOf<TextLayoutResult>()
            button.performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(layouts) }
            val largeHeight = button.fetchSemanticsNode().boundsInRoot.height
            assertTrue(largeHeight >= ordinaryHeights.getValue(size))
            if (size == GraphiteButtonSize.Compact) {
                assertTrue(largeHeight > ordinaryHeights.getValue(size))
            }
            assertEquals(1, layouts.single().lineCount)
            assertTrue(layouts.single().isLineEllipsized(0))
            assertTrue(layouts.single().size.height >= layouts.single().multiParagraph.height)
        }
    }
}
