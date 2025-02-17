package com.davidlukash.bankapp

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.datetime.LocalDate
import java.math.BigDecimal
import java.util.UUID

@Dao
interface DataEntryDao {
    @Query("SELECT * from entries WHERE cardName = :cardName")
    suspend fun getEntriesByCard(cardName: String): List<DataEntry>

    @Query("SELECT * from entries WHERE cardName = :cardName and date = :date")
    suspend fun getEntriesByCardAndDate(cardName: String, date: LocalDate): List<DataEntry>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntry(entry: DataEntry)

    @Update
    suspend fun updateEntry(entry: DataEntry)

    @Delete
    suspend fun deleteEntry(entry: DataEntry)

    @Query("DELETE FROM entries where cardName = :cardName")
    suspend fun deleteByCard(cardName: String)

    @Query("SELECT * FROM entries WHERE date < :endDate and cardName = :cardName")
    suspend fun getEntriesBeforeDate(cardName: String, endDate: LocalDate): List<DataEntry>

    @Query("SELECT * FROM entries")
    suspend fun getAllEntries(): List<DataEntry>

    @Query("DELETE FROM entries")
    suspend fun deleteAll()
}