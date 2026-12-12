package com.gregorio.atlante.core.data

import android.util.Log
import com.gregorio.atlante.core.domain.AppLogger

actual fun platformDevelopmentLogger(): AppLogger =
    AppLogger { Log.i("Atlante", it.name) }
