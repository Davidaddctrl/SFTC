package com.davidlukash.bankapp.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.davidlukash.bankapp.BankCard
import com.davidlukash.bankapp.entry.Entry

@Database(entities = [BankCard::class, Entry::class, SelectedCategory::class, Category::class], version = 5, exportSchema = false)
@TypeConverters(Converters::class)
abstract class Database : RoomDatabase() {
    abstract fun cardDao(): CardDao
    abstract fun entryDao(): EntryDao
    abstract fun categoryDao(): CategoryDao
    abstract fun selectedCategoryDao(): SelectedCategoryDao
}