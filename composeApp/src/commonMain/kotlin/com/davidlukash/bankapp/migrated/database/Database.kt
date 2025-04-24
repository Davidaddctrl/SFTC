package com.davidlukash.bankapp.migrated.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.davidlukash.bankapp.migrated.database.daos.AccountDao
import com.davidlukash.bankapp.migrated.database.daos.CategoryDao
import com.davidlukash.bankapp.migrated.database.daos.RecurringOverrideDao
import com.davidlukash.bankapp.migrated.database.daos.RecurringTransactionDao
import com.davidlukash.bankapp.migrated.database.daos.SelectedCategoryDao
import com.davidlukash.bankapp.migrated.database.daos.SelectedRecurringCategoryDao
import com.davidlukash.bankapp.migrated.database.daos.SettingsDao
import com.davidlukash.bankapp.migrated.database.daos.TransactionDao
import com.davidlukash.bankapp.migrated.database.entities.Account
import com.davidlukash.bankapp.migrated.database.entities.Category
import com.davidlukash.bankapp.migrated.database.entities.RecurringOverride
import com.davidlukash.bankapp.migrated.database.entities.RecurringTransaction
import com.davidlukash.bankapp.migrated.database.entities.SelectedCategory
import com.davidlukash.bankapp.migrated.database.entities.SelectedRecurringCategory
import com.davidlukash.bankapp.migrated.database.entities.Settings
import com.davidlukash.bankapp.migrated.database.entities.Transaction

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
    abstract fun accountDao(): AccountDao
    abstract fun transactionDao(): TransactionDao
    abstract fun categoryDao(): CategoryDao
    abstract fun selectedCategoryDao(): SelectedCategoryDao
    abstract fun settingsDao(): SettingsDao
    abstract fun recurringTransactionDao(): RecurringTransactionDao
    abstract fun selectedRecurringCategoryDao(): SelectedRecurringCategoryDao
    abstract fun recurringOverrideDao(): RecurringOverrideDao
}