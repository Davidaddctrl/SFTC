package com.davidlukash.bankapp.migrated.viewmodels

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

class HomeScreenViewModel : BaseViewModel() {
    private val _snackbarChannel = Channel<String>(Channel.UNLIMITED)
    val snackbarFlow = _snackbarChannel.receiveAsFlow()

    fun showSnackbar(message: String) {
        viewModelScope.launch {
            _snackbarChannel.send(message)
        }
    }
}