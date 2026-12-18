package com.gregorio.atlante.core.designsystem

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.gregorio.atlante.core.designsystem.tokens.GraphiteColors
import com.gregorio.atlante.core.designsystem.tokens.GraphiteTokens
import com.gregorio.atlante.core.designsystem.tokens.GraphiteTypography

enum class GraphiteButtonVariant { Primary, Secondary, Destructive, Text }

enum class GraphiteButtonSize { Touch, Compact }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GraphiteButton(
    label: String,
    onClick: () -> Unit,
    colors: GraphiteColors,
    modifier: Modifier = Modifier,
    variant: GraphiteButtonVariant = GraphiteButtonVariant.Primary,
    size: GraphiteButtonSize = GraphiteButtonSize.Touch,
    enabled: Boolean = true,
    loading: Boolean = false,
) {
    val interactions = remember { MutableInteractionSource() }
    val pressed by interactions.collectIsPressedAsState()
    val hovered by interactions.collectIsHoveredAsState()
    val focused by interactions.collectIsFocusedAsState()
    val interactive = enabled && !loading
    val keyboardFocus = interactive && focused && LocalInputModeManager.current.inputMode == InputMode.Keyboard
    val pressing = interactive && pressed
    val hovering = interactive && hovered && !keyboardFocus
    val background = when {
        !enabled -> if (variant == GraphiteButtonVariant.Text) Color.Transparent else colors.bgSubtle
        variant == GraphiteButtonVariant.Destructive ->
            if (pressing || hovering) colors.feedbackDangerSubtle else colors.feedbackDanger
        pressing -> colors.accentSubtle
        hovering -> if (variant == GraphiteButtonVariant.Text) colors.accentSubtle else colors.bgSubtle
        variant == GraphiteButtonVariant.Primary -> colors.accentPrimary
        variant == GraphiteButtonVariant.Secondary -> colors.bgSurface
        else -> Color.Transparent
    }
    val foreground = when {
        !enabled -> colors.textMuted
        variant == GraphiteButtonVariant.Destructive -> when {
            pressing || hovering -> colors.feedbackDanger
            // Figma uses surface in light mode, but canvas in dark mode.
            colors == GraphiteTokens.darkColors -> colors.bgCanvas
            else -> colors.bgSurface
        }
        variant == GraphiteButtonVariant.Text || pressing -> colors.accentPrimary
        hovering || variant == GraphiteButtonVariant.Secondary -> colors.textPrimary
        else -> colors.textOnAccent
    }
    val border = when {
        keyboardFocus -> BorderStroke(3.dp, colors.accentPrimary)
        variant == GraphiteButtonVariant.Secondary || variant == GraphiteButtonVariant.Destructive ->
            BorderStroke(1.dp, colors.borderDefault)
        else -> null
    }
    val platformTarget = LocalViewConfiguration.current.minimumTouchTargetSize
    val minimumTarget = maxOf(44.dp, platformTarget.width, platformTarget.height)
    CompositionLocalProvider(
        LocalMinimumInteractiveComponentSize provides minimumTarget,
        LocalRippleConfiguration provides null,
    ) {
        Button(
            onClick = { if (interactive) onClick() },
            modifier = modifier
                .defaultMinSize(minWidth = minimumTarget, minHeight = if (size == GraphiteButtonSize.Touch) 44.dp else 38.dp)
                .semantics { if (loading) contentDescription = label },
            enabled = interactive,
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = background,
                contentColor = foreground,
                disabledContainerColor = background,
                disabledContentColor = foreground,
            ),
            elevation = null,
            border = border,
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            interactionSource = interactions,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    label,
                    modifier = if (loading) Modifier.alpha(0f).clearAndSetSemantics {} else Modifier,
                    color = foreground,
                    style = GraphiteTypography.labelDefault,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(12.dp),
                        color = foreground,
                        strokeWidth = 2.dp,
                        trackColor = Color.Transparent,
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun PrimaryButtonPreview() {
    GraphiteTheme(darkTheme = false) { colors ->
        GraphiteButton(
            label = "Primary",
            onClick = {},
            colors = colors,
        )
    }
}

@Preview(name = "Primary - dark", uiMode = 0x20)
@Composable
private fun PrimaryButtonDarkPreview() {
    GraphitePreview { colors -> GraphiteButton("Primary", {}, colors) }
}

@Preview(name = "Secondary")
@Preview(name = "Secondary - dark", uiMode = 0x20)
@Composable
private fun SecondaryButtonPreview() {
    GraphitePreview { colors ->
        GraphiteButton("Secondary", {}, colors, variant = GraphiteButtonVariant.Secondary)
    }
}

@Preview(name = "Destructive")
@Preview(name = "Destructive - dark", uiMode = 0x20)
@Composable
private fun DestructiveButtonPreview() {
    GraphitePreview { colors ->
        GraphiteButton("Delete", {}, colors, variant = GraphiteButtonVariant.Destructive)
    }
}

@Preview(name = "Text")
@Preview(name = "Text - dark", uiMode = 0x20)
@Composable
private fun TextButtonPreview() {
    GraphitePreview { colors ->
        GraphiteButton("Cancel", {}, colors, variant = GraphiteButtonVariant.Text)
    }
}

@Preview(name = "Compact")
@Preview(name = "Compact - dark", uiMode = 0x20)
@Composable
private fun CompactButtonPreview() {
    GraphitePreview { colors ->
        GraphiteButton("Save", {}, colors, size = GraphiteButtonSize.Compact)
    }
}

@Preview(name = "Loading")
@Preview(name = "Loading - dark", uiMode = 0x20)
@Composable
private fun LoadingButtonPreview() {
    GraphitePreview { colors -> GraphiteButton("Save", {}, colors, loading = true) }
}

@Preview(name = "Disabled")
@Preview(name = "Disabled - dark", uiMode = 0x20)
@Composable
private fun DisabledButtonPreview() {
    GraphitePreview { colors -> GraphiteButton("Save", {}, colors, enabled = false) }
}

@Preview(name = "Long label", widthDp = 240)
@Preview(name = "Large text", widthDp = 320, fontScale = 2f)
@Composable
private fun LongLabelButtonPreview() {
    GraphitePreview { colors -> GraphiteButton("Save changes to this board", {}, colors) }
}
