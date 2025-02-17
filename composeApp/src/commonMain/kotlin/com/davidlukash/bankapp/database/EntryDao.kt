package com.davidlukash.bankapp.database

import com.davidlukash.bankapp.entry.Entry
import kotlinx.datetime.LocalDate


interface EntryDao {
    suspend fun getEntriesByCard(cardName: String): List<Entry>

    suspend fun getEntriesByCardAndDate(cardName: String, date: LocalDate): List<Entry>

    suspend fun insertEntry(entry: Entry)

    suspend fun updateEntry(entry: Entry)

    suspend fun deleteEntry(entry: Entry)

    suspend fun deleteByCard(cardName: String)

    suspend fun getEntriesBeforeDate(cardName: String, endDate: LocalDate): List<Entry>

    suspend fun getAllEntries(): List<Entry>

    suspend fun deleteAll()
}