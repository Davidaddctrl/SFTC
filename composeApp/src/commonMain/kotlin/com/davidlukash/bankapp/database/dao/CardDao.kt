package com.davidlukash.bankapp.database.dao

import com.davidlukash.bankapp.BankCard
import androidx.room.Dao
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CardDao : BaseDao<BankCard> {
    @Query("SELECT * FROM bank_cards")
    suspend fun getAllAsList(): List<BankCard>

    @Query("SELECT * FROM bank_cards")
    fun getAll(): Flow<List<BankCard>>

    @Query("DELETE FROM bank_cards")
    suspend fun deleteAll()
}