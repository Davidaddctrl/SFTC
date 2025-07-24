package com.davidlukash.bankapp.migrated.viewmodels

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.viewModelScope
import com.davidlukash.bankapp.database
import com.davidlukash.bankapp.migrated.database.RecurringType
import com.davidlukash.bankapp.migrated.database.TransactionType
import com.davidlukash.bankapp.migrated.database.entities.*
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
import java.util.*

class CalendarScreenViewModel : AbstractTransactionHandlerViewModel() {
    private val _snackbarChannel = Channel<String>(Channel.UNLIMITED)
    val snackbarFlow = _snackbarChannel.receiveAsFlow()
    val datePickerVisible = mutableStateOf(false)

    override val accountRepository = AccountRepository(database.accountDao())

    fun showSnackbar(message: String) {
        viewModelScope.launch {
            _snackbarChannel.send(message)
        }
    }

    override val transactionRepository = TransactionRepository(database.transactionDao())
    override val recurringTransactionRepository = RecurringTransactionRepository(database.recurringTransactionDao())
    override val recurringOverrideRepository = RecurringOverrideRepository(database.recurringOverrideDao())
    override val transactionHandlerRepository = TransactionHandlerRepository(
        transactionRepository,
        recurringTransactionRepository,
        recurringOverrideRepository
    )
    override val categoryRepository = CategoryRepository(database.categoryDao())
    override val selectedCategoryRepository = SelectedCategoryRepository(database.selectedCategoryDao())
    override val selectedRecurringCategoryRepository =
        SelectedRecurringCategoryRepository(database.selectedRecurringCategoryDao())
    override val allCategoriesFlow = categoryRepository.getAll()
    override val allAccountsFlow = accountRepository.getAll()

    private val _transactionsFlow = MutableStateFlow(listOf<Transaction>())
    val transactionsFlow = _transactionsFlow.asStateFlow()

    private val _recurringTransactionsFlow = MutableStateFlow(listOf<RecurringTransaction>())
    val recurringTransactionsFlow = _recurringTransactionsFlow.asStateFlow()

    private val _thisTotalFlow = MutableStateFlow(0.0)
    val thisTotalFlow = _thisTotalFlow.asStateFlow()

    private val _lastTotalFlow = MutableStateFlow(0.0)
    val lastTotalFlow = _lastTotalFlow.asStateFlow()

    override suspend fun _fetchTransactions(account: Account) {
        lastAccount = account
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
}