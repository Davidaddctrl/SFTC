package com.davidlukash.bankapp.migrated.database.daos

import androidx.room.Dao
import androidx.room.Query
import com.davidlukash.bankapp.migrated.database.entities.RecurringTransaction
import kotlinx.coroutines.flow.Flow

@Dao
interface RecurringTransactionDao : BaseDao<RecurringTransaction> {
    @Query("SELECT * FROM recurring_transactions")
    fun getAll(): Flow<List<RecurringTransaction>>

    @Query("DELETE FROM recurring_transactions")
    suspend fun deleteAll()

    @Query("SELECT * FROM recurring_transactions")
    suspend fun getAllAsList(): List<RecurringTransaction>

    @Query("SELECT * FROM recurring_transactions WHERE card_name = :cardName")
    suspend fun getByCardNameAsList(cardName: String): List<RecurringTransaction>

    @Query("SELECT * FROM recurring_transactions WHERE card_name = :cardName")
    fun getByCardName(cardName: String): Flow<List<RecurringTransaction>>
}