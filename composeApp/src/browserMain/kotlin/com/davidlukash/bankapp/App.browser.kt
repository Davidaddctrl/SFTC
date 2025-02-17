package com.davidlukash.bankapp

import com.davidlukash.bankapp.entry.Entry
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json

expect fun getEntries(): List<Entry>

expect fun overwriteEntries(entries: List<Entry>)

expect fun getCards(): List<BankCard>

expect fun overwriteCards(cards: List<BankCard>)

actual inline fun dispatchIO(crossinline code: suspend () -> Unit) {
    // Launch a coroutine in GlobalScope (or another scope if needed)
    GlobalScope.launch {
        // Execute the suspending code inside the coroutine
        code()
    }
}