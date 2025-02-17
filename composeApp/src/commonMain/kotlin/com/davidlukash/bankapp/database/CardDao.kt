package com.davidlukash.bankapp.database

import com.davidlukash.bankapp.BankCard

interface CardDao {
    suspend fun getCards(): List<BankCard>

    suspend fun getCardByName(name: String): BankCard?

    suspend fun delete(bankCard: BankCard)

    suspend fun insert(name: String)

    suspend fun insertCard(bankCard: BankCard)

    suspend fun deleteAll()
}