package com.gregorio.atlante.core.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import atlante.core.designsystem.generated.resources.Res
import com.gregorio.atlante.core.designsystem.tokens.GraphiteColors
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.decodeToImageVector
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class, ExperimentalResourceApi::class)
class GraphiteIconAppearanceUiTest {
    @Test
    fun native_icons_retain_figma_stroke_landmarks_gaps_and_system_theme_paint() = runComposeUiTest {
        lateinit var colors: GraphiteColors
        val explicitDark = mutableStateOf(false)
        val darkVectors = runBlocking {
            GraphiteIcon.entries.associateWith { icon ->
                val file = when (icon) {
                    GraphiteIcon.Board -> "ic_board"
                    GraphiteIcon.Eye -> "ic_eye"
                    GraphiteIcon.Warning -> "ic_warning"
                    GraphiteIcon.Close -> "ic_close"
                }
                Res.readBytes("drawable-dark/$file.xml").decodeToImageVector(Density(3f))
            }
        }
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(3f)) {
                GraphiteTheme(explicitDark.value || isSystemInDarkTheme()) { palette ->
                    colors = palette
                    Surface(color = palette.bgCanvas) {
                        Column {
                            for (icon in GraphiteIcon.entries) {
                                if (explicitDark.value) {
                                    Icon(darkVectors.getValue(icon), icon.name, tint = Color.Unspecified)
                                } else GraphiteIcon(icon, icon.name)
                            }
                        }
                    }
                }
            }
        }
        val strokes = mapOf(
            GraphiteIcon.Board to listOf(Offset(9f, 3f), Offset(6.75f, 8f), Offset(11.25f, 8f)),
            GraphiteIcon.Eye to listOf(Offset(9f, 3.75f), Offset(9f, 6.75f), Offset(6.75f, 9f)),
            GraphiteIcon.Warning to listOf(Offset(9f, 8f), Offset(9f, 12.75f), Offset(9f, 15.75f)),
            GraphiteIcon.Close to listOf(Offset(4.5f, 4.5f), Offset(9f, 9f), Offset(13.5f, 4.5f)),
        )
        val gaps = mapOf(
            GraphiteIcon.Board to Offset(9f, 9f),
            GraphiteIcon.Eye to Offset(9f, 9f),
            GraphiteIcon.Warning to Offset(6f, 11f),
            GraphiteIcon.Close to Offset(9f, 4.5f),
        )
        for (darkAssets in listOf(false, true)) {
            runOnIdle { explicitDark.value = darkAssets }
            for (icon in GraphiteIcon.entries) {
                val pixels = onNodeWithContentDescription(icon.name).captureToImage().toPixelMap()
                val paint = when (icon) {
                    GraphiteIcon.Board -> colors.textPrimary
                    GraphiteIcon.Warning -> colors.feedbackDanger
                    else -> colors.textMuted
                }
                for (point in strokes.getValue(icon)) {
                    val x = (point.x / 18f * pixels.width).roundToInt()
                    val y = (point.y / 18f * pixels.height).roundToInt()
                    assertTrue(
                        (x - 1..x + 1).any { px -> (y - 1..y + 1).any { py -> pixels[px, py].near(paint) } },
                        "$icon stroke at $point: expected $paint, center ${pixels[x, y]}",
                    )
                }
                val gap = gaps.getValue(icon)
                assertTrue(
                    pixels[(gap.x / 18f * pixels.width).roundToInt(), (gap.y / 18f * pixels.height).roundToInt()].near(colors.bgCanvas),
                    "$icon source gap must remain unfilled",
                )
            }
            println("Verified ${if (darkAssets) "explicit dark assets" else "system-qualified icons"} on ${colors.bgCanvas}")
        }
    }

    private fun Color.near(other: Color) =
        abs(red - other.red) < 0.03f && abs(green - other.green) < 0.03f &&
            abs(blue - other.blue) < 0.03f && abs(alpha - other.alpha) < 0.03f
}
