package com.gregorio.atlante

import androidx.compose.ui.window.ComposeUIViewController

fun MainViewController(): platform.UIKit.UIViewController {
    recordHostViewCreated()
    return ComposeUIViewController { App() }
}
