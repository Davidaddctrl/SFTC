package com.davidlukash.bankapp

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import com.davidlukash.bankapp.entry.Entry
import kotlinx.browser.window
import kotlinx.serialization.json.Json

val json = Json {
    prettyPrint = true
    ignoreUnknownKeys = true
}

actual fun getEntries(): List<Entry> {
    val jsonEntries = window.localStorage.getItem("entries") ?: "[]"
    val entries = json.decodeFromString<List<Entry>>(jsonEntries)
    return entries
}

actual fun overwriteEntries(entries: List<Entry>) {
    window.localStorage.setItem("entries", Json.encodeToString(entries))
}

actual fun getCards(): List<BankCard> {
    val jsonCards = window.localStorage.getItem("cards") ?: "[]"
    val cards = json.decodeFromString<List<BankCard>>(jsonCards)
    return cards
}

actual fun overwriteCards(cards: List<BankCard>) {
    window.localStorage.setItem("cards", Json.encodeToString(cards))
}


@OptIn(ExperimentalComposeUiApi::class)
suspend fun main() {
    ComposeViewport("body") {
        App()
    }
}