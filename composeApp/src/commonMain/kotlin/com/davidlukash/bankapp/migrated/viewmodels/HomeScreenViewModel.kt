package com.davidlukash.bankapp.migrated.viewmodels

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.lifecycle.viewModelScope
import com.davidlukash.bankapp.database
import com.davidlukash.bankapp.migrated.database.entities.Account
import com.davidlukash.bankapp.migrated.repositories.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

class HomeScreenViewModel : BaseViewModel() {
    private val _snackbarChannel = Channel<String>(Channel.UNLIMITED)
    val snackbarFlow = _snackbarChannel.receiveAsFlow()

    private val _accounts = MutableStateFlow<List<Pair<Double, Account>>>(emptyList())
    val accounts: StateFlow<List<Pair<Double, Account>>> = _accounts

    val accountRepository = AccountRepository(database.accountDao())
    val transactionRepository = TransactionRepository(database.transactionDao())
    val recurringTransactionRepository = RecurringTransactionRepository(database.recurringTransactionDao())
    val recurringOverrideRepository = RecurringOverrideRepository(database.recurringOverrideDao())
    val transactionHandlerRepository = TransactionHandlerRepository(
        transactionRepository,
        recurringTransactionRepository,
        recurringOverrideRepository
    )

    fun showSnackbar(message: String) {
        viewModelScope.launch {
            _snackbarChannel.send(message)
        }
    }

    private suspend fun _fetchAccounts() {
        val result = withContext(Dispatchers.IO) {
            val accounts = accountRepository.getAll()
            val result = accounts.map { account ->
                val fetchResult = transactionHandlerRepository.fetchTransactionsUntilDateWithTotal(
                    Clock.System.now().toLocalDateTime(
                        TimeZone.currentSystemDefault()
                    ).date,
                    account
                )
                Pair(
                    fetchResult.thisTotal,
                    account
                )
            }
            result
        }
        _accounts.emit(result)
    }

    fun fetchAccounts() {
        viewModelScope.launch {
            _fetchAccounts()
        }
    }

    private suspend fun _addAccount(name: String) {
        withContext(Dispatchers.IO) {
            accountRepository.insert(Account(name = name))
            _fetchAccounts()
            showSnackbar("Created account named $name")
        }
    }

    fun addAccount(name: String) {
        viewModelScope.launch {
            _addAccount(name)
        }
    }

    private suspend fun _deleteAccount(name: String) {
        withContext(Dispatchers.IO) {
            accountRepository.delete(Account(name = name))
            _fetchAccounts()
            showSnackbar("Deleted account named $name")
        }
    }

    fun deleteAccount(name: String) {
        viewModelScope.launch {
            _deleteAccount(name)
        }
    }
}