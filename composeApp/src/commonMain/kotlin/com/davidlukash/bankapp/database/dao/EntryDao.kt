package com.davidlukash.bankapp.database.dao

import androidx.room.Dao
import androidx.room.Query
import com.davidlukash.bankapp.database.entry.Entry
import kotlinx.datetime.LocalDate


@Dao
interface EntryDao : BaseDao<Entry> {
    @Query("SELECT * from entries WHERE card_name = :cardName")
    suspend fun getByCardName(cardName: String): List<Entry>

    @Query("SELECT * from entries WHERE card_name = :cardName and date = :date")
    suspend fun getByCardNameAndDate(cardName: String, date: LocalDate): List<Entry>

    @Query("SELECT * FROM entries WHERE date < :endDate and card_name = :cardName")
    suspend fun getBeforeDateByCardName(cardName: String, endDate: LocalDate): List<Entry>

    @Query("SELECT * FROM entries")
    suspend fun getAll(): List<Entry>

    @Query("DELETE FROM entries")
    suspend fun deleteAll()
}