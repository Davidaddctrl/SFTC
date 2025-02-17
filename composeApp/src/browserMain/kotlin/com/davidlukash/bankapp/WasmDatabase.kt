package com.davidlukash.bankapp

import com.davidlukash.bankapp.database.CardDao
import com.davidlukash.bankapp.database.Database
import com.davidlukash.bankapp.database.EntryDao

class WasmDatabase : Database {
    override fun cardDao(): CardDao = WasmCardDao()

    override fun entryDao(): EntryDao = WasmEntryDao()

}