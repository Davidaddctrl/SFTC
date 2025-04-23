package com.davidlukash.bankapp.legacy.database.repository

import com.davidlukash.bankapp.migrated.database.entities.SelectedCategory
import com.davidlukash.bankapp.migrated.database.daos.SelectedCategoryDao
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class SelectedCategoryRepository(override val dao: SelectedCategoryDao) : BaseRepository<SelectedCategory>() {
    fun getByTransactionUUID(uuid: UUID): Flow<List<SelectedCategory>> = dao.getByTransactionUUID(uuid)
    suspend fun getByTransactionUUIDAsList(uuid: UUID): List<SelectedCategory> = dao.getByTransactionUUIDAsList(uuid)
    suspend fun getAll(): List<SelectedCategory> = dao.getAll()
    suspend fun deleteByTransactionUUID(uuid: UUID) = dao.deleteByTransactionUUID(uuid)
    suspend fun deleteAll() = dao.deleteAll()
}