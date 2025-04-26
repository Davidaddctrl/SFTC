package com.davidlukash.bankapp.migrated.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.davidlukash.bankapp.migrated.database.entities.Account
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class GlobalViewModel : BaseViewModel() {
    private val _currentAccountNameState = MutableStateFlow<String?>(null)
    val currentAccountNameState: StateFlow<String?> = _currentAccountNameState

    fun setAccount(account: String?) {
        viewModelScope.launch {
            _currentAccountNameState.emit(account)
        }
    }
}