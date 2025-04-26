package com.davidlukash.bankapp.migrated.viewmodels

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewModelScope
import com.davidlukash.bankapp.database
import com.davidlukash.bankapp.migrated.database.entities.Account
import com.davidlukash.bankapp.migrated.repositories.*
import com.davidlukash.bankapp.migrated.ui.dateFormat
import com.davidlukash.bankapp.migrated.ui.input.LightBlue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.datetime.*

class HomeScreenViewModel : BaseViewModel() {
    data class ReducedData(
        val total: Double,
        val date: LocalDate,
    )

    private val _snackbarChannel = Channel<String>(Channel.UNLIMITED)
    val snackbarFlow = _snackbarChannel.receiveAsFlow()

    private val _accounts = MutableStateFlow<List<Pair<Double, Account>>>(emptyList())
    val accounts: StateFlow<List<Pair<Double, Account>>> = _accounts

    private val _accountReducedData = MutableStateFlow<Map<Account, List<ReducedData>>>(emptyMap())
    val accountReducedData: StateFlow<Map<Account, List<ReducedData>>> = _accountReducedData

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
            val reducedData: MutableMap<Account, List<ReducedData>> = mutableMapOf()

            accounts.forEach { account ->
                val endDate = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date + DatePeriod(days = 1)
                val startDate = endDate.minus(DatePeriod(days = 14))

                var currentDate = startDate

                val data = mutableListOf<ReducedData>()

                while (currentDate < endDate) {
                    val fetchResult = transactionHandlerRepository.fetchTransactionsUntilDateWithTotal(
                        currentDate,
                        account
                    )
                    data.add(
                        ReducedData(
                            fetchResult.thisTotal,
                            currentDate
                        )
                    )
                    currentDate += DatePeriod(days = 1)
                }
                reducedData[account] = data
            }

            Pair(result, reducedData)
        }
        _accounts.emit(result.first)
        _accountReducedData.emit(result.second)
    }

    fun fetchAccounts() {
        viewModelScope.launch {
            _fetchAccounts()
        }
    }

    private suspend fun _addAccount(name: String, color: Color = LightBlue) {
        withContext(Dispatchers.IO) {
            accountRepository.insert(Account(name = name, color = color))
            _fetchAccounts()
            showSnackbar("Created account named $name")
        }
    }

    fun addAccount(name: String, color: Color = LightBlue) {
        viewModelScope.launch {
            _addAccount(name, color)
        }
    }

    private suspend fun _modifyAccount(name: String, color: Color = LightBlue) {
        withContext(Dispatchers.IO) {
            accountRepository.insert(Account(name = name, color = color))
            _fetchAccounts()
            showSnackbar("Modified account named $name")
        }
    }

    fun modifyAccount(name: String, color: Color = LightBlue) {
        viewModelScope.launch {
            _modifyAccount(name, color)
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