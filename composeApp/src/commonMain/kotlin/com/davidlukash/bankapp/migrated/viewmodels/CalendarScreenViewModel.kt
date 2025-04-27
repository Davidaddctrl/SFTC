package com.davidlukash.bankapp.migrated.viewmodels

import androidx.lifecycle.viewModelScope
import com.davidlukash.bankapp.database
import com.davidlukash.bankapp.migrated.repositories.*
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

class CalendarScreenViewModel : BaseViewModel() {
    private val _snackbarChannel = Channel<String>(Channel.UNLIMITED)
    val snackbarFlow = _snackbarChannel.receiveAsFlow()

    val accountRepository = AccountRepository(database.accountDao())

    val allAccountsFlow = accountRepository.getAll()

    fun showSnackbar(message: String) {
        viewModelScope.launch {
            _snackbarChannel.send(message)
        }
    }
}