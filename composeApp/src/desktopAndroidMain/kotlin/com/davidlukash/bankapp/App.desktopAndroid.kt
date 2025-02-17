package com.davidlukash.bankapp

import com.davidlukash.bankapp.entry.Entry
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.uuid.ExperimentalUuidApi

actual val client = HttpClient(CIO) {
    install(ContentNegotiation) {
        json()
    }
}

actual inline fun dispatchIO(crossinline code: suspend () -> Unit) {
//    AlertManager.openBasicMessageDialog(
//        "Please Wait",
//        "Please Wait running code",
//        hasDismiss = true
//    )
    CoroutineScope(Dispatchers.IO).launch {
        code()
//        AlertManager.close()
    }
}

@OptIn(ExperimentalUuidApi::class)
fun Entry.toData() = DataEntry(money, description, type, date, cardName, id)

fun BankCard.toData() = DataBankCard(name)