package com.gregorio.atlante.core.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.gregorio.atlante.core.designsystem.tokens.GraphiteColors
import com.gregorio.atlante.core.designsystem.tokens.GraphiteTokens
import com.gregorio.atlante.core.designsystem.tokens.GraphiteTypography

@Composable
fun GraphiteTheme(
    darkTheme: Boolean,
    content: @Composable (GraphiteColors) -> Unit,
) {
    val colors = if (darkTheme) GraphiteTokens.darkColors else GraphiteTokens.lightColors
    ProvideTextStyle(GraphiteTypography.bodyDefault.copy(color = colors.textPrimary)) {
        content(colors)
    }
}

@Composable
internal fun GraphitePreview(content: @Composable (GraphiteColors) -> Unit) {
    GraphiteTheme(darkTheme = isSystemInDarkTheme()) { colors ->
        Surface(color = colors.bgCanvas, contentColor = colors.textPrimary) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                content(colors)
            }
        }
    }
}

@Preview(name = "Typography - light", widthDp = 390)
@Preview(name = "Typography - dark", widthDp = 390, uiMode = 0x20)
@Composable
private fun GraphiteTypographyPreview() {
    GraphitePreview {
        Text("Page heading", style = GraphiteTypography.headingPage)
        Text("Panel heading", style = GraphiteTypography.headingPanel)
        Text("Phone heading", style = GraphiteTypography.headingPhone)
        Text("Section heading", style = GraphiteTypography.headingSection)
        Text("Body text", style = GraphiteTypography.bodyDefault)
        Text("Action label", style = GraphiteTypography.labelDefault)
        Text("Metadata", style = GraphiteTypography.metadataDefault)
        Text("Caption", style = GraphiteTypography.captionDefault)
    }
}
