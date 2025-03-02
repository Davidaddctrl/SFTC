package com.davidlukash.bankapp.database.dao

import androidx.room.Dao
import androidx.room.Query
import com.davidlukash.bankapp.database.SelectedCategory

import kotlinx.coroutines.flow.Flow
import java.util.UUID

@Dao
interface SelectedCategoryDao : BaseDao<SelectedCategory> {
    @Query("SELECT * FROM selected_categories WHERE entry_uuid = :uuid")
    fun getByEntryUUID(uuid: UUID): Flow<List<SelectedCategory>>

    @Query("SELECT * FROM selected_categories WHERE entry_uuid = :uuid")
    suspend fun getByEntryUUIDAsList(uuid: UUID): List<SelectedCategory>

    @Query("SELECT * FROM selected_categories")
    suspend fun getAll(): List<SelectedCategory>

    @Query("DELETE FROM selected_categories WHERE entry_uuid = :uuid")
    suspend fun deleteByEntryUUID(uuid: UUID)

    @Query("DELETE FROM selected_categories")
    suspend fun deleteAll()
}