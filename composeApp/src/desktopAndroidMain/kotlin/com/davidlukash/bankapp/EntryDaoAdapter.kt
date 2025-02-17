package com.davidlukash.bankapp

import com.davidlukash.bankapp.database.EntryDao
import com.davidlukash.bankapp.entry.Entry
import kotlinx.datetime.LocalDate

class EntryDaoAdapter(val realDao: DataEntryDao): EntryDao {
    override suspend fun getEntriesByCard(cardName: String): List<Entry> {
        return realDao.getEntriesByCard(cardName).map { it.fromData()}
    }

    override suspend fun getEntriesByCardAndDate(
        cardName: String,
        date: LocalDate
    ): List<Entry> {
        return realDao.getEntriesByCardAndDate(cardName, date).map { it.fromData() }
    }

    override suspend fun insertEntry(entry: Entry) {
        realDao.insertEntry(entry.toData())
    }

    override suspend fun updateEntry(entry: Entry) {
        realDao.updateEntry(entry.toData())
    }

    override suspend fun deleteEntry(entry: Entry) {
        realDao.deleteEntry(entry.toData())
    }

    override suspend fun deleteByCard(cardName: String) {
       realDao.deleteByCard(cardName)
    }

    override suspend fun getEntriesBeforeDate(
        cardName: String,
        endDate: LocalDate
    ): List<Entry> {
        return realDao.getEntriesBeforeDate(cardName, endDate).map { it.fromData() }
    }

    override suspend fun getAllEntries(): List<Entry> {
        return realDao.getAllEntries().map { it.fromData() }
    }

    override suspend fun deleteAll() {
        realDao.deleteAll()
    }

}