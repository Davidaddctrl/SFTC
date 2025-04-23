package com.davidlukash.bankapp.migrated

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import com.davidlukash.bankapp.migrated.viewmodels.BaseViewModel
import com.davidlukash.bankapp.migrated.viewmodels.GlobalViewModel
import kotlin.reflect.KClass
import kotlin.reflect.full.createInstance
import kotlin.reflect.full.isSubclassOf

object ViewModelFactory : ViewModelProvider.Factory {
    private val instanceMap = mutableMapOf<KClass<*>, BaseViewModel>()

    override fun <T : ViewModel> create(modelClass: KClass<T>, extras: CreationExtras): T {
        if (modelClass.isSubclassOf(BaseViewModel::class)) {
            val savedInstance = instanceMap[modelClass]
            if (savedInstance != null) {
                return savedInstance as T
            }
            val instance = modelClass.createInstance()
            instanceMap[modelClass] = instance as BaseViewModel
            return instance
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
