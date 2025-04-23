package com.davidlukash.bankapp.legacy.database.repository

import com.davidlukash.bankapp.migrated.database.entities.RecurringTransaction
import com.davidlukash.bankapp.migrated.database.daos.RecurringTransactionDao
import kotlinx.coroutines.flow.Flow

class RecurringTransactionRepository(override val dao: RecurringTransactionDao) : BaseRepository<RecurringTransaction>() {
    fun getAll(): Flow<List<RecurringTransaction>> = dao.getAll()
    suspend fun deleteAll() = dao.deleteAll()
    suspend fun getAllAsList(): List<RecurringTransaction> = dao.getAllAsList()
    suspend fun getByCardNameAsList(cardName: String): List<RecurringTransaction> = dao.getByCardNameAsList(cardName)
    fun getByCardName(cardName: String): Flow<List<RecurringTransaction>> = dao.getByCardName(cardName)
}