package com.davidlukash.bankapp.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.davidlukash.bankapp.entry.Entry
import kotlinx.datetime.LocalDate


@Dao
interface EntryDao {
    @Query("SELECT * from entries WHERE cardName = :cardName")
    suspend fun getEntriesByCard(cardName: String): List<Entry>

    @Query("SELECT * from entries WHERE cardName = :cardName and date = :date")
    suspend fun getEntriesByCardAndDate(cardName: String, date: LocalDate): List<Entry>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntry(entry: Entry)

    @Update
    suspend fun updateEntry(entry: Entry)

    @Delete
    suspend fun deleteEntry(entry: Entry)

    @Query("DELETE FROM entries where cardName = :cardName")
    suspend fun deleteByCard(cardName: String)

    @Query("SELECT * FROM entries WHERE date < :endDate and cardName = :cardName")
    suspend fun getEntriesBeforeDate(cardName: String, endDate: LocalDate): List<Entry>

    @Query("SELECT * FROM entries")
    suspend fun getAllEntries(): List<Entry>

    @Query("DELETE FROM entries")
    suspend fun deleteAll()
}