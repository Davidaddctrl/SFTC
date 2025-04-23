package com.davidlukash.bankapp.legacy.database.repository

import com.davidlukash.bankapp.migrated.database.entities.RecurringOverride
import com.davidlukash.bankapp.migrated.database.daos.RecurringOverrideDao
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate
import java.util.UUID

class RecurringOverrideRepository(override val dao: RecurringOverrideDao) : BaseRepository<RecurringOverride>() {
    suspend fun getAll(): List<RecurringOverride> = dao.getAll()
    suspend fun deleteAll() = dao.deleteAll()
    fun getByDateAndTransactionUUID(uuid: UUID, date: LocalDate): Flow<RecurringOverride?> = dao.getByDateAndTransactionUUID(uuid, date)
    suspend fun getByTransactionUUID(uuid: UUID): List<RecurringOverride> = dao.getByTransactionUUID(uuid)
    suspend fun getByAccountName(cardName: String): List<RecurringOverride> = dao.getByAccountName(cardName)
}