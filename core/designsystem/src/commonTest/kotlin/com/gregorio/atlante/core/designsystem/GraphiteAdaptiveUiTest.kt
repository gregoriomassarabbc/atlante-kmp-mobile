package com.gregorio.atlante.core.designsystem

import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class, ExperimentalMaterial3WindowSizeClassApi::class)
class GraphiteAdaptiveUiTest {
    @Test
    fun resizing_replaces_content_using_shared_window_classes() = runComposeUiTest {
        val size = mutableStateOf(DpSize(400.dp, 800.dp))
        setContent {
            GraphiteAdaptiveContent(
                windowSizeClass = WindowSizeClass.calculateFromSize(size.value),
                compact = { Text("Compact content") },
                medium = { Text("Medium content") },
                expanded = { Text("Expanded content") },
            )
        }
        for ((width, expected) in listOf(
            400 to "Compact content",
            700 to "Medium content",
            1_000 to "Expanded content",
            400 to "Compact content",
        )) {
            runOnIdle { size.value = DpSize(width.dp, 800.dp) }
            onNodeWithText(expected).assertExists()
            for (other in listOf("Compact content", "Medium content", "Expanded content") - expected) {
                onNodeWithText(other).assertDoesNotExist()
            }
        }
    }
}
