package com.davidlukash.bankapp

enum class Platform {
    WINDOWS,
    LINUX,
    ANDROID,
    UNKNOWN,
}

expect fun getPlatform(): Platform
