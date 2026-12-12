package com.gregorio.atlante

import android.app.Application

class AtlanteApplication : Application() {
    internal var hasCreatedActivity = false

    override fun onCreate() {
        super.onCreate()
        initializeApplication(BuildConfig.DEBUG)
    }
}
