package com.gregorio.atlante.core.designsystem

import androidx.compose.material3.Text
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.*
import androidx.compose.ui.test.v2.runComposeUiTest
import com.gregorio.atlante.core.designsystem.tokens.GraphiteTokens
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class GraphiteOverlayUiTest {
    @Test
    fun progress_consumes_escape_scrim_and_close_until_the_caller_ends_it() = runComposeUiTest {
        val shown = mutableStateOf(true)
        var dismissals = 0
        var underlyingActions = 0
        setContent {
            GraphiteButton("Underlying action", { underlyingActions++ }, GraphiteTokens.lightColors)
            if (shown.value) {
                GraphiteDialog(
                    kicker = "Caller kicker",
                    title = "Caller progress",
                    closeContentDescription = "Close dialog",
                    onDismissRequest = { dismissals++; shown.value = false },
                    layout = GraphiteDialogLayout.Centered,
                    tone = GraphiteDialogTone.Neutral,
                    colors = GraphiteTokens.lightColors,
                    progress = true,
                ) { Text("Caller content") }
            }
        }
        onNode(isDialog()).performTouchInput { click(topLeft + Offset(2f, 2f)) }
        onNode(isDialog()).performKeyInput { pressKey(Key.Escape) }
        onNodeWithContentDescription("Close dialog").assertIsNotEnabled().performClick()
        onNodeWithText("Caller progress").assertExists()
        runOnIdle { assertEquals(0, dismissals); assertEquals(0, underlyingActions); shown.value = false }
        onNodeWithText("Caller progress").assertDoesNotExist()
        onNodeWithText("Underlying action").performClick()
        runOnIdle { assertEquals(1, underlyingActions) }
    }

    @Test
    fun ordinary_centered_and_bottom_dialogs_retain_escape_and_scrim_dismissal() = runComposeUiTest {
        val shown = mutableStateOf(true)
        val layout = mutableStateOf(GraphiteDialogLayout.Centered)
        val tone = mutableStateOf(GraphiteDialogTone.Warning)
        var dismissals = 0
        setContent {
            if (shown.value) {
                GraphiteDialog(
                    "Caller kicker", "Caller dialog", "Close dialog",
                    { dismissals++; shown.value = false },
                    layout.value, tone.value, GraphiteTokens.lightColors,
                ) { Text("Caller content") }
            }
        }
        onNode(isDialog()).performKeyInput { pressKey(Key.Escape) }
        onNodeWithText("Caller dialog").assertDoesNotExist()
        runOnIdle { shown.value = true; layout.value = GraphiteDialogLayout.Bottom; tone.value = GraphiteDialogTone.Neutral }
        onNode(isDialog()).performTouchInput { click(topLeft + Offset(2f, 2f)) }
        onNodeWithText("Caller dialog").assertDoesNotExist()
        runOnIdle { assertEquals(2, dismissals) }
    }
}
