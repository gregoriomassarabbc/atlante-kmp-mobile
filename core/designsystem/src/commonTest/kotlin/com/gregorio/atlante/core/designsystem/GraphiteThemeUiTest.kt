package com.gregorio.atlante.core.designsystem

import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import com.gregorio.atlante.core.designsystem.tokens.GraphiteTokens
import com.gregorio.atlante.core.designsystem.tokens.GraphiteTypography
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class GraphiteThemeUiTest {
    @Test
    fun theme_updates_colors_without_replacing_platform_text_scale() = runComposeUiTest {
        val dark = mutableStateOf(false)
        var observedColors = GraphiteTokens.darkColors
        var observedStyle = GraphiteTypography.captionDefault
        var observedScale = 0f
        setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale = 2f)) {
                GraphiteTheme(darkTheme = dark.value) { colors ->
                    val style = LocalTextStyle.current
                    val scale = LocalDensity.current.fontScale
                    SideEffect {
                        observedColors = colors
                        observedStyle = style
                        observedScale = scale
                    }
                }
            }
        }
        runOnIdle {
            assertEquals(GraphiteTokens.lightColors, observedColors)
            assertEquals(observedColors.textPrimary, observedStyle.color)
            assertEquals(GraphiteTypography.bodyDefault.fontSize, observedStyle.fontSize)
            assertEquals(GraphiteTypography.bodyDefault.lineHeight, observedStyle.lineHeight)
            assertEquals(GraphiteTypography.bodyDefault.fontFamily, observedStyle.fontFamily)
            assertEquals(2f, observedScale)
            dark.value = true
        }
        runOnIdle {
            assertEquals(GraphiteTokens.darkColors, observedColors)
            assertEquals(observedColors.textPrimary, observedStyle.color)
            assertEquals(2f, observedScale)
        }
    }
}
