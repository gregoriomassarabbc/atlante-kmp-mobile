package com.gregorio.atlante

import androidx.compose.ui.window.ComposeUIViewController

fun MainViewController(): platform.UIKit.UIViewController = MainViewController(false)

fun MainViewController(showDesignSystemGallery: Boolean): platform.UIKit.UIViewController {
    recordHostViewCreated()
    return ComposeUIViewController { App(showDesignSystemGallery) }
}
