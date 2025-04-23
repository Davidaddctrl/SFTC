package com.davidlukash.bankapp.migrated.database.daos

import androidx.room.Dao
import androidx.room.Query
import com.davidlukash.bankapp.migrated.database.entities.Category
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao : BaseDao<Category> {
    @Query("DELETE FROM categories WHERE name = :name")
    suspend fun deleteByName(name: String)

    @Query("SELECT * FROM categories")
    fun getAll(): Flow<List<Category>>

    @Query("SELECT * FROM categories")
    suspend fun getAllAsList(): List<Category>

    @Query("DELETE FROM categories")
    suspend fun deleteAll()
}