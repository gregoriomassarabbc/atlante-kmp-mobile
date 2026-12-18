package com.gregorio.atlante.core.designsystem

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import atlante.core.designsystem.generated.resources.Res
import atlante.core.designsystem.generated.resources.ic_board
import atlante.core.designsystem.generated.resources.ic_close
import atlante.core.designsystem.generated.resources.ic_eye
import atlante.core.designsystem.generated.resources.ic_warning
import org.jetbrains.compose.resources.painterResource

enum class GraphiteIcon { Board, Eye, Warning, Close }

@Composable
fun GraphiteIcon(
    icon: GraphiteIcon,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = Color.Unspecified,
) {
    val resource = when (icon) {
        GraphiteIcon.Board -> Res.drawable.ic_board
        GraphiteIcon.Eye -> Res.drawable.ic_eye
        GraphiteIcon.Warning -> Res.drawable.ic_warning
        GraphiteIcon.Close -> Res.drawable.ic_close
    }
    Icon(painterResource(resource), contentDescription, modifier.size(18.dp), tint = tint)
}

@Preview(name = "Board")
@Preview(name = "Board - dark", uiMode = 0x20)
@Composable
private fun BoardIconPreview() {
    GraphitePreview { GraphiteIcon(GraphiteIcon.Board, "Boards") }
}

@Preview(name = "Eye")
@Preview(name = "Eye - dark", uiMode = 0x20)
@Composable
private fun EyeIconPreview() {
    GraphitePreview { GraphiteIcon(GraphiteIcon.Eye, "Show details") }
}

@Preview(name = "Warning")
@Preview(name = "Warning - dark", uiMode = 0x20)
@Composable
private fun WarningIconPreview() {
    GraphitePreview { GraphiteIcon(GraphiteIcon.Warning, "Warning") }
}

@Preview(name = "Close")
@Preview(name = "Close - dark", uiMode = 0x20)
@Composable
private fun CloseIconPreview() {
    GraphitePreview { GraphiteIcon(GraphiteIcon.Close, "Close") }
}
