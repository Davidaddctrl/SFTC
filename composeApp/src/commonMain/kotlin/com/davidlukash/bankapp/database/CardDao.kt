package com.davidlukash.bankapp.database

import com.davidlukash.bankapp.BankCard
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface CardDao {
    @Query("Select * from bankCards")
    suspend fun getCards(): List<BankCard>

    @Query("SELECT * FROM bankCards WHERE name = :name")
    suspend fun getCardByName(name: String): BankCard?

    @Delete
    suspend fun delete(bankCard: BankCard)

    @Query("INSERT INTO bankCards(name) VALUES (:name)")
    suspend fun insert(name: String)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCard(bankCard: BankCard)

    @Query("DELETE FROM bankCards")
    suspend fun deleteAll()
}