package com.gregorio.atlante.core.designsystem

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

@Composable
internal actual fun GraphiteModalWindow(onDismissRequest: () -> Unit, content: @Composable () -> Unit) {
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            scrimColor = Color.Black.copy(alpha = GRAPHITE_OVERLAY_SCRIM_ALPHA),
        ),
        content = content,
    )
}
