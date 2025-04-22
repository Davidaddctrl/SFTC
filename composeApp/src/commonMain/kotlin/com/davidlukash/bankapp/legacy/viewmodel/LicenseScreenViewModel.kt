package com.davidlukash.bankapp.legacy.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.davidlukash.bankapp.legacy.License
import com.davidlukash.bankapp.getLicense
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LicenseScreenViewModel : ViewModel() {
    private val _licensesMap = MutableStateFlow(mutableMapOf<String, String>())
    val licensesMap: StateFlow<Map<String, String>> = _licensesMap

    fun fetchLicenses() {
        viewModelScope.launch {
            _licensesMap.value = withContext(Dispatchers.IO) {
                val map = mutableMapOf<String, String>()
                map["Kotlinx Datetime"] = getLicense(License.KOTLIN_X_DATETIME_LICENSE)
                map["Kotlinx Coroutines"] = getLicense(License.KOTLIN_X_COROUTINE_LICENSE)
                map["Compose Multiplatform"] = getLicense(License.COMPOSE_MULTIPLATFORM_LICENSE)
                map["Android Jetpack"] = getLicense(License.ANDROID_X_LICENSE)
                map["Ktor"] = getLicense(License.KTOR_LICENSE)
                map["SLF4J"] = getLicense(License.SL4J_LICENSE)
                return@withContext map
            }
        }
    }
}