package com.gregorio.atlante.core.designsystem

import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.gregorio.atlante.core.designsystem.tokens.GraphiteColors
import com.gregorio.atlante.core.designsystem.tokens.GraphiteTypography

enum class GraphiteChipTone { Accent, Success, Warning }

@Composable
fun GraphiteChip(
    label: String,
    tone: GraphiteChipTone,
    colors: GraphiteColors,
    modifier: Modifier = Modifier,
) {
    val background = when (tone) {
        GraphiteChipTone.Accent -> colors.accentSubtle
        GraphiteChipTone.Success -> colors.feedbackSuccessSubtle
        GraphiteChipTone.Warning -> colors.feedbackWarningSubtle
    }
    val foreground = when (tone) {
        GraphiteChipTone.Accent -> colors.accentPrimary
        GraphiteChipTone.Success -> colors.feedbackSuccess
        GraphiteChipTone.Warning -> colors.feedbackWarning
    }
    Surface(
        modifier = modifier.defaultMinSize(minHeight = 24.dp),
        shape = RoundedCornerShape(8.dp),
        color = background,
        contentColor = foreground,
    ) {
        Text(
            label,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            color = foreground,
            style = GraphiteTypography.labelDefault.copy(
                fontSize = GraphiteTypography.metadataDefault.fontSize,
                lineHeight = TextUnit.Unspecified,
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Preview(name = "Accent")
@Preview(name = "Accent - dark", uiMode = 0x20)
@Composable
private fun AccentChipPreview() {
    GraphitePreview { colors -> GraphiteChip("Design", GraphiteChipTone.Accent, colors) }
}

@Preview(name = "Success")
@Preview(name = "Success - dark", uiMode = 0x20)
@Composable
private fun SuccessChipPreview() {
    GraphitePreview { colors -> GraphiteChip("Ready", GraphiteChipTone.Success, colors) }
}

@Preview(name = "Warning")
@Preview(name = "Warning - dark", uiMode = 0x20)
@Composable
private fun WarningChipPreview() {
    GraphitePreview { colors -> GraphiteChip("Review", GraphiteChipTone.Warning, colors) }
}

@Preview(name = "Long label", widthDp = 240)
@Preview(name = "Large text", widthDp = 240, fontScale = 2f)
@Composable
private fun LongLabelChipPreview() {
    GraphitePreview { colors -> GraphiteChip("Needs review by the design team", GraphiteChipTone.Warning, colors) }
}
