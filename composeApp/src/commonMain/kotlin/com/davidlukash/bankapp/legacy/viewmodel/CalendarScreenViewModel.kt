package com.davidlukash.bankapp.legacy.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.davidlukash.bankapp.legacy.categoryDao
import com.davidlukash.bankapp.migrated.database.entities.RecurringTransaction
import com.davidlukash.bankapp.migrated.database.entities.Transaction
import com.davidlukash.bankapp.migrated.repositories.RecurringOverrideRepository
import com.davidlukash.bankapp.migrated.repositories.RecurringTransactionRepository
import com.davidlukash.bankapp.migrated.repositories.TransactionHandlerRepository
import com.davidlukash.bankapp.migrated.repositories.TransactionRepository
import com.davidlukash.bankapp.legacy.db
import com.davidlukash.bankapp.legacy.selectedCategoryDao
import com.davidlukash.bankapp.legacy.selectedRecurringCategoryDao
import com.davidlukash.bankapp.legacy.transactionDao
import com.davidlukash.bankapp.legacy.ui.accountState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import java.util.UUID

class CalendarScreenViewModel : ViewModel() {
    private val _transactionsState = MutableStateFlow<List<Transaction>>(emptyList())
    val transactionsState: StateFlow<List<Transaction>> = _transactionsState

    private val _recurringTransactionsState = MutableStateFlow<List<RecurringTransaction>>(emptyList())
    val recurringTransactionsState: StateFlow<List<RecurringTransaction>> = _recurringTransactionsState

    private val _thisTotal = MutableStateFlow(0.0)
    val thisTotal: StateFlow<Double> = _thisTotal

    private val _lastTotal = MutableStateFlow(0.0)
    val lastTotal: StateFlow<Double> = _lastTotal

    val currentDate = mutableStateOf(Clock.System.now().toLocalDateTime(TimeZone.Companion.currentSystemDefault()).date)

    private val transactionRepository = TransactionRepository(db.transactionDao())
    private val recurringTransactionRepository = RecurringTransactionRepository(db.recurringTransactionDao())
    private val recurringOverrideRepository = RecurringOverrideRepository(db.recurringOverrideDao())

    private val transactionHandlerRepository = TransactionHandlerRepository(
        transactionRepository = transactionRepository,
        recurringTransactionRepository = recurringTransactionRepository,
        recurringOverrideRepository = recurringOverrideRepository
    )

    suspend fun _fetchTransactions() {
        withContext(Dispatchers.IO) {
            val response = transactionHandlerRepository.fetchTransactionsUntilDateWithTotal(currentDate.value,
                accountState.value!!
            )
            _transactionsState.value = response.transactions
            _recurringTransactionsState.value = response.recurringTransactions
            _thisTotal.value = response.thisTotal
            _lastTotal.value = response.lastTotal
        }
    }

    fun fetchTransactions() {
        viewModelScope.launch {
            _fetchTransactions()
        }
    }

    fun getAllCategories() = categoryDao.getAll()

    fun getSelectedCategoriesByTransactionUUID(uuid: UUID) = selectedCategoryDao.getByTransactionUUID(uuid)

    fun getSelectedRecurringCategoriesByTransactionUUID(uuid: UUID) = selectedRecurringCategoryDao.getByTransactionUUID(uuid)

    fun deleteTransactions(transaction: Transaction) {
        viewModelScope.launch {
            transactionDao.delete(transaction)
            _fetchTransactions()
        }
    }
}