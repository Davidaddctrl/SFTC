package com.davidlukash.bankapp.migrated.database

import com.davidlukash.bankapp.migrated.database.entities.Account
import com.davidlukash.bankapp.migrated.database.entities.Category
import com.davidlukash.bankapp.migrated.database.entities.RecurringOverride
import com.davidlukash.bankapp.migrated.database.entities.RecurringTransaction
import com.davidlukash.bankapp.migrated.database.entities.SelectedCategory
import com.davidlukash.bankapp.migrated.database.entities.SelectedRecurringCategory
import com.davidlukash.bankapp.migrated.database.entities.Transaction
import com.davidlukash.bankapp.legacy.database.repository.AccountRepository
import com.davidlukash.bankapp.legacy.database.repository.CategoryRepository
import com.davidlukash.bankapp.legacy.database.repository.RecurringOverrideRepository
import com.davidlukash.bankapp.legacy.database.repository.RecurringTransactionRepository
import com.davidlukash.bankapp.legacy.database.repository.SelectedCategoryRepository
import com.davidlukash.bankapp.legacy.database.repository.SelectedRecurringCategoryRepository
import com.davidlukash.bankapp.legacy.database.repository.TransactionRepository
import com.davidlukash.bankapp.legacy.ui.accountState
import kotlinx.serialization.Serializable
import kotlin.collections.contains

@Serializable
data class JSONDatabase(
    val transactions: List<Transaction> = listOf(),
    val accounts: List<Account> = listOf(),
    val categories: List<Category> = listOf(),
    val selectedCategories: List<SelectedCategory> = listOf(),
    val recurringTransactions: List<RecurringTransaction> = listOf(),
    val recurringOverrides: List<RecurringOverride> = listOf(),
    val selectedRecurringCategories: List<SelectedRecurringCategory> = listOf(),
) {
    suspend fun load(
        accountRepository: AccountRepository,
        transactionRepository: TransactionRepository,
        categoryRepository: CategoryRepository,
        selectedCategoryRepository: SelectedCategoryRepository,
        recurringTransactionRepository: RecurringTransactionRepository,
        recurringOverrideRepository: RecurringOverrideRepository,
        selectedRecurringCategoryRepository: SelectedRecurringCategoryRepository,
    ) {
        transactionRepository.deleteAll()
        accountRepository.deleteAll()
        categoryRepository.deleteAll()
        selectedCategoryRepository.deleteAll()
        recurringTransactionRepository.deleteAll()
        recurringOverrideRepository.deleteAll()
        selectedRecurringCategoryRepository.deleteAll()

        accountRepository.insertAll(
            accounts
        )
        transactionRepository.insertAll(
            transactions
        )
        categoryRepository.insertAll(
            categories
        )
        selectedCategoryRepository.insertAll(
            selectedCategories
        )
        recurringTransactionRepository.insertAll(
            recurringTransactions
        )
        recurringOverrideRepository.insertAll(
            recurringOverrides
        )
        selectedRecurringCategoryRepository.insertAll(
            selectedRecurringCategories
        )

        if (!accounts.contains(accountState.value))
            accountState.value = null
    }

    companion object {
        suspend fun create(
            accountRepository: AccountRepository,
            transactionRepository: TransactionRepository,
            categoryRepository: CategoryRepository,
            selectedCategoryRepository: SelectedCategoryRepository,
            recurringTransactionRepository: RecurringTransactionRepository,
            recurringOverrideRepository: RecurringOverrideRepository,
            selectedRecurringCategoryRepository: SelectedRecurringCategoryRepository,
        ) = JSONDatabase(
            transactions = transactionRepository.getAll(),
            accounts = accountRepository.getAll(),
            categories = categoryRepository.getAllAsList(),
            selectedCategories = selectedCategoryRepository.getAll(),
            recurringTransactions = recurringTransactionRepository.getAllAsList(),
            recurringOverrides = recurringOverrideRepository.getAll(),
            selectedRecurringCategories = selectedRecurringCategoryRepository.getAll(),
        )
    }
}