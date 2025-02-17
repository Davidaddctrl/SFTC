package com.davidlukash.bankapp

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface DataCardDao {
    @Query("Select * from bankCards")
    suspend fun getCards(): List<DataBankCard>

    @Query("SELECT * FROM bankCards WHERE name = :name")
    suspend fun getCardByName(name: String): DataBankCard?

    @Delete
    suspend fun delete(bankCard: DataBankCard)

    @Query("INSERT INTO bankCards(name) VALUES (:name)")
    suspend fun insert(name: String)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCard(bankCard: DataBankCard)

    @Query("DELETE FROM bankCards")
    suspend fun deleteAll()
}