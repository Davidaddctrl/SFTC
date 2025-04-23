package com.davidlukash.bankapp.migrated

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import com.davidlukash.bankapp.migrated.viewmodels.BaseViewModel
import com.davidlukash.bankapp.migrated.viewmodels.GlobalViewModel
import kotlin.reflect.KClass
import kotlin.reflect.full.createInstance
import kotlin.reflect.full.isSubclassOf

class ViewModelFactory : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: KClass<T>, extras: CreationExtras): T {
        if (modelClass.isSubclassOf(BaseViewModel::class)) {
            return modelClass.createInstance()
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
