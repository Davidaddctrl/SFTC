package com.davidlukash.bankapp

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters



@Database(entities = [DataBankCard::class, DataEntry::class], version = 4, exportSchema = false)
@TypeConverters(Converters::class)
abstract class DataDatabase : RoomDatabase() {
    abstract fun cardDao(): DataCardDao
    abstract fun entryDao(): DataEntryDao
}