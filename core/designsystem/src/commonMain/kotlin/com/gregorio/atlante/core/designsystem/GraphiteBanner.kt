package com.gregorio.atlante.core.designsystem

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.gregorio.atlante.core.designsystem.tokens.GraphiteColors
import com.gregorio.atlante.core.designsystem.tokens.GraphiteTypography

enum class GraphiteFeedbackTone { Error, Warning, Success }

@Composable
fun GraphiteBanner(
    title: String,
    message: String,
    tone: GraphiteFeedbackTone,
    colors: GraphiteColors,
    modifier: Modifier = Modifier,
) {
    val background = when (tone) {
        GraphiteFeedbackTone.Error -> colors.feedbackDangerSubtle
        GraphiteFeedbackTone.Warning -> colors.feedbackWarningSubtle
        GraphiteFeedbackTone.Success -> colors.feedbackSuccessSubtle
    }
    val foreground = when (tone) {
        GraphiteFeedbackTone.Error -> colors.feedbackDanger
        GraphiteFeedbackTone.Warning -> colors.feedbackWarning
        GraphiteFeedbackTone.Success -> colors.feedbackSuccess
    }
    Surface(
        modifier = modifier.defaultMinSize(minHeight = 83.dp).fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        color = background,
        contentColor = colors.textPrimary,
        border = BorderStroke(1.dp, colors.borderDefault),
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                title,
                color = foreground,
                style = GraphiteTypography.labelDefault.copy(fontWeight = FontWeight.SemiBold, lineHeight = TextUnit.Unspecified),
            )
            Text(message, color = colors.textPrimary, style = GraphiteTypography.bodyDefault.copy(lineHeight = TextUnit.Unspecified))
        }
    }

}

@Preview(name = "Error", widthDp = 390)
@Preview(name = "Error - dark", widthDp = 390, uiMode = 0x20)
@Composable
private fun ErrorBannerPreview() {
    GraphitePreview { colors ->
        GraphiteBanner("Save failed", "Your changes could not be saved.", GraphiteFeedbackTone.Error, colors)
    }
}

@Preview(name = "Warning", widthDp = 390)
@Preview(name = "Warning - dark", widthDp = 390, uiMode = 0x20)
@Composable
private fun WarningBannerPreview() {
    GraphitePreview { colors ->
        GraphiteBanner("Review changes", "Check the details before continuing.", GraphiteFeedbackTone.Warning, colors)
    }
}

@Preview(name = "Success", widthDp = 390)
@Preview(name = "Success - dark", widthDp = 390, uiMode = 0x20)
@Composable
private fun SuccessBannerPreview() {
    GraphitePreview { colors ->
        GraphiteBanner("Changes saved", "The board is up to date.", GraphiteFeedbackTone.Success, colors)
    }
}

@Preview(name = "Long message", widthDp = 320)
@Preview(name = "Large text", widthDp = 320, fontScale = 2f)
@Composable
private fun LongMessageBannerPreview() {
    GraphitePreview { colors ->
        GraphiteBanner(
            "Your changes could not be saved",
            "Review the board details and try saving your changes again when you are ready.",
            GraphiteFeedbackTone.Error,
            colors,
        )
    }
}
