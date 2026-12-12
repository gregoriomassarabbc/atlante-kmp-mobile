package com.gregorio.atlante.core.domain

enum class AppEvent {
    APP_STARTED, HOST_VIEW_CREATED, NAVIGATION_OPENED, NAVIGATION_RETURNED
}

fun interface AppLogger {
    fun log(event: AppEvent)
}
