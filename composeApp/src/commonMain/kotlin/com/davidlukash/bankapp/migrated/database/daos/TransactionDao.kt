package com.davidlukash.bankapp.migrated.database.daos

import androidx.room.Dao
import androidx.room.Query
import com.davidlukash.bankapp.migrated.database.entities.Transaction
import kotlinx.datetime.LocalDate


@Dao
interface TransactionDao : BaseDao<Transaction> {
    @Query("SELECT * from entries WHERE card_name = :cardName")
    suspend fun getByCardName(cardName: String): List<Transaction>

    @Query("SELECT * from entries WHERE card_name = :cardName and date = :date")
    suspend fun getByCardNameAndDate(cardName: String, date: LocalDate): List<Transaction>

    @Query("SELECT * FROM entries WHERE date < :endDate and card_name = :cardName")
    suspend fun getBeforeDateByCardName(cardName: String, endDate: LocalDate): List<Transaction>

    @Query("SELECT * FROM entries")
    suspend fun getAll(): List<Transaction>

    @Query("DELETE FROM entries")
    suspend fun deleteAll()
}