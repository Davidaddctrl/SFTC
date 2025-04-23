package com.davidlukash.bankapp.migrated.database.daos

import androidx.room.Dao
import androidx.room.Query
import com.davidlukash.bankapp.migrated.database.entities.RecurringOverride
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate
import java.util.UUID

@Dao
interface RecurringOverrideDao : BaseDao<RecurringOverride> {
    @Query("SELECT * FROM recurring_overrides")
    suspend fun getAll(): List<RecurringOverride>

    @Query("DELETE FROM recurring_overrides")
    suspend fun deleteAll()

    @Query("SELECT * FROM recurring_overrides WHERE transaction_uuid = :uuid and date = :date LIMIT 1")
    fun getByDateAndTransactionUUID(uuid: UUID, date: LocalDate): Flow<RecurringOverride?>

    @Query("SELECT * FROM recurring_overrides WHERE transaction_uuid = :uuid LIMIT 1")
    suspend fun getByTransactionUUID(uuid: UUID): List<RecurringOverride>

    @Query("SELECT * FROM recurring_overrides WHERE bank_card = :accountName")
    suspend fun getByAccountName(accountName: String): List<RecurringOverride>
}