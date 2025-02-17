package com.davidlukash.bankapp

import com.davidlukash.bankapp.database.Database
import kotlin.js.JsName

actual fun getDatabase(): Database {
    return WasmDatabase()
}

actual fun getAddressText(): String = "Unavailable"

actual suspend fun startServer() {
    throw Exception("Server is not available on WASM/JS")
}

actual suspend fun stopServer() {
    throw Exception("Server is not available on WASM/JS")
}

@JsName("formatN")
external fun formatN(number: Double): String

@JsName("formatGBP")
external fun formatGBP(number: Double): String

actual fun format(number: Double): String {
    return formatN(number)
}

actual fun formatMoney(money: Double): String {
    return formatGBP(money)
}