package com.davidlukash.bankapp.legacy.database.repository

import com.davidlukash.bankapp.migrated.database.entities.Transaction
import com.davidlukash.bankapp.migrated.database.daos.TransactionDao
import kotlinx.datetime.LocalDate

class TransactionRepository(override val dao: TransactionDao) : BaseRepository<Transaction>() {
    suspend fun getByCardName(cardName: String): List<Transaction> = dao.getByCardName(cardName)
    suspend fun getByCardNameAndDate(cardName: String, date: LocalDate): List<Transaction> = dao.getByCardNameAndDate(cardName, date)
    suspend fun getBeforeDateByCardName(cardName: String, endDate: LocalDate): List<Transaction> = dao.getBeforeDateByCardName(cardName, endDate)
    suspend fun getAll(): List<Transaction> = dao.getAll()
    suspend fun deleteAll() = dao.deleteAll()
}