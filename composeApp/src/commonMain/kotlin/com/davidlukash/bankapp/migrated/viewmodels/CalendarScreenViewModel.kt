package com.davidlukash.bankapp.migrated.viewmodels

import androidx.lifecycle.viewModelScope
import com.davidlukash.bankapp.database
import com.davidlukash.bankapp.migrated.database.entities.Account
import com.davidlukash.bankapp.migrated.database.entities.Category
import com.davidlukash.bankapp.migrated.database.entities.RecurringTransaction
import com.davidlukash.bankapp.migrated.database.entities.Transaction
import com.davidlukash.bankapp.migrated.repositories.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

class CalendarScreenViewModel : BaseViewModel() {
    private val _snackbarChannel = Channel<String>(Channel.UNLIMITED)
    val snackbarFlow = _snackbarChannel.receiveAsFlow()

    private val _currentDate = MutableStateFlow(
        Clock.System.now().toLocalDateTime(
            TimeZone.currentSystemDefault()
        ).date
    )
    val currentDate: StateFlow<LocalDate> = _currentDate

    fun changeDate(newDate: LocalDate) {
        viewModelScope.launch {
            _currentDate.emit(newDate)
        }
    }

    val accountRepository = AccountRepository(database.accountDao())

    val allAccountsFlow = accountRepository.getAll()

    fun showSnackbar(message: String) {
        viewModelScope.launch {
            _snackbarChannel.send(message)
        }
    }

    val transactionRepository = TransactionRepository(database.transactionDao())
    val recurringTransactionRepository = RecurringTransactionRepository(database.recurringTransactionDao())
    val recurringOverrideRepository = RecurringOverrideRepository(database.recurringOverrideDao())
    val transactionHandlerRepository = TransactionHandlerRepository(
        transactionRepository,
        recurringTransactionRepository,
        recurringOverrideRepository
    )
    val categoryRepository = CategoryRepository(database.categoryDao())
    val selectedCategoryRepository = SelectedCategoryRepository(database.selectedCategoryDao())
    val selectedRecurringCategoryRepository = SelectedRecurringCategoryRepository(database.selectedRecurringCategoryDao())

    private val _transactionsFlow = MutableStateFlow(listOf<Transaction>())
    val transactionsFlow = _transactionsFlow.asStateFlow()

    private val _recurringTransactionsFlow = MutableStateFlow(listOf<RecurringTransaction>())
    val recurringTransactionsFlow = _recurringTransactionsFlow.asStateFlow()

    private val _thisTotalFlow = MutableStateFlow(0.0)
    val thisTotalFlow = _thisTotalFlow.asStateFlow()

    private val _lastTotalFlow = MutableStateFlow(0.0)
    val lastTotalFlow = _lastTotalFlow.asStateFlow()

    private suspend fun _fetchTransactions(account: Account) {
        val currentDate = _currentDate.value
        val result = withContext(Dispatchers.IO) {
            transactionHandlerRepository.fetchTransactionsUntilDateWithTotal(currentDate, account)
        }

        _transactionsFlow.emit(result.transactions)
        _recurringTransactionsFlow.emit(result.recurringTransactions)
        _thisTotalFlow.emit(result.thisTotal)
        _lastTotalFlow.emit(result.lastTotal)
    }

    fun fetchTransactions(account: Account) {
        viewModelScope.launch {
            _fetchTransactions(account)
        }
    }

    fun fetchCategories(transaction: Transaction): Flow<List<Category>> {
        val selectedCategories = selectedCategoryRepository.getByTransactionUUID(transaction.id).flowOn(Dispatchers.IO)
        val categories = categoryRepository.getAll().flowOn(Dispatchers.IO)
        return selectedCategories.combine(categories) { selectedCategories, allCategories ->
            val selectedCategoryNames = selectedCategories.map { it.name }.toSet()

            // Filter categories that match the selected category names using the Set for faster lookup
            allCategories.filter { it.name in selectedCategoryNames }
        }
    }

    fun fetchRecurringCategories(transaction: RecurringTransaction): Flow<List<Category>> {
        val selectedCategories = selectedRecurringCategoryRepository.getByTransactionUUID(transaction.id).flowOn(Dispatchers.IO)
        val categories = categoryRepository.getAll().flowOn(Dispatchers.IO)
        return selectedCategories.combine(categories) { selectedCategories, allCategories ->
            val selectedCategoryNames = selectedCategories.map { it.name }.toSet()

            // Filter categories that match the selected category names using the Set for faster lookup
            allCategories.filter { it.name in selectedCategoryNames }
        }
    }
}