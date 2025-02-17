package com.davidlukash.bankapp

import io.ktor.client.HttpClient
import io.ktor.client.engine.js.Js
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json

actual val client = HttpClient(Js) {
    install(ContentNegotiation) {
        json()
    }
}