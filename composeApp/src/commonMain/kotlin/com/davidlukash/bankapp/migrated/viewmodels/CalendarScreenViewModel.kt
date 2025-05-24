package com.davidlukash.bankapp.migrated.viewmodels

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.viewModelScope
import com.davidlukash.bankapp.database
import com.davidlukash.bankapp.migrated.database.TransactionType
import com.davidlukash.bankapp.migrated.database.entities.Account
import com.davidlukash.bankapp.migrated.database.entities.Category
import com.davidlukash.bankapp.migrated.database.entities.RecurringOverride
import com.davidlukash.bankapp.migrated.database.entities.RecurringTransaction
import com.davidlukash.bankapp.migrated.database.entities.SelectedCategory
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
import java.util.*

class CalendarScreenViewModel : BaseViewModel() {
    private val _snackbarChannel = Channel<String>(Channel.UNLIMITED)
    val snackbarFlow = _snackbarChannel.receiveAsFlow()

    val datePickerVisible = mutableStateOf(false)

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
    val selectedRecurringCategoryRepository =
        SelectedRecurringCategoryRepository(database.selectedRecurringCategoryDao())

    private val _transactionsFlow = MutableStateFlow(listOf<Transaction>())
    val transactionsFlow = _transactionsFlow.asStateFlow()

    private val _recurringTransactionsFlow = MutableStateFlow(listOf<RecurringTransaction>())
    val recurringTransactionsFlow = _recurringTransactionsFlow.asStateFlow()

    private val _thisTotalFlow = MutableStateFlow(0.0)
    val thisTotalFlow = _thisTotalFlow.asStateFlow()

    private val _lastTotalFlow = MutableStateFlow(0.0)
    val lastTotalFlow = _lastTotalFlow.asStateFlow()

    val allCategoriesFlow = categoryRepository.getAll()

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

    private val _currentDrawerFlow = MutableStateFlow(CurrentDrawer.INFO_RECURRING)
    val currentDrawerFlow = _currentDrawerFlow.asStateFlow()

    private val _drawerDataFlow = MutableStateFlow<Any?>(null)
    val drawerDataFlow = _drawerDataFlow.asStateFlow()

    fun setCurrentDrawer(drawer: CurrentDrawer, data: Any?) {
        viewModelScope.launch {
            _currentDrawerFlow.emit(drawer)
            _drawerDataFlow.emit(data)
        }
    }

    enum class CurrentDrawer {
        INFO_TRANSACTION,
        EDIT_TRANSACTION,
        INFO_RECURRING,
        EDIT_RECURRING,
        DELETE_RECURRING,
        ADD_TRANSACTION,
    }

    private suspend fun _updateCreateTransaction(
        uuid: UUID = UUID.randomUUID(),
        money: Double,
        description: String,
        type: TransactionType,
        date: LocalDate,
        accountName: String,
        notes: String,
        selectedCategories: List<Category>,
    ) {
        withContext(Dispatchers.IO) {
            val transaction = Transaction(
                money = money,
                description = description,
                type = type,
                date = date,
                notes = notes,
                card_name = accountName,
                id = uuid,
            )
            transactionRepository.insert(transaction)
            selectedCategoryRepository.deleteByTransactionUUID(uuid)
            val trueSelectedCategories = selectedCategories.map {
                SelectedCategory(
                    it.name,
                    uuid
                )
            }
            selectedCategoryRepository.insertAll(trueSelectedCategories)
            _fetchTransactions(
                Account(accountName)
            )
        }
    }

    fun updateCreateTransaction(
        uuid: UUID = UUID.randomUUID(),
        money: Double,
        description: String,
        type: TransactionType,
        date: LocalDate,
        accountName: String,
        notes: String,
        selectedCategories: List<Category>,
    ) {
        viewModelScope.launch {
            _updateCreateTransaction(uuid, money, description, type, date, accountName, notes, selectedCategories)
        }
    }

    private suspend fun _createUpdateCategory(category: Category) {
        withContext(Dispatchers.IO) {
            categoryRepository.insert(category)
        }
    }

    fun createUpdateCategory(category: Category) {
        viewModelScope.launch {
            _createUpdateCategory(category)
        }
    }

    private suspend fun _deleteCategory(category: Category) {
        withContext(Dispatchers.IO) {
            categoryRepository.delete(category)
        }
    }

    fun deleteCategory(category: Category) {
        viewModelScope.launch {
            _deleteCategory(category)
        }
    }

    fun getAccountFlowByName(name: String): Flow<Account?> {
        return accountRepository.getAccountByNameAsFlow(name)
    }

    fun getOverrideFlowByUUIDAndDate(uuid: UUID, date: LocalDate): Flow<RecurringOverride?> {
        return recurringOverrideRepository.getByDateAndTransactionUUID(uuid, date).flowOn(Dispatchers.IO)
    }
}