package com.davidlukash.bankapp.legacy.database.repository

import com.davidlukash.bankapp.legacy.addRound
import com.davidlukash.bankapp.migrated.database.RecurringType
import com.davidlukash.bankapp.migrated.database.TransactionType
import com.davidlukash.bankapp.migrated.database.entities.Account
import com.davidlukash.bankapp.migrated.database.entities.RecurringTransaction
import com.davidlukash.bankapp.migrated.database.entities.Transaction
import com.davidlukash.bankapp.legacy.ui.accountState
import kotlinx.datetime.LocalDate
import kotlin.collections.forEach

class TransactionHandlerRepository(
    val transactionRepository: TransactionRepository,
    val recurringTransactionRepository: RecurringTransactionRepository,
    val recurringOverrideRepository: RecurringOverrideRepository,
) {
    data class TransactionsResult(
        val transactions: List<Transaction>,
        val recurringTransactions: List<RecurringTransaction>,
        val thisTotal: Double,
        val lastTotal: Double,
    )

    suspend fun fetchTransactionsUntilDateWithTotal(currentDate: LocalDate, currentAccount: Account? = accountState.value): TransactionsResult {
        if (currentAccount == null) {
            return TransactionsResult(listOf(), listOf(), 0.0, 0.0)
        }
        val transactions = transactionRepository.getByCardNameAndDate(currentAccount.name, currentDate)

        val allRecurringTransactions = recurringTransactionRepository.getByCardNameAsList(currentAccount.name)
        val overridesMap =
            recurringOverrideRepository.getByAccountName(currentAccount.name).groupBy { it.transaction_uuid }
        var lastTotal = 0.0
        transactionRepository.getBeforeDateByCardName(currentAccount.name, currentDate).forEach { entry ->
            lastTotal = lastTotal addRound (when (entry.type) {
                TransactionType.SPENT -> -1
                TransactionType.EARNED -> 1
            } * entry.money)
        }
        val recurringTransactions = mutableListOf<RecurringTransaction>()
        val totaledTransactions = mutableListOf<RecurringTransaction>()
        allRecurringTransactions.forEach { transaction ->
            if (currentDate >= transaction.date) {
                val endDate = if (transaction.end_date_enabled) transaction.end_date else currentDate
                val dates = RecurringType.Companion.generateRecurringDates(
                    transaction.recurring_type, transaction.date,
                    minOf(endDate, currentDate)
                )
                val overrides = (overridesMap[transaction.id] ?: emptyList()).filter {
                    it.date <= currentDate
                }
                val mappedOverrides = overrides.map {
                    it.date
                }
                val filteredDates = dates.filter { !mappedOverrides.contains(it) }
                lastTotal = lastTotal addRound (when (transaction.type) {
                    TransactionType.SPENT -> -1
                    TransactionType.EARNED -> 1
                } * transaction.money * filteredDates.size)
                var currentDateHasOverride = false
                overrides.forEach { override ->
                    if (override.date == currentDate) currentDateHasOverride = true
                    if ((override.enabled == false)) {
                        if (override.date == currentDate)
                            recurringTransactions += transaction.copy(
                                money = 0.0,
                            )
                        return@forEach
                    }

                    val money = override.money ?: transaction.money

                    lastTotal = lastTotal addRound (when (transaction.type) {
                        TransactionType.SPENT -> -1
                        TransactionType.EARNED -> 1
                    } * money)

                    if (override.date == currentDate) {
                        totaledTransactions.add(
                            transaction.copy(
                                money = money,
                            )
                        )
                        recurringTransactions += transaction.copy(
                            money = money,
                        )
                        currentDateHasOverride = true
                    }
                }
                if (!currentDateHasOverride) {
                    if (transaction.end_date_enabled && transaction.end_date < currentDate) {
                        return@forEach
                    }
                    if (RecurringType.Companion.isMatchingRecurringType(
                            transaction.recurring_type,
                            transaction.date,
                            currentDate
                        )
                    ) {
                        totaledTransactions.add(transaction)
                        recurringTransactions += transaction
                    }
                }
            }
        }
        var thisTotal = lastTotal
        transactions.forEach { entry ->
            thisTotal = thisTotal addRound (when (entry.type) {
                TransactionType.SPENT -> -1
                TransactionType.EARNED -> 1
            } * entry.money)
        }
        totaledTransactions.forEach { transaction ->
            lastTotal = lastTotal addRound (when (transaction.type) {
                TransactionType.SPENT -> 1
                TransactionType.EARNED -> -1
            } * transaction.money)
        }
        return TransactionsResult(
            transactions = transactions,
            recurringTransactions = recurringTransactions,
            thisTotal = thisTotal,
            lastTotal = lastTotal,
        )
    }
}