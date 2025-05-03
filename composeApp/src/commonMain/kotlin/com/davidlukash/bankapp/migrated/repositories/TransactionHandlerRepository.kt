package com.davidlukash.bankapp.migrated.repositories

import com.davidlukash.bankapp.migrated.database.RecurringType
import com.davidlukash.bankapp.migrated.database.TransactionType
import com.davidlukash.bankapp.migrated.database.entities.Account
import com.davidlukash.bankapp.migrated.database.entities.RecurringTransaction
import com.davidlukash.bankapp.migrated.database.entities.Transaction
import com.davidlukash.bankapp.migrated.ui.addRound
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

    suspend fun fetchTransactionsUntilDateWithTotal(currentDate: LocalDate, currentAccount: Account): TransactionsResult {
        val transactions = transactionRepository.getByCardNameAndDate(currentAccount.name, currentDate)

        val allRecurringTransactions = recurringTransactionRepository.getByCardNameAsList(currentAccount.name)
        val overridesMap =
            recurringOverrideRepository.getByAccountName(currentAccount.name).groupBy { it.transaction_uuid }
        var lastTotal = 0.0
        transactionRepository.getBeforeDateByCardName(currentAccount.name, currentDate).forEach { transaction ->
            lastTotal = lastTotal addRound (when (transaction.type) {
                TransactionType.SPENT -> -1
                TransactionType.EARNED -> 1
            } * transaction.money)
        }
        val recurringTransactions = mutableListOf<RecurringTransaction>()
        val totalingTransactions = mutableListOf<RecurringTransaction>()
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
                    val money = override.money ?: transaction.money

                    if (override.enabled != false && override.date != currentDate)
                        lastTotal = lastTotal addRound (when (transaction.type) {
                            TransactionType.SPENT -> -1
                            TransactionType.EARNED -> 1
                        } * money)

                    if (override.date == currentDate) {
                        recurringTransactions += transaction.copy(
                            money = money,
                        )
                        currentDateHasOverride = true
                    }
                    if ((override.enabled == false)) {
                        return@forEach
                    }

                    if (override.date == currentDate) {
                        totalingTransactions.add(
                            transaction.copy(
                                money = money,
                            )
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
                        totalingTransactions.add(transaction)
                        recurringTransactions += transaction
                    }
                }
            }
        }
        var thisTotal = lastTotal
        transactions.forEach { transaction ->
            thisTotal = thisTotal addRound (when (transaction.type) {
                TransactionType.SPENT -> -1
                TransactionType.EARNED -> 1
            } * transaction.money)
        }
        totalingTransactions.forEach { transaction ->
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