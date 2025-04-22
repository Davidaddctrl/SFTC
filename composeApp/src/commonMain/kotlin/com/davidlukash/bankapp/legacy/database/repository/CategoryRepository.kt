package com.davidlukash.bankapp.legacy.database.repository

import com.davidlukash.bankapp.legacy.database.entity.Category
import com.davidlukash.bankapp.legacy.database.dao.CategoryDao
import kotlinx.coroutines.flow.Flow

class CategoryRepository(override val dao: CategoryDao) : BaseRepository<Category>() {
    suspend fun deleteByName(name: String) = dao.deleteByName(name)
    fun getAll(): Flow<List<Category>> = dao.getAll()
    suspend fun getAllAsList(): List<Category> = dao.getAllAsList()
    suspend fun deleteAll() = dao.deleteAll()
}