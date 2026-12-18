package com.gregorio.atlante.core.designsystem

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class GraphiteToastTimeoutUiTest {
    @Test
    fun ios_keeps_four_seconds_regardless_of_android_timeout_recommendations() = runComposeUiTest {
        verifyToastTimeout(recommendation = 60_000, expectedTimeout = 4_000)
    }
}
