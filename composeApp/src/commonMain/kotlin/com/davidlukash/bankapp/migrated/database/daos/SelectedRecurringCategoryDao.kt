package com.davidlukash.bankapp.migrated.database.daos

import androidx.room.Dao
import androidx.room.Query
import com.davidlukash.bankapp.migrated.database.entities.SelectedRecurringCategory

import kotlinx.coroutines.flow.Flow
import java.util.UUID

@Dao
interface SelectedRecurringCategoryDao : BaseDao<SelectedRecurringCategory> {
    @Query("SELECT * FROM selected_recurring_categories WHERE entry_uuid = :uuid")
    fun getByTransactionUUID(uuid: UUID): Flow<List<SelectedRecurringCategory>>

    @Query("SELECT * FROM selected_recurring_categories WHERE entry_uuid = :uuid")
    suspend fun getByTransactionUUIDAsList(uuid: UUID): List<SelectedRecurringCategory>

    @Query("SELECT * FROM selected_recurring_categories")
    suspend fun getAll(): List<SelectedRecurringCategory>

    @Query("DELETE FROM selected_recurring_categories WHERE entry_uuid = :uuid")
    suspend fun deleteByTransactionUUID(uuid: UUID)

    @Query("DELETE FROM selected_recurring_categories")
    suspend fun deleteAll()
}