package com.gregorio.atlante.core.designsystem

import androidx.compose.foundation.layout.sizeIn
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun GraphiteIconButton(
    icon: GraphiteIcon,
    onClick: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    tint: Color = Color.Unspecified,
) {
    val platformTarget = LocalViewConfiguration.current.minimumTouchTargetSize
    val minimumTarget = maxOf(44.dp, platformTarget.width, platformTarget.height)
    IconButton(
        onClick = onClick,
        modifier = modifier.sizeIn(minWidth = minimumTarget, minHeight = minimumTarget),
        enabled = enabled,
    ) {
        GraphiteIcon(icon, contentDescription, tint = tint)
    }
}

@Preview(name = "Enabled")
@Preview(name = "Enabled - dark", uiMode = 0x20)
@Composable
private fun EnabledIconButtonPreview() {
    GraphitePreview { GraphiteIconButton(GraphiteIcon.Close, {}, "Close") }
}

@Preview(name = "Disabled")
@Preview(name = "Disabled - dark", uiMode = 0x20)
@Composable
private fun DisabledIconButtonPreview() {
    GraphitePreview { GraphiteIconButton(GraphiteIcon.Close, {}, "Close", enabled = false) }
}
