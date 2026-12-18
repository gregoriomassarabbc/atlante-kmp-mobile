package com.gregorio.atlante.core.designsystem

import androidx.compose.material3.Text
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSNotificationCenter
import platform.UIKit.UIAccessibilityReduceMotionStatusDidChangeNotification
import kotlin.test.Test
import kotlin.test.assertEquals
import com.gregorio.atlante.core.designsystem.tokens.GraphiteTokens

@OptIn(ExperimentalTestApi::class, ExperimentalForeignApi::class)
class GraphiteReducedMotionUiTest {
    @Test
    fun reduce_motion_notification_updates_the_visible_preference() = runComposeUiTest {
        mainClock.autoAdvance = false
        var platformPreference = false
        val center = NSNotificationCenter.defaultCenter
        setContent {
            val reduced = rememberIosReducedMotion(readPreference = { platformPreference })
            Column {
                Text(if (reduced) "Motion reduced" else "Motion animated")
                GraphiteSkeleton(
                    GraphiteSkeletonShape.Line,
                    GraphiteTokens.lightColors,
                    modifier = Modifier.testTag("native_motion_skeleton"),
                    reducedMotion = reduced,
                )
            }
        }
        mainClock.advanceTimeByFrame()
        onNodeWithText("Motion animated").assertExists()
        runOnIdle {
            platformPreference = true
            center.postNotificationName(UIAccessibilityReduceMotionStatusDidChangeNotification, `object` = null)
        }
        mainClock.advanceTimeByFrame()
        onNodeWithText("Motion reduced").assertExists()
        mainClock.advanceTimeBy(1_200)
        val image = onNodeWithTag("native_motion_skeleton").captureToImage()
        assertEquals(GraphiteTokens.lightColors.bgSubtle, image.toPixelMap()[image.width / 2, image.height / 2])
        runOnIdle {
            platformPreference = false
            center.postNotificationName(UIAccessibilityReduceMotionStatusDidChangeNotification, `object` = null)
        }
        mainClock.advanceTimeByFrame()
        onNodeWithText("Motion animated").assertExists()
    }
}
