package com.davidlukash.bankapp.screens.calendar

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.davidlukash.bankapp.RecurringType
import com.davidlukash.bankapp.addRound
import com.davidlukash.bankapp.currentBankCard
import com.davidlukash.bankapp.database.RecurringTransaction
import com.davidlukash.bankapp.database.entry.Entry
import com.davidlukash.bankapp.database.entry.EntryType
import com.davidlukash.bankapp.entryDao
import com.davidlukash.bankapp.recurringOverrideDao
import com.davidlukash.bankapp.recurringTransactionDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

class CalendarScreenViewModel : ViewModel() {
    private val _transactionsState = MutableStateFlow<List<Entry>>(emptyList())
    val transactionsState: StateFlow<List<Entry>> = _transactionsState

    private val _recurringTransactionsState = MutableStateFlow<List<RecurringTransaction>>(emptyList())
    val recurringTransactionsState: StateFlow<List<RecurringTransaction>> = _recurringTransactionsState

    private val _thisTotal = MutableStateFlow(0.0)
    val thisTotal: StateFlow<Double> = _thisTotal

    private val _lastTotal = MutableStateFlow(0.0)
    val lastTotal: StateFlow<Double> = _lastTotal

    val currentDate = mutableStateOf(Clock.System.now().toLocalDateTime(TimeZone.Companion.currentSystemDefault()).date)

    fun fetchTransactions() {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                _transactionsState.value = entryDao.getByCardNameAndDate(currentBankCard!!.name, currentDate.value)

                val allRecurringTransactions = recurringTransactionDao.getByCardName(currentBankCard!!.name)
                val overridesMap =
                    recurringOverrideDao.getByCard(currentBankCard!!.name).groupBy { it.transaction_uuid }
                _lastTotal.value = 0.0
                entryDao.getBeforeDateByCardName(currentBankCard!!.name, currentDate.value).forEach { entry ->
                    _lastTotal.value = _lastTotal.value addRound (when (entry.type) {
                        EntryType.SPENT -> -1
                        EntryType.EARNED -> 1
                    } * entry.money)
                }
                val recurringTransactions = mutableListOf<RecurringTransaction>()
                val totaledTransactions = mutableListOf<RecurringTransaction>()
                allRecurringTransactions.forEach { transaction ->
                    if (currentDate.value >= transaction.date) {
                        val endDate = if (transaction.end_date_enabled) transaction.end_date else currentDate.value
                        val dates = RecurringType.Companion.generateRecurringDates(
                            transaction.recurring_type, transaction.date,
                            minOf(endDate, currentDate.value)
                        )
                        val overrides = (overridesMap[transaction.id] ?: emptyList()).filter {
                            it.date <= currentDate.value
                        }
                        val mappedOverrides = overrides.map {
                            it.date
                        }
                        val filteredDates = dates.filter { !mappedOverrides.contains(it) }
                        _lastTotal.value = _lastTotal.value addRound (when (transaction.type) {
                            EntryType.SPENT -> -1
                            EntryType.EARNED -> 1
                        } * transaction.money * filteredDates.size)
                        var currentDateHasOverride = false
                        overrides.forEach { override ->
                            if (override.date == currentDate.value) currentDateHasOverride = true
                            override.new_date?.takeIf { it > currentDate.value }?.let {
                                return@forEach
                            }
                            if ((override.enabled == false)) {
                                if ((override.new_date ?: override.date) == currentDate.value)
                                    recurringTransactions += transaction.copy(
                                        money = 0.0,
                                    )
                                return@forEach
                            }

                            val money = override.money ?: transaction.money

                            _lastTotal.value = _lastTotal.value addRound (when (transaction.type) {
                                EntryType.SPENT -> -1
                                EntryType.EARNED -> 1
                            } * money)

                            if ((override.new_date ?: override.date) == currentDate.value) {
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
                            if (transaction.end_date_enabled && transaction.end_date < currentDate.value) {
                                return@forEach
                            }
                            if (RecurringType.Companion.isMatchingRecurringType(
                                    transaction.recurring_type,
                                    transaction.date,
                                    currentDate.value
                                )
                            ) {
                                totaledTransactions.add(transaction)
                                recurringTransactions += transaction
                            }
                        }
                    }
                }
                this@CalendarScreenViewModel._recurringTransactionsState.value = recurringTransactions
                _thisTotal.value = _lastTotal.value
                _transactionsState.value.forEach { entry ->
                    _thisTotal.value = _thisTotal.value addRound (when (entry.type) {
                        EntryType.SPENT -> -1
                        EntryType.EARNED -> 1
                    } * entry.money)
                }
                totaledTransactions.forEach { transaction ->
                   _lastTotal.value = _lastTotal.value addRound (when (transaction.type) {
                        EntryType.SPENT -> 1
                        EntryType.EARNED -> -1
                    } * transaction.money)
                }
            }
        }
    }
}