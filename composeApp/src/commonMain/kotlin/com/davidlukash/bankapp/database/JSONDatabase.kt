package com.davidlukash.bankapp.database

import com.davidlukash.bankapp.BankCard
import com.davidlukash.bankapp.bankCardState
import com.davidlukash.bankapp.cardDao
import com.davidlukash.bankapp.categoryDao
import com.davidlukash.bankapp.database.entry.Transaction
import com.davidlukash.bankapp.entryDao
import com.davidlukash.bankapp.recurringOverrideDao
import com.davidlukash.bankapp.recurringTransactionDao
import com.davidlukash.bankapp.selectedCategoryDao
import com.davidlukash.bankapp.selectedRecurringCategoryDao
import kotlinx.serialization.Serializable
import kotlin.collections.contains

@Serializable
data class JSONDatabase(
    val entries: List<Transaction> = listOf(),
    val cards: List<BankCard> = listOf(),
    val categories: List<Category> = listOf(),
    val selectedCategories: List<SelectedCategory> = listOf(),
    val recurringTransactions: List<RecurringTransaction> = listOf(),
    val recurringOverrides: List<RecurringOverride> = listOf(),
    val selectedRecurringCategories: List<SelectedRecurringCategory> = listOf(),
) {
    suspend fun load() {
        entryDao.deleteAll()
        cardDao.deleteAll()
        categoryDao.deleteAll()
        selectedCategoryDao.deleteAll()
        recurringTransactionDao.deleteAll()
        recurringOverrideDao.deleteAll()
        selectedRecurringCategoryDao.deleteAll()

        cardDao.insertAll(
            cards
        )
        entryDao.insertAll(
            entries
        )
        categoryDao.insertAll(
            categories
        )
        selectedCategoryDao.insertAll(
            selectedCategories
        )
        recurringTransactionDao.insertAll(
            recurringTransactions
        )
        recurringOverrideDao.insertAll(
            recurringOverrides
        )
        selectedRecurringCategoryDao.insertAll(
            selectedRecurringCategories
        )

        if (!cards.contains(bankCardState.value))
            bankCardState.value = null
    }

    companion object {
        suspend fun create() = JSONDatabase(
            entries = entryDao.getAll(),
            cards = cardDao.getAllAsList(),
            categories = categoryDao.getAllAsList(),
            selectedCategories = selectedCategoryDao.getAll(),
            recurringTransactions = recurringTransactionDao.getAllAsList(),
            recurringOverrides = recurringOverrideDao.getAll(),
            selectedRecurringCategories = selectedRecurringCategoryDao.getAll()
        )
    }
}