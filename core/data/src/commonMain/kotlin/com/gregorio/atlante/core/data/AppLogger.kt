package com.gregorio.atlante.core.data

import com.gregorio.atlante.core.domain.AppEvent
import com.gregorio.atlante.core.domain.AppLogger

object NoOpAppLogger : AppLogger {
    override fun log(event: AppEvent) = Unit
}

expect fun platformDevelopmentLogger(): AppLogger
