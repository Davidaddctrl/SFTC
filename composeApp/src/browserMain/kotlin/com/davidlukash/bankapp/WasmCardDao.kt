package com.davidlukash.bankapp

import com.davidlukash.bankapp.database.CardDao

class WasmCardDao() : CardDao {
    override suspend fun getCards(): List<BankCard> {
        return com.davidlukash.bankapp.getCards()
    }

    override suspend fun getCardByName(name: String): BankCard? {
        return getCards().find { it.name == name }
    }

    override suspend fun delete(bankCard: BankCard) {
        overwriteCards(
            getCards().filter { it.name != bankCard.name }
        )
    }

    override suspend fun insert(name: String) {
        overwriteCards(
            getCards() + BankCard(name = name)
        )
    }

    override suspend fun insertCard(bankCard: BankCard) {
        overwriteCards(
            getCards() + bankCard
        )
    }

    override suspend fun deleteAll() {
        overwriteCards(
            listOf()
        )
    }
}