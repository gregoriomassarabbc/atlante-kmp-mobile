package com.gregorio.atlante.core.designsystem

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.gregorio.atlante.core.designsystem.tokens.GraphiteColors
import com.gregorio.atlante.core.designsystem.tokens.GraphiteTypography

@Composable
fun GraphiteNavigationItem(
    label: String,
    icon: GraphiteIcon,
    selected: Boolean,
    onClick: () -> Unit,
    colors: GraphiteColors,
    modifier: Modifier = Modifier,
) {
    val foreground = if (selected) colors.accentPrimary else colors.textMuted
    Surface(
        selected = selected,
        onClick = onClick,
        modifier = modifier.defaultMinSize(minHeight = 40.dp),
        shape = RoundedCornerShape(8.dp),
        color = if (selected) colors.accentSubtle else colors.bgSurface,
        contentColor = foreground,
    ) {
        Row(
            Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GraphiteIcon(icon, contentDescription = null)
            Text(
                label,
                color = foreground,
                style = GraphiteTypography.labelDefault,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }

}

@Preview(name = "Unselected")
@Preview(name = "Unselected - dark", uiMode = 0x20)
@Composable
private fun UnselectedNavigationItemPreview() {
    GraphitePreview { colors -> GraphiteNavigationItem("Boards", GraphiteIcon.Board, false, {}, colors) }
}

@Preview(name = "Selected")
@Preview(name = "Selected - dark", uiMode = 0x20)
@Composable
private fun SelectedNavigationItemPreview() {
    GraphitePreview { colors -> GraphiteNavigationItem("Boards", GraphiteIcon.Board, true, {}, colors) }
}

@Preview(name = "Long label", widthDp = 240)
@Preview(name = "Large text", widthDp = 240, fontScale = 2f)
@Composable
private fun LongLabelNavigationItemPreview() {
    GraphitePreview { colors ->
        GraphiteNavigationItem("Workspace planning boards", GraphiteIcon.Board, true, {}, colors)
    }
}
