package com.gregorio.atlante.core.designsystem

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpSize

@Composable
fun GraphiteAdaptiveContent(
    windowSizeClass: WindowSizeClass,
    compact: @Composable () -> Unit,
    medium: @Composable () -> Unit,
    expanded: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier) {
        when (windowSizeClass.widthSizeClass) {
            WindowWidthSizeClass.Compact -> compact()
            WindowWidthSizeClass.Medium -> medium()
            else -> expanded()
        }
    }

}

@OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
@Preview(name = "Compact", widthDp = 390, heightDp = 200)
@Preview(name = "Compact - dark", widthDp = 390, heightDp = 200, uiMode = 0x20)
@Preview(name = "Medium", widthDp = 700, heightDp = 200)
@Preview(name = "Medium - dark", widthDp = 700, heightDp = 200, uiMode = 0x20)
@Preview(name = "Expanded", widthDp = 1_024, heightDp = 200)
@Preview(name = "Expanded - dark", widthDp = 1_024, heightDp = 200, uiMode = 0x20)
@Composable
private fun AdaptiveContentPreview() {
    GraphitePreview {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            GraphiteAdaptiveContent(
                windowSizeClass = WindowSizeClass.calculateFromSize(DpSize(maxWidth, maxHeight)),
                compact = { Text("Compact layout") },
                medium = { Text("Medium layout") },
                expanded = { Text("Expanded layout") },
            )
        }
    }
}
