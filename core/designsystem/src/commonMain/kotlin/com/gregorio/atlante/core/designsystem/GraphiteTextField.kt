package com.gregorio.atlante.core.designsystem

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.gregorio.atlante.core.designsystem.tokens.GraphiteColors
import com.gregorio.atlante.core.designsystem.tokens.GraphiteTypography

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GraphiteTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    colors: GraphiteColors,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    message: String? = null,
    isError: Boolean = false,
    multiline: Boolean = false,
) {
    val interactions = remember { MutableInteractionSource() }
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = colors.textPrimary,
        unfocusedTextColor = colors.textPrimary,
        errorTextColor = colors.textPrimary,
        focusedContainerColor = colors.bgCanvas,
        unfocusedContainerColor = colors.bgCanvas,
        errorContainerColor = colors.feedbackDangerSubtle,
        focusedBorderColor = colors.accentPrimary,
        unfocusedBorderColor = colors.borderDefault,
        errorBorderColor = colors.feedbackDanger,
        cursorColor = colors.accentPrimary,
        errorCursorColor = colors.feedbackDanger,
    )
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(label, color = colors.textPrimary, style = GraphiteTypography.labelDefault.copy(lineHeight = TextUnit.Unspecified))
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth()
                .defaultMinSize(minHeight = if (multiline) 112.dp else 43.dp)
                .semantics {
                    contentDescription = label
                    if (isError && message != null) error(message)
                },
            textStyle = GraphiteTypography.bodyDefault.copy(color = colors.textPrimary, lineHeight = TextUnit.Unspecified),
            singleLine = !multiline,
            minLines = 1,
            maxLines = if (multiline) Int.MAX_VALUE else 1,
            interactionSource = interactions,
            cursorBrush = SolidColor(if (isError) colors.feedbackDanger else colors.accentPrimary),
            decorationBox = { innerTextField ->
                OutlinedTextFieldDefaults.DecorationBox(
                    value = value,
                    innerTextField = innerTextField,
                    enabled = true,
                    singleLine = !multiline,
                    visualTransformation = VisualTransformation.None,
                    interactionSource = interactions,
                    isError = isError,
                    placeholder = placeholder?.let { text ->
                        { Text(text, color = colors.textMuted, style = GraphiteTypography.bodyDefault.copy(lineHeight = TextUnit.Unspecified)) }
                    },
                    colors = fieldColors,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    container = {
                        OutlinedTextFieldDefaults.Container(
                            enabled = true,
                            isError = isError,
                            interactionSource = interactions,
                            colors = fieldColors,
                            shape = RoundedCornerShape(8.dp),
                            focusedBorderThickness = if (isError) 1.dp else 2.dp,
                            unfocusedBorderThickness = 1.dp,
                        )
                    },
                )
            },
        )
        if (message != null) {
            Text(
                message,
                modifier = Modifier.semantics { if (isError) liveRegion = LiveRegionMode.Polite },
                color = if (isError) colors.feedbackDanger else colors.textMuted,
                style = GraphiteTypography.metadataDefault.copy(lineHeight = TextUnit.Unspecified),
            )
        }
    }
}

@Composable
fun GraphiteDescriptionBody(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier.verticalScroll(rememberScrollState()), content = content)
}

@Preview(name = "Empty", widthDp = 390)
@Preview(name = "Empty - dark", widthDp = 390, uiMode = 0x20)
@Composable
private fun EmptyTextFieldPreview() {
    GraphitePreview { colors -> GraphiteTextField("", {}, "Title", colors, placeholder = "Enter a title") }
}

@Preview(name = "Filled", widthDp = 390)
@Preview(name = "Filled - dark", widthDp = 390, uiMode = 0x20)
@Composable
private fun FilledTextFieldPreview() {
    GraphitePreview { colors -> GraphiteTextField("Design review", {}, "Title", colors) }
}

@Preview(name = "Helper message", widthDp = 390)
@Preview(name = "Helper message - dark", widthDp = 390, uiMode = 0x20)
@Composable
private fun HelperTextFieldPreview() {
    GraphitePreview { colors ->
        GraphiteTextField("Design review", {}, "Title", colors, message = "A short, descriptive title.")
    }
}

@Preview(name = "Error", widthDp = 390)
@Preview(name = "Error - dark", widthDp = 390, uiMode = 0x20)
@Composable
private fun ErrorTextFieldPreview() {
    GraphitePreview { colors ->
        GraphiteTextField("Design review", {}, "Title", colors, message = "This change could not be saved.", isError = true)
    }
}

@Preview(name = "Multiline empty", widthDp = 390)
@Preview(name = "Multiline empty - dark", widthDp = 390, uiMode = 0x20)
@Composable
private fun EmptyMultilineTextFieldPreview() {
    GraphitePreview { colors ->
        GraphiteTextField("", {}, "Description", colors, placeholder = "Add a description", multiline = true)
    }
}

@Preview(name = "Multiline", widthDp = 390)
@Preview(name = "Multiline - dark", widthDp = 390, uiMode = 0x20)
@Preview(name = "Multiline large text", widthDp = 320, fontScale = 2f)
@Composable
private fun MultilineTextFieldPreview() {
    GraphitePreview { colors ->
        GraphiteTextField(
            "Review the board layout.\nCheck the labels and card details.\nShare feedback with the team.",
            {}, "Description", colors, multiline = true,
        )
    }
}

@Preview(name = "Scrollable description", widthDp = 390, heightDp = 240)
@Preview(name = "Scrollable description - dark", widthDp = 390, heightDp = 240, uiMode = 0x20)
@Composable
private fun DescriptionBodyPreview() {
    GraphitePreview { colors ->
        GraphiteDescriptionBody(Modifier.height(200.dp)) {
            GraphiteTextField(
                List(12) { "Review the board layout and card details." }.joinToString("\n"),
                {}, "Description", colors, multiline = true,
            )
        }
    }
}
