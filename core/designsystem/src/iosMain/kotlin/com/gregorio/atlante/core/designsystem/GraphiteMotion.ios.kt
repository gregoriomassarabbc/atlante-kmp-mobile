package com.gregorio.atlante.core.designsystem

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSNotificationCenter
import platform.Foundation.NSOperationQueue
import platform.UIKit.UIAccessibilityIsReduceMotionEnabled
import platform.UIKit.UIAccessibilityReduceMotionStatusDidChangeNotification

@OptIn(ExperimentalForeignApi::class)
@Composable
actual fun rememberGraphiteReducedMotion(): Boolean = rememberIosReducedMotion()

@OptIn(ExperimentalForeignApi::class)
@Composable
internal fun rememberIosReducedMotion(
    readPreference: () -> Boolean = { UIAccessibilityIsReduceMotionEnabled() },
): Boolean {
    var reducedMotion by remember(readPreference) { mutableStateOf(readPreference()) }
    DisposableEffect(readPreference) {
        val center = NSNotificationCenter.defaultCenter
        val observer = center.addObserverForName(
            UIAccessibilityReduceMotionStatusDidChangeNotification,
            `object` = null,
            queue = NSOperationQueue.mainQueue,
        ) { reducedMotion = readPreference() }
        reducedMotion = readPreference()
        onDispose { center.removeObserver(observer) }
    }
    return reducedMotion
}
