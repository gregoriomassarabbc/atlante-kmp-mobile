package com.gregorio.atlante.core.designsystem

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalAccessibilityManager

@Composable
internal actual fun graphiteSuccessToastTimeoutMillis(): Long =
    LocalAccessibilityManager.current?.calculateRecommendedTimeoutMillis(
        originalTimeoutMillis = 4_000,
        containsIcons = true,
        containsText = true,
        containsControls = true,
    )?.coerceAtLeast(4_000) ?: 4_000
