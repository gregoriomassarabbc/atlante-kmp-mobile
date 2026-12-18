package com.gregorio.atlante.core.designsystem

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.semantics.semantics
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
class GraphiteFieldUiTest {
    @Test
    fun fields_preserve_caller_text_and_show_only_caller_reported_errors() = runComposeUiTest {
        val value = mutableStateOf("  e\u0301  ")
        val error = mutableStateOf(false)
        var forwarded: String? = null
        setContent {
            GraphiteTextField(
                value.value,
                { forwarded = it; value.value = it },
                "Sample field",
                GraphiteTokens.lightColors,
                message = if (error.value) "Sample save error" else "Sample hint",
                isError = error.value,
            )
        }
        val field = onNodeWithContentDescription("Sample field")
        field.assertTextEquals(value.value)
        field.performTextReplacement(" \u00e9  ")
        runOnIdle { assertEquals(" \u00e9  ", forwarded) }
        runOnIdle {
            value.value = "\u0065\u0301 and trailing spaces  "
            error.value = true
        }
        waitForIdle()
        field.assertTextEquals(value.value)
        onNodeWithText("Sample save error").assertExists()
        field.assert(SemanticsMatcher.expectValue(SemanticsProperties.Error, "Sample save error"))
    }

    @Test
    fun multiline_remeasures_initial_text_edits_width_and_text_scale() = runComposeUiTest {
        val value = mutableStateOf((1..8).joinToString("\n") { "Sample line $it with wrapping words" })
        val width = mutableStateOf(300.dp)
        val scale = mutableStateOf(1f)
        setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, scale.value)) {
                GraphiteDescriptionBody(Modifier.width(width.value)) {
                    GraphiteTextField(
                        value.value,
                        { value.value = it },
                        "Sample multiline",
                        GraphiteTokens.lightColors,
                        multiline = true,
                    )
                }
            }
        }
        val field = onNodeWithContentDescription("Sample multiline")
        fun fullHeight(): Float {
            val results = mutableListOf<TextLayoutResult>()
            field.performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(results) }
            val result = results.single()
            assertTrue(result.size.height >= result.multiParagraph.height)
            val node = field.fetchSemanticsNode()
            assertTrue((node.config.getOrNull(SemanticsProperties.VerticalScrollAxisRange)?.maxValue() ?: 0f) == 0f)
            return node.layoutInfo.height.toFloat()
        }
        val initialHeight = fullHeight()
        field.performTextReplacement(value.value + "\nOne more line\nAnd another")
        val editedHeight = fullHeight()
        assertTrue(editedHeight > initialHeight)
        runOnIdle { width.value = 160.dp }
        waitForIdle()
        val narrowHeight = fullHeight()
        assertTrue(narrowHeight > editedHeight)
        runOnIdle { scale.value = 2f }
        waitForIdle()
        assertTrue(fullHeight() > narrowHeight)
        field.assertTextEquals(value.value)
    }

    @Test
    fun description_grows_while_its_containing_body_owns_scrolling() = runComposeUiTest {
        val value = (1..16).joinToString("\n") { "Sample description $it" }
        setContent {
            GraphiteDescriptionBody(
                Modifier.height(180.dp).width(300.dp).semantics { contentDescription = "Sample body" },
            ) {
                GraphiteTextField(value, {}, "Sample description", GraphiteTokens.lightColors, multiline = true)
            }
        }
        val field = onNodeWithContentDescription("Sample description").fetchSemanticsNode()
        val body = onNodeWithContentDescription("Sample body")
        val range = body.fetchSemanticsNode().config[SemanticsProperties.VerticalScrollAxisRange]
        assertTrue(range.maxValue() > 0f)
        assertTrue((field.config.getOrNull(SemanticsProperties.VerticalScrollAxisRange)?.maxValue() ?: 0f) == 0f)
        body.performSemanticsAction(SemanticsActions.ScrollBy) { it(0f, 100f) }
        waitForIdle()
        assertTrue(range.value() > 0f)
    }
}
