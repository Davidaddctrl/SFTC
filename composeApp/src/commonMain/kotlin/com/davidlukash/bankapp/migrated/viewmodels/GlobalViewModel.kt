package com.davidlukash.bankapp.migrated.viewmodels

import androidx.lifecycle.ViewModel
import com.davidlukash.bankapp.migrated.database.entities.Account
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class GlobalViewModel : BaseViewModel() {
    private val _currentAccountState = MutableStateFlow<Account?>(null)
    val currentAccountState: StateFlow<Account?> = _currentAccountState

    fun setAccount(account: Account?) {
        _currentAccountState.value = account
    }
}