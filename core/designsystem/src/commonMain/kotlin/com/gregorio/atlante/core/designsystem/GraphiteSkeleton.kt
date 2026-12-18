package com.gregorio.atlante.core.designsystem

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.gregorio.atlante.core.designsystem.tokens.GraphiteColors

enum class GraphiteSkeletonShape { Line, Short, Row, Task }

@Composable
fun GraphiteSkeleton(
    shape: GraphiteSkeletonShape,
    colors: GraphiteColors,
    modifier: Modifier = Modifier,
    reducedMotion: Boolean = rememberGraphiteReducedMotion(),
) {
    val phase = if (reducedMotion) null else rememberInfiniteTransition(label = "Skeleton shimmer").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1_200, easing = LinearEasing), RepeatMode.Restart),
        label = "Skeleton phase",
    )
    val decorative = modifier.semantics { hideFromAccessibility() }
    when (shape) {
        GraphiteSkeletonShape.Line -> SkeletonBlock(256.dp, 14.dp, colors, phase, decorative)
        GraphiteSkeletonShape.Short -> SkeletonBlock(160.dp, 14.dp, colors, phase, decorative)
        GraphiteSkeletonShape.Row -> SkeletonBlock(320.dp, 45.dp, colors, phase, decorative)
        GraphiteSkeletonShape.Task -> Surface(
            modifier = decorative.width(300.dp).defaultMinSize(minHeight = 82.dp),
            shape = RoundedCornerShape(10.dp),
            color = colors.bgSurface,
            contentColor = colors.textPrimary,
            border = BorderStroke(1.dp, colors.borderDefault),
        ) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SkeletonBlock(84.dp, 10.dp, colors, phase)
                SkeletonBlock(268.dp, 14.dp, colors, phase)
                SkeletonBlock(160.dp, 14.dp, colors, phase)
            }
        }
    }
}

@Composable
private fun SkeletonBlock(
    width: Dp,
    height: Dp,
    colors: GraphiteColors,
    phase: State<Float>?,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.size(width, height).drawWithCache {
            val radius = CornerRadius(5.dp.toPx())
            onDrawWithContent {
                drawContent()
                if (phase != null) {
                    val center = (phase.value * 3f - 1f) * size.width
                    drawRoundRect(
                        brush = Brush.linearGradient(
                            listOf(colors.bgSubtle, colors.bgSurface, colors.bgSubtle),
                            start = Offset(center - size.width / 2f, 0f),
                            end = Offset(center + size.width / 2f, 0f),
                        ),
                        cornerRadius = radius,
                    )
                }
            }
        },
        shape = RoundedCornerShape(5.dp),
        color = colors.bgSubtle,
        content = {},
    )
}

@Preview(name = "Line")
@Preview(name = "Line - dark", uiMode = 0x20)
@Composable
private fun LineSkeletonPreview() {
    GraphitePreview { colors -> GraphiteSkeleton(GraphiteSkeletonShape.Line, colors, reducedMotion = true) }
}

@Preview(name = "Short")
@Preview(name = "Short - dark", uiMode = 0x20)
@Composable
private fun ShortSkeletonPreview() {
    GraphitePreview { colors -> GraphiteSkeleton(GraphiteSkeletonShape.Short, colors, reducedMotion = true) }
}

@Preview(name = "Row")
@Preview(name = "Row - dark", uiMode = 0x20)
@Composable
private fun RowSkeletonPreview() {
    GraphitePreview { colors -> GraphiteSkeleton(GraphiteSkeletonShape.Row, colors, reducedMotion = true) }
}

@Preview(name = "Task")
@Preview(name = "Task - dark", uiMode = 0x20)
@Composable
private fun TaskSkeletonPreview() {
    GraphitePreview { colors -> GraphiteSkeleton(GraphiteSkeletonShape.Task, colors, reducedMotion = true) }
}

@Preview(name = "Animated row")
@Preview(name = "Animated row - dark", uiMode = 0x20)
@Composable
private fun AnimatedSkeletonPreview() {
    GraphitePreview { colors -> GraphiteSkeleton(GraphiteSkeletonShape.Row, colors, reducedMotion = false) }
}
