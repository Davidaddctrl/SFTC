package com.davidlukash.bankapp.database.dao

import androidx.room.Dao
import androidx.room.Query
import com.davidlukash.bankapp.database.Settings
import kotlinx.coroutines.flow.Flow

@Dao
interface SettingsDao : BaseDao<Settings> {
    @Query("SELECT * FROM settings LIMIT 1")
    suspend fun getObject(): Settings?

    @Query("SELECT * FROM settings LIMIT 1")
    fun get(): Flow<Settings>
}