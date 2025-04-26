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

class CalendarScreenViewModel : BaseViewModel() {
    private val _snackbarChannel = Channel<String>(Channel.UNLIMITED)
    val snackbarFlow = _snackbarChannel.receiveAsFlow()

    fun showSnackbar(message: String) {
        viewModelScope.launch {
            _snackbarChannel.send(message)
        }
    }
}