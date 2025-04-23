package com.davidlukash.bankapp.legacy.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.davidlukash.bankapp.migrated.database.entities.Settings
import com.davidlukash.bankapp.legacy.database.repository.SettingsRepository
import com.davidlukash.bankapp.legacy.db
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SettingsScreenViewModel : ViewModel() {
    val repository = SettingsRepository(db.settingsDao())
    val settingsFlow = repository.get()

    fun updateSettings(settings: Settings) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                repository.update(settings)
            }
        }
    }
}