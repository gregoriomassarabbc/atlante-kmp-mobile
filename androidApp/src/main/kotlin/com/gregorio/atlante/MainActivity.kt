package com.gregorio.atlante

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        val showGallery = BuildConfig.DEBUG && intent.getBooleanExtra("designSystemGallery", false)
        enableEdgeToEdge(
            statusBarStyle = if (showGallery) SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT)
                else SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = if (showGallery) SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT)
                else SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        val host = application as AtlanteApplication
        // Restore configuration changes, but not navigation from a previous process.
        super.onCreate(savedInstanceState.takeIf { host.hasCreatedActivity })
        host.hasCreatedActivity = true
        recordHostViewCreated()

        setContent {
            App(showDesignSystemGallery = showGallery)
        }
    }
}
