package com.davidlukash.bankapp

import com.davidlukash.bankapp.database.CardDao

class CardDaoAdapter(val realDao: DataCardDao): CardDao {
    override suspend fun getCards(): List<BankCard> {
        return realDao.getCards().map { it.fromData() }
    }

    override suspend fun getCardByName(name: String): BankCard? {
        return realDao.getCardByName(name)?.fromData()
    }

    override suspend fun delete(bankCard: BankCard) {
        realDao.delete(bankCard.toData())
    }

    override suspend fun insert(name: String) {
        realDao.insert(name)
    }

    override suspend fun insertCard(bankCard: BankCard) {
        realDao.insertCard(bankCard.toData())
    }

    override suspend fun deleteAll() {
        realDao.deleteAll()
    }
}