package com.davidlukash.bankapp.migrated.viewmodels

import androidx.lifecycle.viewModelScope
import com.davidlukash.bankapp.migrated.database.RecurringType
import com.davidlukash.bankapp.migrated.database.TransactionType
import com.davidlukash.bankapp.migrated.database.entities.Account
import com.davidlukash.bankapp.migrated.database.entities.Category
import com.davidlukash.bankapp.migrated.database.entities.RecurringOverride
import com.davidlukash.bankapp.migrated.database.entities.RecurringTransaction
import com.davidlukash.bankapp.migrated.database.entities.SelectedCategory
import com.davidlukash.bankapp.migrated.database.entities.SelectedRecurringCategory
import com.davidlukash.bankapp.migrated.database.entities.Transaction
import com.davidlukash.bankapp.migrated.repositories.AccountRepository
import com.davidlukash.bankapp.migrated.repositories.CategoryRepository
import com.davidlukash.bankapp.migrated.repositories.RecurringOverrideRepository
import com.davidlukash.bankapp.migrated.repositories.RecurringTransactionRepository
import com.davidlukash.bankapp.migrated.repositories.SelectedCategoryRepository
import com.davidlukash.bankapp.migrated.repositories.SelectedRecurringCategoryRepository
import com.davidlukash.bankapp.migrated.repositories.TransactionHandlerRepository
import com.davidlukash.bankapp.migrated.repositories.TransactionRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import java.util.UUID

abstract class AbstractTransactionHandlerViewModel : BaseViewModel() {
    abstract val transactionHandlerRepository: TransactionHandlerRepository
    abstract val selectedCategoryRepository: SelectedCategoryRepository
    abstract val recurringTransactionRepository: RecurringTransactionRepository
    abstract val recurringOverrideRepository: RecurringOverrideRepository
    abstract val categoryRepository: CategoryRepository
    abstract val selectedRecurringCategoryRepository: SelectedRecurringCategoryRepository
    abstract val transactionRepository: TransactionRepository
    abstract val accountRepository: AccountRepository

    abstract val allCategoriesFlow: Flow<List<Category>>
    abstract val allAccountsFlow: Flow<List<Account>>

    protected val _currentDate = MutableStateFlow(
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

    protected val _currentDrawerFlow = MutableStateFlow(CurrentDrawer.NONE)
    val currentDrawerFlow = _currentDrawerFlow.asStateFlow()

    protected val _drawerDataFlow = MutableStateFlow<Any?>(null)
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
        NONE,
        ADD_TRANSACTION,
    }

    abstract suspend fun _fetchTransactions(account: Account)

    protected var lastAccount: Account? = null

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

    protected suspend fun _updateCreateTransaction(
        uuid: UUID = UUID.randomUUID(),
        money: Double,
        description: String,
        type: TransactionType,
        date: LocalDate,
        accountName: String,
        notes: String,
        recurringType: RecurringType,
        endDateEnabled: Boolean,
        endDate: LocalDate,
        selectedCategories: List<Category>,
    ) {
        val transaction = RecurringTransaction(
            money = money,
            description = description,
            type = type,
            date = date,
            recurring_type = recurringType,
            end_date_enabled = endDateEnabled,
            end_date = endDate,
            notes = notes,
            card_name = accountName,
            id = uuid,
        )
        recurringTransactionRepository.insert(transaction)
        val overrides = recurringOverrideRepository.getByTransactionUUID(transaction.id)
        val waitingToBeDeleted = mutableSetOf<RecurringOverride>()
        overrides.forEach { override ->
            if (transaction.end_date_enabled) {
                if (override.date > transaction.end_date) {
                    waitingToBeDeleted.add(override)
                    return@forEach
                }
            }
            if (override.date < transaction.date) {
                waitingToBeDeleted.add(override)
                return@forEach
            }
            if (!RecurringType.Companion.isMatchingRecurringType(
                    transaction.recurring_type,
                    transaction.date,
                    override.date
                )
            ) {
                waitingToBeDeleted.add(override)
            }
        }
        recurringOverrideRepository.deleteAll(
            waitingToBeDeleted.toList()
        )
        selectedRecurringCategoryRepository.deleteByTransactionUUID(transaction.id)
        selectedRecurringCategoryRepository.insertAll(
            selectedCategories.map {
                SelectedRecurringCategory(
                    it.name, transaction.id
                )
            }
        )
    }

    protected suspend fun _updateCreateTransaction(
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
            lastAccount?.let {
                _fetchTransactions(it)
            }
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
        recurringType: RecurringType,
        endDateEnabled: Boolean,
        endDate: LocalDate,
        selectedCategories: List<Category>,
    ) {
        viewModelScope.launch {
            _updateCreateTransaction(
                uuid, money, description, type, date, accountName, notes,
                recurringType, endDateEnabled, endDate, selectedCategories
            )
            lastAccount?.let {
                _fetchTransactions(it)
            }
        }
    }

    protected suspend fun _createUpdateCategory(category: Category) {
        withContext(Dispatchers.IO) {
            categoryRepository.insert(category)
        }
    }

    fun createUpdateCategory(category: Category) {
        viewModelScope.launch {
            _createUpdateCategory(category)
        }
    }

    fun getAccountFlowByName(name: String): Flow<Account?> {
        return accountRepository.getAccountByNameAsFlow(name)
    }

    fun getOverrideFlowByUUIDAndDate(uuid: UUID, date: LocalDate): Flow<RecurringOverride?> {
        return recurringOverrideRepository.getByDateAndTransactionUUID(uuid, date).flowOn(Dispatchers.IO)
    }

    protected suspend fun _deleteTransaction(transaction: Transaction) {
        withContext(Dispatchers.IO) {
            transactionRepository.delete(transaction)
        }
    }

    protected suspend fun _deleteTransaction(recurringTransaction: RecurringTransaction) {
        withContext(Dispatchers.IO) {
            recurringTransactionRepository.delete(recurringTransaction)
        }
    }

    fun deleteTransaction(transaction: Transaction) {
        viewModelScope.launch {
            _deleteTransaction(transaction)
            lastAccount?.let {
                _fetchTransactions(it)
            }
        }
    }

    fun deleteTransaction(recurringTransaction: RecurringTransaction) {
        viewModelScope.launch {
            _deleteTransaction(recurringTransaction)
            lastAccount?.let {
                _fetchTransactions(it)
            }
        }
    }
}