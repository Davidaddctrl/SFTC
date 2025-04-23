package com.davidlukash.bankapp.migrated.database.daos

import androidx.room.Dao
import androidx.room.Query
import com.davidlukash.bankapp.migrated.database.entities.SelectedCategory

import kotlinx.coroutines.flow.Flow
import java.util.UUID

@Dao
interface SelectedCategoryDao : BaseDao<SelectedCategory> {
    @Query("SELECT * FROM selected_categories WHERE entry_uuid = :uuid")
    fun getByTransactionUUID(uuid: UUID): Flow<List<SelectedCategory>>

    @Query("SELECT * FROM selected_categories WHERE entry_uuid = :uuid")
    suspend fun getByTransactionUUIDAsList(uuid: UUID): List<SelectedCategory>

    @Query("SELECT * FROM selected_categories")
    suspend fun getAll(): List<SelectedCategory>

    @Query("DELETE FROM selected_categories WHERE entry_uuid = :uuid")
    suspend fun deleteByTransactionUUID(uuid: UUID)

    @Query("DELETE FROM selected_categories")
    suspend fun deleteAll()
}