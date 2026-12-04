package com.gregorio.atlante

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
