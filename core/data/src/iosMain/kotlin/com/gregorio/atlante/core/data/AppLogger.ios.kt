package com.gregorio.atlante.core.data

import com.gregorio.atlante.core.domain.AppLogger
import platform.Foundation.NSLog

actual fun platformDevelopmentLogger(): AppLogger =
    AppLogger { NSLog(it.name) }
