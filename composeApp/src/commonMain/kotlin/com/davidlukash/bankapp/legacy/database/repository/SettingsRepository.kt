package com.davidlukash.bankapp.legacy.database.repository

import com.davidlukash.bankapp.legacy.database.entity.Settings
import com.davidlukash.bankapp.legacy.database.dao.SettingsDao
import kotlinx.coroutines.flow.Flow

class SettingsRepository(override val dao: SettingsDao) : BaseRepository<Settings>() {
    suspend fun getObject(): Settings? = dao.getObject()
    fun get(): Flow<Settings> = dao.get()
}