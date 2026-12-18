package com.gregorio.atlante.core.designsystem

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.InputModeManager
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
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
class GraphiteAccessibilityUiTest {
    @Test
    fun named_icon_controls_keep_native_roles_targets_and_keyboard_activation() = runComposeUiTest {
        var clicks = 0
        var minimumTarget = 0f
        lateinit var inputMode: InputModeManager
        val enabled = mutableStateOf(true)
        setContent {
            minimumTarget = with(LocalDensity.current) {
                maxOf(44.dp, LocalViewConfiguration.current.minimumTouchTargetSize.width).toPx()
            }
            inputMode = LocalInputModeManager.current
            Column {
                for (icon in GraphiteIcon.entries) {
                    GraphiteIconButton(
                        icon, { clicks++ }, "Caller localized $icon",
                        enabled = enabled.value,
                    )
                }
            }
        }
        for (icon in GraphiteIcon.entries) {
            val control = onNodeWithContentDescription("Caller localized $icon")
            control.assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
            val node = control.fetchSemanticsNode()
            assertTrue(node.touchBoundsInRoot.width >= minimumTarget - 1f)
            assertTrue(node.touchBoundsInRoot.height >= minimumTarget - 1f)
            control.performClick()
        }
        runOnIdle { assertEquals(4, clicks); inputMode.requestInputMode(InputMode.Keyboard) }
        val close = onNodeWithContentDescription("Caller localized Close")
        close.performSemanticsAction(SemanticsActions.RequestFocus) { it() }
        close.assertIsFocused().performKeyInput { pressKey(Key.Enter) }
        runOnIdle { assertEquals(5, clicks); enabled.value = false }
        close.assertIsNotEnabled().performTouchInput { click() }
        runOnIdle { assertEquals(5, clicks) }
    }

    @Test
    fun scaled_utility_labels_grow_or_ellipsize_without_vertical_clipping() = runComposeUiTest {
        val scale = mutableStateOf(1f)
        val longLabel = "Caller supplied long navigation label that must stay on one line"
        setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, scale.value)) {
                Column(Modifier.width(180.dp)) {
                    GraphiteChip("Sample chip", GraphiteChipTone.Accent, GraphiteTokens.lightColors)
                    GraphiteNavigationItem(
                        longLabel, GraphiteIcon.Board, false, {}, GraphiteTokens.lightColors,
                    )
                    GraphiteBanner(
                        "Sample banner", "Caller supplied explanation",
                        GraphiteFeedbackTone.Warning, GraphiteTokens.lightColors,
                    )
                }
            }
        }
        val ordinaryChipHeight = onNodeWithText("Sample chip").onParent().fetchSemanticsNode().layoutInfo.height
        runOnIdle { scale.value = 2f }
        waitForIdle()
        assertTrue(onNodeWithText("Sample chip").onParent().fetchSemanticsNode().layoutInfo.height > ordinaryChipHeight)
        for (label in listOf("Sample chip", longLabel, "Sample banner", "Caller supplied explanation")) {
            val layouts = mutableListOf<TextLayoutResult>()
            onNodeWithText(label).performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(layouts) }
            val layout = layouts.single()
            assertTrue(layout.size.height >= layout.multiParagraph.height, "$label must not clip vertically")
            if (label == longLabel) {
                assertEquals(1, layout.lineCount)
                assertTrue(layout.isLineEllipsized(0))
            }
        }
    }
}
