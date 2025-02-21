package com.davidlukash.bankapp.database.dao

import androidx.room.Dao
import androidx.room.Query
import com.davidlukash.bankapp.database.RecurringOverride
import com.davidlukash.bankapp.database.RecurringTransaction
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate
import java.util.UUID

@Dao
interface RecurringOverrideDao : BaseDao<RecurringOverride> {
    @Query("SELECT * FROM recurring_overrides")
    suspend fun getAll(): List<RecurringOverride>

    @Query("SELECT * FROM recurring_overrides WHERE bank_card = :cardName")
    suspend fun getByCard(cardName: String): List<RecurringOverride>
}