package com.davidlukash.bankapp

import com.davidlukash.bankapp.database.CardDao
import com.davidlukash.bankapp.database.Database
import com.davidlukash.bankapp.database.EntryDao

class DatabaseAdapter(val realDB: DataDatabase): Database {
    override fun cardDao(): CardDao {
        return CardDaoAdapter(realDB.cardDao())
    }

    override fun entryDao(): EntryDao {
        return EntryDaoAdapter(realDB.entryDao())
    }
}