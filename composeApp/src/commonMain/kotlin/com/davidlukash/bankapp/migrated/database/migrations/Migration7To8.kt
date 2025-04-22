package com.davidlukash.bankapp.migrated.database.migrations

import androidx.room.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL

object Migration7To8 : Migration(7, 8) {
    override fun migrate(connection: SQLiteConnection) {
        connection.execSQL("DROP TABLE recurringOverrides")

        connection.execSQL(
            """
            CREATE TABLE IF NOT EXISTS recurringOverrides (
                money REAL,
                date INTEGER NOT NULL,
                newDate INTEGER,
                enabled INTEGER,
                transactionUuid TEXT NOT NULL,
                bank_card TEXT NOT NULL,
                id TEXT NOT NULL PRIMARY KEY,
                FOREIGN KEY(transactionUuid) REFERENCES recurringTransactions(id) ON DELETE CASCADE
                FOREIGN KEY(bank_card) REFERENCES bankCards(name) ON DELETE CASCADE
            )
            """.trimIndent()
        )

        connection.execSQL("ALTER TABLE recurringOverrides RENAME TO recurring_overrides;")
        connection.execSQL("ALTER TABLE recurringTransactions RENAME TO recurring_transactions;")
        connection.execSQL("ALTER TABLE selectedCategories RENAME TO selected_categories;")
        connection.execSQL("ALTER TABLE selectedRecurringCategories RENAME TO selected_recurring_categories;")
        connection.execSQL("ALTER TABLE bankCards RENAME TO bank_cards;")

        connection.execSQL("ALTER TABLE recurring_overrides RENAME COLUMN transactionUuid TO transaction_uuid;")

        connection.execSQL("ALTER TABLE recurring_overrides RENAME COLUMN newDate TO new_date;")

        connection.execSQL("ALTER TABLE recurring_transactions RENAME COLUMN cardName TO card_name;")

        connection.execSQL("ALTER TABLE recurring_transactions RENAME COLUMN endDateEnabled to end_date_enabled;")

        connection.execSQL("ALTER TABLE recurring_transactions RENAME COLUMN endDate to end_date;")

        connection.execSQL("ALTER TABLE recurring_transactions RENAME COLUMN recurringType to recurring_type;")

        connection.execSQL("ALTER TABLE selected_categories RENAME COLUMN entryUuid TO entry_uuid;")

        connection.execSQL("ALTER TABLE selected_recurring_categories RENAME COLUMN entryUuid TO entry_uuid;")

        connection.execSQL("ALTER TABLE entries RENAME COLUMN cardName TO card_name;")

        connection.execSQL("ALTER TABLE settings RENAME COLUMN allIpAddressesVisible to all_ip_addresses_visible;")

        connection.execSQL(
            """
            CREATE TABLE IF NOT EXISTS recurring_overrides_new (
                id TEXT PRIMARY KEY NOT NULL,
                money REAL,
                date INTEGER NOT NULL,
                new_date INTEGER,
                enabled INTEGER,
                transaction_uuid TEXT NOT NULL,
                bank_card TEXT NOT NULL,
                FOREIGN KEY (transaction_uuid) REFERENCES recurring_transactions(id) ON DELETE CASCADE,
                FOREIGN KEY (bank_card) REFERENCES bank_cards(name) ON DELETE CASCADE
            )
        """
        )

        connection.execSQL(
            """
            INSERT INTO recurring_overrides_new (id, money, date, new_date, enabled, transaction_uuid, bank_card)
            SELECT id, money, date, new_date, enabled, transaction_uuid, bank_card FROM recurring_overrides
        """
        )
        connection.execSQL("DROP TABLE recurring_overrides")
        connection.execSQL("ALTER TABLE recurring_overrides_new RENAME TO recurring_overrides")


        // RecurringTransaction
        connection.execSQL(
            """
            CREATE TABLE IF NOT EXISTS recurring_transactions_new (
                id TEXT PRIMARY KEY NOT NULL,
                money REAL NOT NULL,
                description TEXT NOT NULL,
                type TEXT NOT NULL,
                date INTEGER NOT NULL,
                recurring_type TEXT NOT NULL,
                end_date_enabled INTEGER NOT NULL,
                end_date INTEGER NOT NULL,
                card_name TEXT NOT NULL,
                FOREIGN KEY (card_name) REFERENCES bank_cards(name) ON DELETE CASCADE
            )
        """
        )

        connection.execSQL(
            """
            INSERT INTO recurring_transactions_new (id, money, description, type, date, recurring_type, end_date_enabled, end_date, card_name)
            SELECT id, money, description, type, date, recurring_type, end_date_enabled, end_date, card_name FROM recurring_transactions
        """
        )
        connection.execSQL("DROP TABLE recurring_transactions")
        connection.execSQL("ALTER TABLE recurring_transactions_new RENAME TO recurring_transactions")


        // SelectedCategory
        connection.execSQL(
            """
            CREATE TABLE IF NOT EXISTS selected_categories_new (
                id TEXT PRIMARY KEY NOT NULL,
                name TEXT NOT NULL,
                entry_uuid TEXT NOT NULL,
                FOREIGN KEY (name) REFERENCES categories(name) ON DELETE CASCADE,
                FOREIGN KEY (entry_uuid) REFERENCES entries(id) ON DELETE CASCADE
            )
        """
        )

        connection.execSQL(
            """
            INSERT INTO selected_categories_new (id, name, entry_uuid)
            SELECT id, name, entry_uuid FROM selected_categories
        """
        )
        connection.execSQL("DROP TABLE selected_categories")
        connection.execSQL("ALTER TABLE selected_categories_new RENAME TO selected_categories")


        // SelectedRecurringCategory
        connection.execSQL(
            """
            CREATE TABLE IF NOT EXISTS selected_recurring_categories_new (
                id TEXT PRIMARY KEY NOT NULL,
                name TEXT NOT NULL,
                entry_uuid TEXT NOT NULL,
                FOREIGN KEY (name) REFERENCES categories(name) ON DELETE CASCADE,
                FOREIGN KEY (entry_uuid) REFERENCES recurring_transactions(id) ON DELETE CASCADE
            )
        """
        )

        connection.execSQL(
            """
            INSERT INTO selected_recurring_categories_new (id, name, entry_uuid)
            SELECT id, name, entry_uuid FROM selected_recurring_categories
        """
        )
        connection.execSQL("DROP TABLE selected_recurring_categories")
        connection.execSQL("ALTER TABLE selected_recurring_categories_new RENAME TO selected_recurring_categories")


        // Transaction
        connection.execSQL(
            """
            CREATE TABLE IF NOT EXISTS entries_new (
                id TEXT PRIMARY KEY NOT NULL,
                money REAL NOT NULL,
                description TEXT NOT NULL,
                type TEXT NOT NULL,
                date INTEGER NOT NULL,
                card_name TEXT NOT NULL,
                FOREIGN KEY (card_name) REFERENCES bank_cards(name) ON DELETE CASCADE
            )
        """
        )

        connection.execSQL(
            """
            INSERT INTO entries_new (id, money, description, type, date, card_name)
            SELECT id, money, description, type, date, card_name FROM entries
        """
        )
        connection.execSQL("DROP TABLE entries")
        connection.execSQL("ALTER TABLE entries_new RENAME TO entries")
    }
}