package com.davidlukash.bankapp.migrated.viewmodels

import androidx.lifecycle.viewModelScope
import com.davidlukash.bankapp.database
import com.davidlukash.bankapp.migrated.database.entities.Category
import com.davidlukash.bankapp.migrated.repositories.CategoryRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class CategoriesScreenViewModel: BaseViewModel() {
    val categoriesRepository = CategoryRepository(database.categoryDao())
    val allCategoriesFlow = categoriesRepository.getAll()

    private suspend fun _addUpdateCategory(category: Category) {
        withContext(Dispatchers.IO) {
            categoriesRepository.insert(category)
        }
    }

    fun addUpdateCategory(category: Category) {
        viewModelScope.launch {
            _addUpdateCategory(category)
        }
    }

    private suspend fun _deleteCategory(category: Category) {
        withContext(Dispatchers.IO) {
            categoriesRepository.delete(category)
        }
    }

    fun deleteCategory(category: Category) {
        viewModelScope.launch {
            _deleteCategory(category)
        }
    }
}