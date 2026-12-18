package com.gregorio.atlante.core.designsystem

import android.os.ParcelFileDescriptor
import android.provider.Settings
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.waitUntilAtLeastOneExists
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.test.platform.app.InstrumentationRegistry
import kotlin.test.Test
import kotlin.test.assertEquals
import com.gregorio.atlante.core.designsystem.tokens.GraphiteTokens

@OptIn(ExperimentalTestApi::class)
class GraphiteReducedMotionUiTest {
    @Test
    fun remove_animations_updates_an_already_visible_component() = runComposeUiTest {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val resolver = instrumentation.targetContext.contentResolver
        val original = Settings.Global.getFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
        fun setScale(scale: Float) {
            val command = "settings put global animator_duration_scale $scale"
            ParcelFileDescriptor.AutoCloseInputStream(instrumentation.uiAutomation.executeShellCommand(command)).use {
                it.readBytes()
            }
        }
        try {
            setScale(1f)
            setContent {
                Column {
                    Text(if (rememberGraphiteReducedMotion()) "Motion reduced" else "Motion animated")
                    GraphiteSkeleton(
                        GraphiteSkeletonShape.Line,
                        GraphiteTokens.lightColors,
                        modifier = Modifier.testTag("native_motion_skeleton"),
                    )
                }
            }
            mainClock.advanceTimeByFrame()
            waitUntilAtLeastOneExists(hasText("Motion animated"))
            setScale(0f)
            waitUntilAtLeastOneExists(hasText("Motion reduced"))
            mainClock.advanceTimeByFrame()
            mainClock.advanceTimeBy(1_200)
            val image = onNodeWithTag("native_motion_skeleton").captureToImage()
            assertEquals(GraphiteTokens.lightColors.bgSubtle, image.toPixelMap()[image.width / 2, image.height / 2])
            setScale(1f)
            waitUntilAtLeastOneExists(hasText("Motion animated"))
        } finally {
            setScale(original)
        }
    }
}
