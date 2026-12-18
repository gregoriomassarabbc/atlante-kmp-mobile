package com.gregorio.atlante.core.designsystem

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.*
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.gregorio.atlante.core.designsystem.tokens.GraphiteTokens
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class GraphiteSheetUiTest {
    @Test
    fun side_fills_safe_area_height_and_tracks_the_leading_edge_in_both_directions() = runComposeUiTest {
        val direction = mutableStateOf(LayoutDirection.Ltr)
        var panel = Rect.Zero
        var safeArea = Rect.Zero
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides direction.value) {
                GraphiteSheet(
                    "Caller kicker", "Caller sheet", "Close sheet", {},
                    GraphiteSheetLayout.Side, GraphiteTokens.lightColors,
                    modifier = Modifier.width(240.dp).onGloballyPositioned { panel = it.boundsInRoot() },
                ) {
                    val insets = WindowInsets.safeDrawing
                    val density = LocalDensity.current
                    val layoutDirection = LocalLayoutDirection.current
                    SideEffect {
                        safeArea = Rect(
                            insets.getLeft(density, layoutDirection).toFloat(),
                            insets.getTop(density).toFloat(),
                            insets.getRight(density, layoutDirection).toFloat(),
                            insets.getBottom(density).toFloat(),
                        )
                    }
                    Text("Caller content")
                }
            }
        }
        for (next in listOf(LayoutDirection.Ltr, LayoutDirection.Rtl)) {
            runOnIdle { direction.value = next }
            val window = onNode(isDialog()).fetchSemanticsNode().boundsInRoot
            runOnIdle {
                assertTrue(abs(panel.top - (window.top + safeArea.top)) <= 1f, "$next top: panel=$panel window=$window insets=$safeArea")
                assertTrue(abs(panel.bottom - (window.bottom - safeArea.bottom)) <= 1f, "$next bottom: panel=$panel window=$window insets=$safeArea")
                if (next == LayoutDirection.Ltr) {
                    assertTrue(abs(panel.left - (window.left + safeArea.left)) <= 1f, "$next start: panel=$panel window=$window insets=$safeArea")
                } else {
                    assertTrue(abs(panel.right - (window.right - safeArea.right)) <= 1f, "$next start: panel=$panel window=$window insets=$safeArea")
                }
            }
        }
    }

    @Test
    fun ordinary_sheets_ignore_interior_taps_and_dismiss_via_escape_scrim_and_close() = runComposeUiTest {
        val shown = mutableStateOf(true)
        val layout = mutableStateOf(GraphiteSheetLayout.Side)
        var dismissals = 0
        setContent {
            if (shown.value) {
                GraphiteSheet(
                    "Caller kicker", "Caller sheet", "Close sheet",
                    { dismissals++; shown.value = false }, layout.value, GraphiteTokens.darkColors,
                    modifier = Modifier.width(240.dp),
                ) { Text("Caller content") }
            }
        }
        onNodeWithText("Caller content").performTouchInput { click(center) }
        onNodeWithText("Caller sheet").assertExists()
        onNode(isDialog()).performKeyInput { pressKey(Key.Escape) }
        onNodeWithText("Caller sheet").assertDoesNotExist()
        runOnIdle { shown.value = true; layout.value = GraphiteSheetLayout.Bottom }
        onNode(isDialog()).performTouchInput { click(topLeft + Offset(2f, 2f)) }
        onNodeWithText("Caller sheet").assertDoesNotExist()
        runOnIdle { shown.value = true }
        onNodeWithContentDescription("Close sheet").performClick()
        onNodeWithText("Caller sheet").assertDoesNotExist()
        runOnIdle { assertEquals(3, dismissals) }
    }
}
