package com.gregorio.atlante.core.designsystem

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.*
import androidx.compose.ui.test.v2.runComposeUiTest
import com.gregorio.atlante.core.designsystem.tokens.GraphiteTokens
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

@OptIn(ExperimentalTestApi::class)
class GraphiteSkeletonUiTest {
    @Test
    fun shimmer_repeats_at_1200ms_and_reduced_motion_immediately_freezes_the_base() = runComposeUiTest {
        mainClock.autoAdvance = false
        val reduced = mutableStateOf(false)
        val colors = GraphiteTokens.lightColors
        setContent {
            GraphiteSkeleton(
                GraphiteSkeletonShape.Line,
                colors,
                // A decorative placeholder deliberately has no accessible name.
                modifier = Modifier.testTag("sample_skeleton"),
                reducedMotion = reduced.value,
            )
        }
        mainClock.advanceTimeByFrame()
        val skeleton = onNodeWithTag("sample_skeleton")
        fun centerColor() = skeleton.captureToImage().let {
            it.toPixelMap()[it.width / 2, it.height / 2]
        }
        val beginning = centerColor()
        assertEquals(colors.bgSubtle, beginning)
        mainClock.advanceTimeBy(600)
        val highlight = centerColor()
        assertNotEquals(beginning, highlight)
        mainClock.advanceTimeBy(600)
        assertEquals(beginning, centerColor())
        runOnIdle { reduced.value = true }
        mainClock.advanceTimeByFrame()
        assertEquals(colors.bgSubtle, centerColor())
        mainClock.advanceTimeBy(2_400)
        assertEquals(colors.bgSubtle, centerColor())
    }
}
