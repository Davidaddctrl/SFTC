package com.davidlukash.bankapp.migrated

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import com.davidlukash.bankapp.migrated.viewmodels.BaseViewModel
import com.davidlukash.bankapp.migrated.viewmodels.GlobalViewModel
import java.util.concurrent.ConcurrentHashMap
import kotlin.reflect.KClass
import kotlin.reflect.full.createInstance
import kotlin.reflect.full.isSubclassOf

object ViewModelFactory : ViewModelProvider.Factory {
    private val instanceMap = ConcurrentHashMap<KClass<*>, BaseViewModel>()

    override fun <T : ViewModel> create(modelClass: KClass<T>, extras: CreationExtras): T {
        if (modelClass.isSubclassOf(BaseViewModel::class)) {
            @Suppress("UNCHECKED_CAST")
            return (instanceMap[modelClass] ?: run {
                val instance = modelClass.createInstance()  // Consider injecting dependencies if needed
                instanceMap[modelClass] = instance as BaseViewModel
                instance
            }) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: $modelClass. Expected a subclass of BaseViewModel.")
    }
}
