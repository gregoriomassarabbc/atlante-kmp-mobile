package com.gregorio.atlante.core.designsystem

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.gregorio.atlante.core.designsystem.tokens.GraphiteColors
import com.gregorio.atlante.core.designsystem.tokens.GraphiteTypography

enum class GraphiteSheetLayout { Side, Bottom }

@Composable
fun GraphiteSheet(
    kicker: String,
    title: String,
    closeContentDescription: String,
    onDismissRequest: () -> Unit,
    layout: GraphiteSheetLayout,
    colors: GraphiteColors,
    modifier: Modifier = Modifier,
    footer: @Composable RowScope.() -> Unit = {},
    content: @Composable ColumnScope.() -> Unit,
) {
    val side = layout == GraphiteSheetLayout.Side
    GraphiteModalFrame(onDismissRequest) {
        GraphiteOverlayPanel(
            modifier = modifier.align(if (side) Alignment.CenterStart else Alignment.BottomCenter)
                .then(if (side) Modifier.fillMaxHeight() else Modifier)
                .semantics { paneTitle = title },
            width = if (side) 450.dp else 390.dp,
            minimumHeight = if (side) 0.dp else 440.dp,
            radius = if (side) 0.dp else 14.dp,
            colors = colors,
            header = {
                Column(
                    Modifier.padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    GraphiteOverlayHeading(kicker, closeContentDescription, colors, true, onDismissRequest)
                    Text(title, color = colors.textPrimary, style = GraphiteTypography.headingPanel)
                }
            },
            bodyPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            sectionBorders = true,
            footer = footer,
            content = content,
        )
    }
}

@Composable
private fun SheetPreviewContent(layout: GraphiteSheetLayout) {
    GraphitePreview { colors ->
        GraphiteSheet(
            kicker = "Board",
            title = "Board details",
            closeContentDescription = "Close sheet",
            onDismissRequest = {},
            layout = layout,
            colors = colors,
            footer = {
                GraphiteButton("Cancel", {}, colors, variant = GraphiteButtonVariant.Text)
                GraphiteButton("Save", {}, colors)
            },
        ) {
            GraphiteTextField("Design review", {}, "Title", colors)
            GraphiteTextField("Review the board layout and card details.", {}, "Description", colors, multiline = true)
        }
    }
}

@Preview(name = "Side", widthDp = 840, heightDp = 640)
@Preview(name = "Side - dark", widthDp = 840, heightDp = 640, uiMode = 0x20)
@Composable
private fun SideSheetPreview() {
    SheetPreviewContent(GraphiteSheetLayout.Side)
}

@Preview(name = "Bottom", widthDp = 390, heightDp = 844)
@Preview(name = "Bottom - dark", widthDp = 390, heightDp = 844, uiMode = 0x20)
@Composable
private fun BottomSheetPreview() {
    SheetPreviewContent(GraphiteSheetLayout.Bottom)
}

@Preview(name = "Side - narrow", widthDp = 320, heightDp = 640)
@Preview(name = "Side - large text", widthDp = 390, heightDp = 640, fontScale = 2f)
@Composable
private fun NarrowSideSheetPreview() {
    SheetPreviewContent(GraphiteSheetLayout.Side)
}

@Preview(name = "Bottom - large text", widthDp = 320, heightDp = 640, fontScale = 2f)
@Composable
private fun LargeTextBottomSheetPreview() {
    SheetPreviewContent(GraphiteSheetLayout.Bottom)
}
