package com.davidlukash.bankapp.legacy.database.repository

import com.davidlukash.bankapp.migrated.database.entities.Account
import com.davidlukash.bankapp.migrated.database.daos.AccountDao

class AccountRepository(override val dao: AccountDao) : BaseRepository<Account>() {
    suspend fun getAll(): List<Account> = dao.getAllAsList()

    suspend fun deleteAll() = dao.deleteAll()
}