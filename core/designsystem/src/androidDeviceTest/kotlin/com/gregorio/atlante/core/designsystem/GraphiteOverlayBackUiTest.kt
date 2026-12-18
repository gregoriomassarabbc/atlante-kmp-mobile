package com.gregorio.atlante.core.designsystem

import android.os.ParcelFileDescriptor
import androidx.compose.material3.Text
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.window.DialogWindowProvider
import androidx.test.platform.app.InstrumentationRegistry
import com.gregorio.atlante.core.designsystem.tokens.GraphiteTokens
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class GraphiteOverlayBackUiTest {
    @Test
    fun native_back_is_consumed_during_progress_and_dismisses_an_ordinary_dialog() = runComposeUiTest {
        val shown = mutableStateOf(true)
        val progress = mutableStateOf(true)
        var dismissals = 0
        var window: android.view.Window? = null
        setContent {
            if (shown.value) {
                GraphiteDialog(
                    "Caller kicker", "Caller dialog", "Close dialog",
                    { dismissals++; shown.value = false },
                    GraphiteDialogLayout.Centered, GraphiteDialogTone.Neutral,
                    GraphiteTokens.lightColors, progress = progress.value,
                ) {
                    window = (LocalView.current.parent as? DialogWindowProvider)?.window
                    Text("Caller content")
                }
            }
        }
        waitForIdle()
        runOnIdle { assertEquals(0.32f, window?.attributes?.dimAmount) }
        fun back() {
            val automation = InstrumentationRegistry.getInstrumentation().uiAutomation
            ParcelFileDescriptor.AutoCloseInputStream(automation.executeShellCommand("input keyevent KEYCODE_BACK"))
                .use { it.readBytes() }
            waitForIdle()
        }
        back()
        onNodeWithText("Caller dialog").assertExists()
        runOnIdle { assertEquals(0, dismissals); progress.value = false }
        waitForIdle()
        back()
        onNodeWithText("Caller dialog").assertDoesNotExist()
        runOnIdle { assertEquals(1, dismissals) }
    }
}
