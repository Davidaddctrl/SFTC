package com.davidlukash.bankapp.migrated.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.davidlukash.bankapp.database
import com.davidlukash.bankapp.migrated.database.entities.Account
import com.davidlukash.bankapp.migrated.repositories.AccountRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch

class GlobalViewModel : BaseViewModel() {
    private val _currentAccountNameState = MutableStateFlow<String?>(null)
    val currentAccountNameState: StateFlow<String?> = _currentAccountNameState

    private val accountRepository = AccountRepository(
        database.accountDao()
    )

    // This flow will expose the Account? whenever the name changes
    @OptIn(ExperimentalCoroutinesApi::class)
    val currentAccountFlow: Flow<Account?> = _currentAccountNameState
        .flatMapLatest { accountName ->
            flow {
                if (accountName != null) {
                    val account = accountRepository.getAccountByName(accountName)
                    emit(account)
                } else {
                    emit(null)
                }
            }
        }

    fun setAccount(account: String?) {
        viewModelScope.launch {
            _currentAccountNameState.emit(account)
        }
    }
}