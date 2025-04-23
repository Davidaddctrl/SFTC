package com.davidlukash.bankapp.legacy.database.repository

import com.davidlukash.bankapp.migrated.database.daos.BaseDao

abstract class BaseRepository<T>() {
    abstract val dao: BaseDao<T>
    suspend fun insert(entity: T) {
        dao.insert(entity)
    }

    suspend fun update(entity: T) {
        dao.update(entity)
    }

    suspend fun delete(entity: T) {
        dao.delete(entity)
    }

    suspend fun deleteAll(entityList: List<T>) {
        dao.delete(entityList)
    }

    suspend fun insertAll(entityList: List<T>) {
        dao.insertAll(entityList)
    }
}
