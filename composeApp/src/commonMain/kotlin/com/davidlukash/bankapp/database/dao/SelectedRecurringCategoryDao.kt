package com.davidlukash.bankapp.database.dao

import androidx.room.Dao
import androidx.room.Query
import com.davidlukash.bankapp.database.SelectedRecurringCategory

import kotlinx.coroutines.flow.Flow
import java.util.UUID

@Dao
interface SelectedRecurringCategoryDao : BaseDao<SelectedRecurringCategory> {
    @Query("SELECT * FROM selected_recurring_categories WHERE entry_uuid = :uuid")
    fun getByEntryUUID(uuid: UUID): Flow<List<SelectedRecurringCategory>>

    @Query("SELECT * FROM selected_recurring_categories WHERE entry_uuid = :uuid")
    suspend fun getByEntryUUIDAsList(uuid: UUID): List<SelectedRecurringCategory>

    @Query("SELECT * FROM selected_recurring_categories")
    suspend fun getAll(): List<SelectedRecurringCategory>

    @Query("DELETE FROM selected_recurring_categories WHERE entry_uuid = :uuid")
    suspend fun deleteByEntryUUID(uuid: UUID)

    @Query("DELETE FROM selected_recurring_categories")
    suspend fun deleteAll()
}