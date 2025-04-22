package com.davidlukash.bankapp.migrated.database.migrations

import androidx.room.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL

object Migration6To7 : Migration(6, 7) {
    override fun migrate(connection: SQLiteConnection) {
        connection.execSQL(
            """
            CREATE TABLE IF NOT EXISTS selectedCategories_new (
                id TEXT NOT NULL PRIMARY KEY,
                name TEXT NOT NULL,
                entryUuid TEXT NOT NULL,
                FOREIGN KEY(name) REFERENCES categories(name) ON DELETE CASCADE,
                FOREIGN KEY(entryUuid) REFERENCES entries(id) ON DELETE CASCADE
            )
        """.trimIndent()
        )

        connection.execSQL(
            """
            INSERT INTO selectedCategories_new (id, name, entryUuid)
            SELECT id, name, entryUuid FROM selectedCategories
        """.trimIndent()
        )

        connection.execSQL("DROP TABLE selectedCategories")

        connection.execSQL("ALTER TABLE selectedCategories_new RENAME TO selectedCategories")


        connection.execSQL(
            """
            CREATE TABLE IF NOT EXISTS entries_new (
                id TEXT NOT NULL PRIMARY KEY,
                money REAL NOT NULL,
                description TEXT NOT NULL,
                type TEXT NOT NULL,
                date INTEGER NOT NULL,
                cardName TEXT NOT NULL,
                FOREIGN KEY(cardName) REFERENCES bankCards(name) ON DELETE CASCADE
            )
        """.trimIndent()
        )

        connection.execSQL(
            """
            INSERT INTO entries_new (id, money, description, type, date, cardName)
            SELECT id, money, description, type, date, cardName FROM entries
        """.trimIndent()
        )

        connection.execSQL("DROP TABLE entries")

        connection.execSQL("ALTER TABLE entries_new RENAME TO entries")


        connection.execSQL(
            """
            CREATE TABLE IF NOT EXISTS recurringTransactions (
                money REAL NOT NULL,
                description TEXT NOT NULL,
                type TEXT NOT NULL,
                date INTEGER NOT NULL,
                recurringType TEXT NOT NULL,
                endDateEnabled INTEGER NOT NULL,
                endDate INTEGER NOT NULL,
                cardName TEXT NOT NULL,
                id TEXT NOT NULL PRIMARY KEY,
                FOREIGN KEY(cardName) REFERENCES bankCards(name) ON DELETE CASCADE
            )
            """.trimIndent()
        )


        connection.execSQL(
            """
            CREATE TABLE IF NOT EXISTS selectedRecurringCategories (
                name TEXT NOT NULL,
                entryUuid TEXT NOT NULL,
                id TEXT NOT NULL PRIMARY KEY,
                FOREIGN KEY(name) REFERENCES categories(name) ON DELETE CASCADE,
                FOREIGN KEY(entryUuid) REFERENCES recurringTransactions(id) ON DELETE CASCADE
            )
            """.trimIndent()
        )

        connection.execSQL(
            """
            CREATE TABLE IF NOT EXISTS recurringOverrides (
                money REAL,
                date INTEGER NOT NULL,
                newDate INTEGER,
                enabled INTEGER,
                transactionUuid TEXT NOT NULL,
                id TEXT NOT NULL PRIMARY KEY,
                FOREIGN KEY(transactionUuid) REFERENCES recurringTransactions(id) ON DELETE CASCADE
            )
            """.trimIndent()
        )
    }
}