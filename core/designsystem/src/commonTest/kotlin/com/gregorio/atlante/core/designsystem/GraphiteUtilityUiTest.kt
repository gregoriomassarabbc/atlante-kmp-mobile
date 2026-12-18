package com.gregorio.atlante.core.designsystem

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.*
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.gregorio.atlante.core.designsystem.tokens.GraphiteTokens
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class GraphiteUtilityUiTest {
    @Test
    fun checked_mark_uses_the_theme_on_accent_paint() = runComposeUiTest {
        val dark = mutableStateOf(false)
        setContent {
            GraphiteCheckbox(
                true, {}, "Sample checkbox",
                if (dark.value) GraphiteTokens.darkColors else GraphiteTokens.lightColors,
            )
        }
        for (isDark in listOf(false, true)) {
            runOnIdle { dark.value = isDark }
            val colors = if (isDark) GraphiteTokens.darkColors else GraphiteTokens.lightColors
            val image = onNodeWithContentDescription("Sample checkbox").captureToImage().toPixelMap()
            assertTrue(
                (0 until image.width).any { x ->
                    (0 until image.height).any { y -> image[x, y] == colors.textOnAccent }
                },
                "The checked mark must use the on-accent paint in dark=$isDark",
            )
        }
    }

    @Test
    fun checkbox_reports_changes_but_waits_for_the_caller_to_update_selection() = runComposeUiTest {
        val checked = mutableStateOf(false)
        var reported: Boolean? = null
        setContent {
            GraphiteCheckbox(checked.value, { reported = it }, "Sample checkbox", GraphiteTokens.lightColors)
        }
        val checkbox = onNodeWithContentDescription("Sample checkbox")
        checkbox.assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Checkbox))
        checkbox.assertIsOff().performClick()
        runOnIdle { assertEquals(true, reported) }
        checkbox.assertIsOff()
        runOnIdle { checked.value = true }
        checkbox.assertIsOn().performClick()
        runOnIdle { assertEquals(false, reported) }
    }

    @Test
    fun navigation_selection_and_clicks_remain_caller_owned() = runComposeUiTest {
        val selected = mutableStateOf(false)
        var clicks = 0
        setContent {
            GraphiteNavigationItem(
                "Sample destination", GraphiteIcon.Board, selected.value, { clicks++ },
                GraphiteTokens.lightColors, modifier = Modifier.width(240.dp),
            )
        }
        val item = onNodeWithText("Sample destination")
        item.assertIsNotSelected()
        runOnIdle { selected.value = true }
        item.assertIsSelected()
        val image = item.captureToImage()
        assertEquals(GraphiteTokens.lightColors.accentSubtle, image.toPixelMap()[image.width - 8, image.height / 2])
        runOnIdle { selected.value = false }
        item.assertIsNotSelected().performClick()
        runOnIdle { assertEquals(1, clicks) }
        item.assertIsNotSelected()
    }

    @Test
    fun banners_render_supplied_copy_and_feedback_tones_in_both_modes() = runComposeUiTest {
        val tone = mutableStateOf(GraphiteFeedbackTone.Error)
        val dark = mutableStateOf(false)
        setContent {
            GraphiteBanner(
                "Sample notice", "Caller supplied explanation", tone.value,
                if (dark.value) GraphiteTokens.darkColors else GraphiteTokens.lightColors,
                modifier = Modifier.width(360.dp),
            )
        }
        for (isDark in listOf(false, true)) {
            val colors = if (isDark) GraphiteTokens.darkColors else GraphiteTokens.lightColors
            for ((nextTone, expected) in mapOf(
                GraphiteFeedbackTone.Error to colors.feedbackDangerSubtle,
                GraphiteFeedbackTone.Warning to colors.feedbackWarningSubtle,
                GraphiteFeedbackTone.Success to colors.feedbackSuccessSubtle,
            )) {
                runOnIdle { dark.value = isDark; tone.value = nextTone }
                waitForIdle()
                onNodeWithText("Caller supplied explanation").assertExists()
                val image = onNodeWithText("Sample notice").onParent().captureToImage()
                assertEquals(expected, image.toPixelMap()[image.width - 8, image.height / 2])
            }
        }
    }
}
