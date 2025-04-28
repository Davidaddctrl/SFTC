package com.davidlukash.bankapp.migrated.database.daos

import com.davidlukash.bankapp.migrated.database.entities.Account
import androidx.room.Dao
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AccountDao : BaseDao<Account> {
    @Query("SELECT * FROM bank_cards")
    suspend fun getAllAsList(): List<Account>

    @Query("SELECT * FROM bank_cards")
    fun getAll(): Flow<List<Account>>

    @Query("SELECT * FROM bank_cards WHERE name = :name")
    suspend fun getAccountByName(name: String): Account?

    @Query("SELECT * FROM bank_cards WHERE name = :name")
    fun getAccountByNameAsFlow(name: String): Flow<Account?>

    @Query("DELETE FROM bank_cards")
    suspend fun deleteAll()
}