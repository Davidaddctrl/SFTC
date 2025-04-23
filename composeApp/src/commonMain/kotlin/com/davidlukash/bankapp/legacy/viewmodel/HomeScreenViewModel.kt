package com.davidlukash.bankapp.legacy.viewmodel

import androidx.compose.material3.SnackbarHostState
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.davidlukash.bankapp.migrated.database.entities.Account
import com.davidlukash.bankapp.legacy.db
import com.davidlukash.bankapp.legacy.database.repository.AccountRepository
import com.davidlukash.bankapp.legacy.database.repository.RecurringOverrideRepository
import com.davidlukash.bankapp.legacy.database.repository.RecurringTransactionRepository
import com.davidlukash.bankapp.legacy.database.repository.TransactionHandlerRepository
import com.davidlukash.bankapp.legacy.database.repository.TransactionRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

class HomeScreenViewModel : ViewModel() {
    private val accountRepository = AccountRepository(db.cardDao())

    private val _accounts = MutableStateFlow<Map<Account, Double>>(emptyMap())
    val accounts: StateFlow<Map<Account, Double>> = _accounts

    private val transactionRepository = TransactionRepository(db.transactionDao())
    private val recurringTransactionRepository = RecurringTransactionRepository(db.recurringTransactionDao())
    private val recurringOverrideRepository = RecurringOverrideRepository(db.recurringOverrideDao())

    private val transactionHandlerRepository = TransactionHandlerRepository(
        transactionRepository = transactionRepository,
        recurringTransactionRepository = recurringTransactionRepository,
        recurringOverrideRepository = recurringOverrideRepository
    )

    private suspend fun _fetchAccounts() {
        val accounts = withContext(Dispatchers.IO) {
            val accounts = accountRepository.getAll()
            return@withContext accounts.map { account ->
                val response = transactionHandlerRepository.fetchTransactionsUntilDateWithTotal(
                    Clock.System.now().toLocalDateTime(
                        TimeZone.currentSystemDefault()
                    ).date,
                    account
                )
                return@map Pair(account, response.thisTotal)
            }.toMap()
        }
        _accounts.value = accounts
    }

    fun fetchAccounts() {
        viewModelScope.launch {
            _fetchAccounts()
        }
    }

    private suspend fun _addAccount(account: Account, snackbarHostState: SnackbarHostState) {
        if (_accounts.value.keys.contains(account))
            withContext(Dispatchers.Main) { // Ensure UI interaction happens on the Main thread
                snackbarHostState.showSnackbar("This account already exists.")
            }
        else {
            withContext(Dispatchers.IO) {
                accountRepository.insert(account)
            }
            _fetchAccounts()
            withContext(Dispatchers.Main) { // Ensure UI interaction happens on the Main thread
                snackbarHostState.showSnackbar("Account created successfully.")
            }
        }
    }

    fun addAccount(account: Account, snackbarHostState: SnackbarHostState) {
        viewModelScope.launch {
            _addAccount(account, snackbarHostState)
        }
    }

    private suspend fun _deleteAccount(account: Account, snackbarHostState: SnackbarHostState) {
        withContext(Dispatchers.IO) {
            accountRepository.delete(account)
            _fetchAccounts()
        }
        withContext(Dispatchers.Main) { // Ensure UI interaction happens on the Main thread
            snackbarHostState.showSnackbar("Account deleted successfully.")
        }
    }

    fun deleteAccount(account: Account, snackbarHostState: SnackbarHostState) {
        viewModelScope.launch {
            _deleteAccount(account, snackbarHostState)
        }
    }

}