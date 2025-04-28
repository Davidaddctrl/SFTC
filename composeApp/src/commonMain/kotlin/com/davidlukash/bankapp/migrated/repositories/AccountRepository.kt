package com.davidlukash.bankapp.migrated.repositories

import com.davidlukash.bankapp.migrated.database.entities.Account
import com.davidlukash.bankapp.migrated.database.daos.AccountDao
import kotlinx.coroutines.flow.Flow

class AccountRepository(override val dao: AccountDao) : BaseRepository<Account>() {
    suspend fun getAllAsList(): List<Account> = dao.getAllAsList()

    fun getAll(): Flow<List<Account>> = dao.getAll()

    suspend fun getAccountByName(name: String): Account? = dao.getAccountByName(name)

    fun getAccountByNameAsFlow(name: String): Flow<Account?> = dao.getAccountByNameAsFlow(name)

    suspend fun deleteAll() = dao.deleteAll()
}