package com.davidlukash.bankapp.migrated.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.davidlukash.bankapp.legacy.database.entity.Account
import com.davidlukash.bankapp.legacy.database.dao.AccountDao
import com.davidlukash.bankapp.legacy.database.dao.CategoryDao
import com.davidlukash.bankapp.legacy.database.dao.TransactionDao
import com.davidlukash.bankapp.legacy.database.dao.RecurringOverrideDao
import com.davidlukash.bankapp.legacy.database.dao.RecurringTransactionDao
import com.davidlukash.bankapp.legacy.database.dao.SelectedCategoryDao
import com.davidlukash.bankapp.legacy.database.dao.SelectedRecurringCategoryDao
import com.davidlukash.bankapp.legacy.database.dao.SettingsDao
import com.davidlukash.bankapp.legacy.database.entity.Category
import com.davidlukash.bankapp.legacy.database.entity.RecurringOverride
import com.davidlukash.bankapp.legacy.database.entity.RecurringTransaction
import com.davidlukash.bankapp.legacy.database.entity.SelectedCategory
import com.davidlukash.bankapp.legacy.database.entity.SelectedRecurringCategory
import com.davidlukash.bankapp.legacy.database.entity.Settings
import com.davidlukash.bankapp.legacy.database.entity.Transaction

@Database(entities = [
    Account::class,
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
    abstract fun cardDao(): AccountDao
    abstract fun transactionDao(): TransactionDao
    abstract fun categoryDao(): CategoryDao
    abstract fun selectedCategoryDao(): SelectedCategoryDao
    abstract fun settingsDao(): SettingsDao
    abstract fun recurringTransactionDao(): RecurringTransactionDao
    abstract fun selectedRecurringCategoryDao(): SelectedRecurringCategoryDao
    abstract fun recurringOverrideDao(): RecurringOverrideDao
}