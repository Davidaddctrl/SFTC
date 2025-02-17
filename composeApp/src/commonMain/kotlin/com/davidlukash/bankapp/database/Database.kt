package com.davidlukash.bankapp.database

interface Database {
    fun cardDao(): CardDao
    fun entryDao(): EntryDao
}