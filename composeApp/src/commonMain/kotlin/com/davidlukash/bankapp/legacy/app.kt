package com.davidlukash.bankapp.legacy

import androidx.navigation.NavHostController
import com.davidlukash.bankapp.getDatabase
import com.davidlukash.bankapp.migrated.database.entities.Settings
import com.davidlukash.bankapp.legacy.database.repository.SettingsRepository
import com.davidlukash.bankapp.legacy.ui.screens
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.datetime.format.char
import kotlinx.serialization.json.Json
import java.math.BigDecimal

val db = getDatabase()

/**
 * Runs the given suspend function on the IO dispatcher.
 */
inline fun dispatchIO(crossinline code: suspend () -> Unit) {
    CoroutineScope(Dispatchers.IO).launch {
        code()
    }
}

infix fun Number.addRound(other: Number): Double = (
        BigDecimal(other.toDouble()) +
                BigDecimal(this.toDouble())
        ).toDouble()

//The date format is needed for the calendar and transaction screens
val dateFormat = LocalDate.Format {
    dayOfMonth()
    char('/')
    monthNumber()
    char('/')
    year()
}

lateinit var navController: NavHostController // This is global because all the screens need to access it

val categoryDao = db.categoryDao()
val transactionDao = db.transactionDao()
val selectedCategoryDao = db.selectedCategoryDao()
val recurringTransactionDao = db.recurringTransactionDao()
val selectedRecurringCategoryDao = db.selectedRecurringCategoryDao()
val recurringOverrideDao = db.recurringOverrideDao()


fun init() {
    screens.forEach { screen ->
        screen.initialize()
    }
    val settingsRepository = SettingsRepository(db.settingsDao())
    CoroutineScope(Dispatchers.IO).launch {
        if (settingsRepository.getObject() == null)
            settingsRepository.insert(
                Settings()
            )
    }
}

val client = HttpClient(CIO) {
    install(ContentNegotiation) {
        json(Json {
            prettyPrint = false
            ignoreUnknownKeys = true
        })
    }
}