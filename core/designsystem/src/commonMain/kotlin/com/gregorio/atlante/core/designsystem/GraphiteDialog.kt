package com.gregorio.atlante.core.designsystem

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.dp
import com.gregorio.atlante.core.designsystem.tokens.GraphiteColors
import com.gregorio.atlante.core.designsystem.tokens.GraphiteTypography

enum class GraphiteDialogLayout { Centered, Bottom }
enum class GraphiteDialogTone { Neutral, Warning }

internal const val GRAPHITE_OVERLAY_SCRIM_ALPHA = 0.32f

@Composable
fun GraphiteDialog(
    kicker: String,
    title: String,
    closeContentDescription: String,
    onDismissRequest: () -> Unit,
    layout: GraphiteDialogLayout,
    tone: GraphiteDialogTone,
    colors: GraphiteColors,
    modifier: Modifier = Modifier,
    progress: Boolean = false,
    footer: @Composable RowScope.() -> Unit = {},
    content: @Composable ColumnScope.() -> Unit,
) {
    val dismiss = { if (!progress) onDismissRequest() }
    GraphiteModalFrame(dismiss) {
        GraphiteOverlayPanel(
            modifier = modifier.align(
                if (layout == GraphiteDialogLayout.Centered) Alignment.Center else Alignment.BottomCenter
            ).semantics { paneTitle = title },
            width = if (layout == GraphiteDialogLayout.Centered) 440.dp else 358.dp,
            minimumHeight = if (layout == GraphiteDialogLayout.Centered) 400.dp else 360.dp,
            radius = 14.dp,
            colors = colors,
            header = {
                Column(
                    Modifier.padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    GraphiteOverlayHeading(kicker, closeContentDescription, colors, !progress, dismiss)
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (tone == GraphiteDialogTone.Warning) colors.feedbackDangerSubtle else colors.accentSubtle,
                    ) {
                        Box(Modifier.size(41.dp), contentAlignment = Alignment.Center) {
                            GraphiteIcon(
                                if (tone == GraphiteDialogTone.Warning) GraphiteIcon.Warning else GraphiteIcon.Board,
                                contentDescription = null,
                            )
                        }
                    }
                    Text(title, color = colors.textPrimary, style = GraphiteTypography.headingPanel)
                }
            },
            bodyPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 12.dp),
            footer = footer,
            content = content,
        )
    }
}

@Composable
internal fun GraphiteModalFrame(
    onDismissRequest: () -> Unit,
    content: @Composable BoxScope.() -> Unit,
) {
    val layoutDirection = LocalLayoutDirection.current
    GraphiteModalWindow(onDismissRequest) {
        CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
            val focus = remember { FocusRequester() }
            Box(
                Modifier.fillMaxSize()
                    .onPreviewKeyEvent {
                        if (it.key == Key.Escape) {
                            if (it.type == KeyEventType.KeyUp) onDismissRequest()
                            true
                        } else false
                    }
                    .focusRequester(focus).focusable()
                    .pointerInput(onDismissRequest) { detectTapGestures { onDismissRequest() } }
                    .safeDrawingPadding(),
                content = content,
            )
            LaunchedEffect(Unit) { focus.requestFocus() }
        }
    }
}

@Composable
internal fun GraphiteOverlayHeading(
    kicker: String,
    closeContentDescription: String,
    colors: GraphiteColors,
    closeEnabled: Boolean,
    onDismissRequest: () -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(kicker, Modifier.weight(1f), color = colors.textMuted, style = GraphiteTypography.labelDefault)
        GraphiteIconButton(GraphiteIcon.Close, onDismissRequest, closeContentDescription, enabled = closeEnabled)
    }
}

@Composable
internal fun GraphiteOverlayPanel(
    width: Dp,
    minimumHeight: Dp,
    radius: Dp,
    colors: GraphiteColors,
    header: @Composable () -> Unit,
    bodyPadding: PaddingValues,
    footer: @Composable RowScope.() -> Unit,
    modifier: Modifier = Modifier,
    sectionBorders: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier.widthIn(max = width).fillMaxWidth()
            .pointerInput(Unit) { detectTapGestures {} },
        shape = RoundedCornerShape(radius),
        color = colors.bgSurface,
        contentColor = colors.textPrimary,
        border = BorderStroke(1.dp, colors.borderDefault),
    ) {
        Layout(
            modifier = Modifier.padding(1.dp),
            content = {
                Box(
                    if (sectionBorders) Modifier.fillMaxWidth().border(1.dp, colors.borderDefault) else Modifier
                ) { header() }
                ProvideTextStyle(GraphiteTypography.bodyDefault.copy(color = colors.textMuted)) {
                    Column(
                        Modifier.verticalScroll(rememberScrollState()).padding(bodyPadding),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        content = content,
                    )
                }
                Row(
                    Modifier.fillMaxWidth()
                        .then(if (sectionBorders) Modifier.border(1.dp, colors.borderDefault) else Modifier)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                    verticalAlignment = Alignment.CenterVertically,
                    content = footer,
                )
            },
        ) { measurables, constraints ->
            val loose = constraints.copy(minWidth = 0, minHeight = 0)
            val actions = measurables[2].measure(loose)
            val heading = measurables[0].measure(loose.copy(maxHeight = (constraints.maxHeight - actions.height).coerceAtLeast(0)))
            val body = measurables[1].measure(
                loose.copy(maxHeight = (constraints.maxHeight - actions.height - heading.height).coerceAtLeast(0))
            )
            val height = constraints.constrainHeight(maxOf(minimumHeight.roundToPx() - 2.dp.roundToPx(), heading.height + body.height + actions.height))
            layout(constraints.maxWidth, height) {
                heading.placeRelative(0, 0)
                body.placeRelative(0, heading.height)
                actions.placeRelative(0, height - actions.height)
            }
        }
    }
}

@Composable
internal expect fun GraphiteModalWindow(
    onDismissRequest: () -> Unit,
    content: @Composable () -> Unit,
)

@Composable
private fun DialogPreviewContent(
    layout: GraphiteDialogLayout = GraphiteDialogLayout.Centered,
    tone: GraphiteDialogTone = GraphiteDialogTone.Neutral,
    progress: Boolean = false,
) {
    GraphitePreview { colors ->
        GraphiteDialog(
            kicker = "Board",
            title = if (tone == GraphiteDialogTone.Warning) "Delete board?" else "Board details",
            closeContentDescription = "Close dialog",
            onDismissRequest = {},
            layout = layout,
            tone = tone,
            colors = colors,
            progress = progress,
            footer = {
                GraphiteButton("Cancel", {}, colors, variant = GraphiteButtonVariant.Text, enabled = !progress)
                GraphiteButton(
                    if (tone == GraphiteDialogTone.Warning) "Delete" else "Save",
                    {}, colors,
                    variant = if (tone == GraphiteDialogTone.Warning) GraphiteButtonVariant.Destructive else GraphiteButtonVariant.Primary,
                    loading = progress,
                )
            },
        ) {
            Text(if (tone == GraphiteDialogTone.Warning) "Review this action before continuing." else "Review the board details.")
        }
    }
}

@Preview(name = "Centered", widthDp = 390, heightDp = 844)
@Preview(name = "Centered - dark", widthDp = 390, heightDp = 844, uiMode = 0x20)
@Composable
private fun CenteredDialogPreview() {
    DialogPreviewContent()
}

@Preview(name = "Warning", widthDp = 390, heightDp = 844)
@Preview(name = "Warning - dark", widthDp = 390, heightDp = 844, uiMode = 0x20)
@Composable
private fun WarningDialogPreview() {
    DialogPreviewContent(tone = GraphiteDialogTone.Warning)
}

@Preview(name = "Bottom", widthDp = 390, heightDp = 844)
@Preview(name = "Bottom - dark", widthDp = 390, heightDp = 844, uiMode = 0x20)
@Composable
private fun BottomDialogPreview() {
    DialogPreviewContent(layout = GraphiteDialogLayout.Bottom)
}

@Preview(name = "Progress", widthDp = 390, heightDp = 844)
@Preview(name = "Progress - dark", widthDp = 390, heightDp = 844, uiMode = 0x20)
@Composable
private fun ProgressDialogPreview() {
    DialogPreviewContent(progress = true)
}

@Preview(name = "Large text", widthDp = 320, heightDp = 640, fontScale = 2f)
@Preview(name = "Wide", widthDp = 840, heightDp = 640)
@Composable
private fun AdaptiveDialogPreview() {
    DialogPreviewContent()
}
