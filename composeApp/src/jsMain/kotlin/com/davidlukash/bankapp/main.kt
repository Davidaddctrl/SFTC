package com.davidlukash.bankapp

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.window.ComposeViewport
import com.davidlukash.bankapp.entry.Entry
import kotlinx.browser.window
import kotlinx.serialization.json.Json
import org.w3c.dom.Element
import org.w3c.dom.HTMLElement
import org.w3c.dom.svg.SVGEllipseElement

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
fun main() {
    window.document.onload = {
        println("ready")
        ComposeViewport(window.document.body!!) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Hola from JS")
            }
        }
    }
}