package com.davidlukash.bankapp.migrated.database.daos

import androidx.room.Dao
import androidx.room.Query
import com.davidlukash.bankapp.migrated.database.entities.Settings
import kotlinx.coroutines.flow.Flow

@Dao
interface SettingsDao : BaseDao<Settings> {
    @Query("SELECT * FROM settings LIMIT 1")
    suspend fun getObject(): Settings?

    @Query("SELECT * FROM settings LIMIT 1")
    fun get(): Flow<Settings>
}