package com.davidlukash.bankapp.legacy.database.repository

import com.davidlukash.bankapp.migrated.database.entities.SelectedRecurringCategory
import com.davidlukash.bankapp.migrated.database.daos.SelectedRecurringCategoryDao
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class SelectedRecurringCategoryRepository(override val dao: SelectedRecurringCategoryDao) : BaseRepository<SelectedRecurringCategory>() {
    fun getByTransactionUUID(uuid: UUID): Flow<List<SelectedRecurringCategory>> = dao.getByTransactionUUID(uuid)
    suspend fun getByTransactionUUIDAsList(uuid: UUID): List<SelectedRecurringCategory> = dao.getByTransactionUUIDAsList(uuid)
    suspend fun getAll(): List<SelectedRecurringCategory> = dao.getAll()
    suspend fun deleteByTransactionUUID(uuid: UUID) = dao.deleteByTransactionUUID(uuid)
    suspend fun deleteAll() = dao.deleteAll()
}