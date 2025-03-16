package com.davidlukash.bankapp.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.davidlukash.bankapp.BankCard
import com.davidlukash.bankapp.database.dao.CardDao
import com.davidlukash.bankapp.database.dao.CategoryDao
import com.davidlukash.bankapp.database.dao.EntryDao
import com.davidlukash.bankapp.database.dao.RecurringOverrideDao
import com.davidlukash.bankapp.database.dao.RecurringTransactionDao
import com.davidlukash.bankapp.database.dao.SelectedCategoryDao
import com.davidlukash.bankapp.database.dao.SelectedRecurringCategoryDao
import com.davidlukash.bankapp.database.dao.SettingsDao
import com.davidlukash.bankapp.database.entry.Transaction

@Database(entities = [
    BankCard::class,
    Transaction::class,
    SelectedCategory::class,
    Category::class,
    Settings::class,
    RecurringTransaction::class,
    SelectedRecurringCategory::class,
    RecurringOverride::class
                     ],
    version = 10, exportSchema = true)
@TypeConverters(Converters::class)
abstract class Database : RoomDatabase() {
    abstract fun cardDao(): CardDao
    abstract fun entryDao(): EntryDao
    abstract fun categoryDao(): CategoryDao
    abstract fun selectedCategoryDao(): SelectedCategoryDao
    abstract fun settingsDao(): SettingsDao
    abstract fun recurringTransactionDao(): RecurringTransactionDao
    abstract fun selectedRecurringCategoryDao(): SelectedRecurringCategoryDao
    abstract fun recurringOverrideDao(): RecurringOverrideDao
}