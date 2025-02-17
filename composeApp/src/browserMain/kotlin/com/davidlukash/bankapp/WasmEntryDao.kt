package com.davidlukash.bankapp

import com.davidlukash.bankapp.database.EntryDao
import com.davidlukash.bankapp.entry.Entry
import kotlinx.datetime.LocalDate

class WasmEntryDao() : EntryDao {
    override suspend fun getEntriesByCard(cardName: String): List<Entry> {
        return getEntries().filter { it.cardName == cardName }
    }

    override suspend fun getEntriesByCardAndDate(
        cardName: String,
        date: LocalDate
    ): List<Entry> {
        return getEntries().filter { it.cardName == cardName && it.date == date }
    }

    override suspend fun insertEntry(entry: Entry) {
        overwriteEntries(
            getEntries() + entry
        )
    }

    override suspend fun updateEntry(entry: Entry) {
        val entries = getEntries()
        val foundEntry = entries.find { it.id == entry.id }
        if (foundEntry != null) {
            foundEntry.date = entry.date
            foundEntry.money = entry.money
            foundEntry.description = entry.description
            foundEntry.type = entry.type
            overwriteEntries(
                entries
            )
        }
    }

    override suspend fun deleteEntry(entry: Entry) {
        overwriteEntries(
            getEntries().filter { it.id != entry.id }
        )
    }

    override suspend fun deleteByCard(cardName: String) {
        overwriteEntries(
            getEntries().filter { entry ->
                entry.cardName != cardName
            }
        )
    }

    override suspend fun getEntriesBeforeDate(
        cardName: String,
        endDate: LocalDate
    ): List<Entry> {
        return getEntries().filter { it.cardName == cardName && it.date < endDate }
    }

    override suspend fun getAllEntries(): List<Entry> {
        return getEntries()
    }

    override suspend fun deleteAll() {
        overwriteEntries(listOf())
    }


}
