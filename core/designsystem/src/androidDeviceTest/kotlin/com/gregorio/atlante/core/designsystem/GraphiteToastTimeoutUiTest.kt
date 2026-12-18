package com.gregorio.atlante.core.designsystem

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class GraphiteToastTimeoutUiTest {
    @Test
    fun android_honors_a_longer_accessibility_recommendation() = runComposeUiTest {
        verifyToastTimeout(recommendation = 60_000, expectedTimeout = 60_000)
    }

    @Test
    fun android_never_shortens_the_default_timeout() = runComposeUiTest {
        verifyToastTimeout(recommendation = 1_000, expectedTimeout = 4_000)
    }
}
