package com.gregorio.atlante.core.designsystem

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.gregorio.atlante.core.designsystem.tokens.GraphiteColors
import com.gregorio.atlante.core.designsystem.tokens.GraphiteTypography
import kotlinx.coroutines.delay

enum class GraphiteToastTone { Success, Error }

class GraphiteToast internal constructor(
    val message: String,
    val closeContentDescription: String,
    val tone: GraphiteToastTone,
)

class GraphiteToastState {
    var currentToast: GraphiteToast? by mutableStateOf(null)
        private set

    fun show(message: String, closeContentDescription: String, tone: GraphiteToastTone) {
        currentToast = GraphiteToast(message, closeContentDescription, tone)
    }

    fun dismiss() {
        currentToast = null
    }

    internal fun dismiss(toast: GraphiteToast) {
        if (currentToast === toast) dismiss()
    }
}

@Composable
fun GraphiteToastHost(
    state: GraphiteToastState,
    colors: GraphiteColors,
    modifier: Modifier = Modifier,
) {
    val toast = state.currentToast ?: return
    val successTimeout = graphiteSuccessToastTimeoutMillis()
    LaunchedEffect(toast) {
        if (toast.tone == GraphiteToastTone.Success) {
            delay(successTimeout)
            state.dismiss(toast)
        }
    }
    Surface(
        modifier = modifier.defaultMinSize(minHeight = 44.dp).fillMaxWidth()
            .semantics { liveRegion = LiveRegionMode.Polite },
        shape = RoundedCornerShape(8.dp),
        color = colors.textPrimary,
        contentColor = colors.bgCanvas,
    ) {
        Row(
            Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                toast.message,
                modifier = Modifier.weight(1f),
                color = colors.bgCanvas,
                style = GraphiteTypography.labelDefault,
            )
            GraphiteIconButton(
                icon = GraphiteIcon.Close,
                onClick = { state.dismiss(toast) },
                contentDescription = toast.closeContentDescription,
                tint = colors.bgCanvas,
            )
        }
    }
}

@Composable
internal expect fun graphiteSuccessToastTimeoutMillis(): Long

@Preview(name = "Success", widthDp = 390)
@Preview(name = "Success - dark", widthDp = 390, uiMode = 0x20)
@Composable
private fun SuccessToastPreview() {
    GraphitePreview { colors ->
        val state = remember {
            GraphiteToastState().apply { show("Changes saved.", "Close notice", GraphiteToastTone.Success) }
        }
        GraphiteToastHost(state, colors)
    }
}

@Preview(name = "Error", widthDp = 390)
@Preview(name = "Error - dark", widthDp = 390, uiMode = 0x20)
@Composable
private fun ErrorToastPreview() {
    GraphitePreview { colors ->
        val state = remember {
            GraphiteToastState().apply { show("Changes could not be saved.", "Close notice", GraphiteToastTone.Error) }
        }
        GraphiteToastHost(state, colors)
    }
}

@Preview(name = "Long message", widthDp = 320)
@Preview(name = "Large text", widthDp = 320, fontScale = 2f)
@Composable
private fun LongMessageToastPreview() {
    GraphitePreview { colors ->
        val state = remember {
            GraphiteToastState().apply {
                show("Your board changes could not be saved. Review the details and try again.", "Close notice", GraphiteToastTone.Error)
            }
        }
        GraphiteToastHost(state, colors)
    }
}
