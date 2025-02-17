package com.davidlukash.bankapp

enum class Platform {
    WINDOWS,
    LINUX,
    ANDROID,
    WASM_JS,
    UNKNOWN,
}

expect fun getPlatform(): Platform
