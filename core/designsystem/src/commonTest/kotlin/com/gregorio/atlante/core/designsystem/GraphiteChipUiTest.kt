package com.gregorio.atlante.core.designsystem

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onParent
import androidx.compose.ui.test.v2.runComposeUiTest
import com.gregorio.atlante.core.designsystem.tokens.GraphiteTokens
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class GraphiteChipUiTest {
    @Test
    fun domain_identifier_text_cannot_override_the_explicit_semantic_tone() = runComposeUiTest {
        val label = mutableStateOf("Amber")
        val colors = GraphiteTokens.lightColors
        setContent { GraphiteChip(label.value, GraphiteChipTone.Accent, colors) }
        val identifiers = listOf(
            "Amber", "Blue", "Brown", "Cyan", "Emerald", "Fuchsia", "Green", "Indigo", "Lime", "Olive",
            "Orange", "Pink", "Purple", "Red", "Rose", "Sky", "Slate", "Teal", "Violet", "Yellow",
        )
        for (identifier in identifiers) {
            runOnIdle { label.value = identifier }
            waitForIdle()
            val image = onNodeWithText(identifier).onParent().captureToImage()
            assertEquals(colors.accentSubtle, image.toPixelMap()[image.width / 2, 1])
        }
    }

    @Test
    fun semantic_tone_changes_without_interpreting_the_caller_label() = runComposeUiTest {
        val tone = mutableStateOf(GraphiteChipTone.Accent)
        val dark = mutableStateOf(false)
        val label = mutableStateOf("Sample label")
        setContent {
            GraphiteChip(
                label.value,
                tone.value,
                if (dark.value) GraphiteTokens.darkColors else GraphiteTokens.lightColors,
            )
        }
        for (isDark in listOf(false, true)) {
            val colors = if (isDark) GraphiteTokens.darkColors else GraphiteTokens.lightColors
            for ((nextTone, expected) in mapOf(
                GraphiteChipTone.Accent to colors.accentSubtle,
                GraphiteChipTone.Success to colors.feedbackSuccessSubtle,
                GraphiteChipTone.Warning to colors.feedbackWarningSubtle,
            )) {
                runOnIdle {
                    dark.value = isDark
                    tone.value = nextTone
                    label.value = "Caller text $nextTone"
                }
                waitForIdle()
                val node = onNodeWithText(label.value).assertHasNoClickAction()
                val image = node.onParent().captureToImage()
                assertEquals(expected, image.toPixelMap()[image.width / 2, 1])
            }
        }
    }
}
