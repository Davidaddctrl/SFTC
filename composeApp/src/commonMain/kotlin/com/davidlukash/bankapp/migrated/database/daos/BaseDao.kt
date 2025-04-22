package com.davidlukash.bankapp.migrated.database.daos

import androidx.room.Delete
import androidx.room.Update
import androidx.room.Upsert

interface BaseDao<T> {
    @Upsert
    suspend fun insert(entity: T)

    @Update
    suspend fun update(entity: T)

    @Delete
    suspend fun delete(entity: T)

    @Delete
    suspend fun delete(entities: List<T>)

    @Upsert
    suspend fun insertAll(entities: List<T>)
}