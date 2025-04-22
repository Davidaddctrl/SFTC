package com.davidlukash.bankapp.migrated.database.migrations

import androidx.room.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL

object Migration9To10 : Migration(9, 10) {
    override fun migrate(connection: SQLiteConnection) {
        connection.execSQL("ALTER TABLE recurring_overrides RENAME TO recurring_overrides_old")
        connection.execSQL("""
            CREATE TABLE recurring_overrides (
                money REAL,
                date INTEGER NOT NULL,
                enabled INTEGER,
                transaction_uuid TEXT NOT NULL,
                bank_card TEXT NOT NULL,
                id TEXT NOT NULL,
                PRIMARY KEY(id),
                FOREIGN KEY(transaction_uuid) REFERENCES recurring_transactions(id) ON DELETE CASCADE,
                FOREIGN KEY(bank_card) REFERENCES bank_cards(name) ON DELETE CASCADE
            )
        """)
        connection.execSQL("""
            INSERT INTO recurring_overrides (money, date, enabled, transaction_uuid, bank_card, id)
            SELECT money, date, enabled, transaction_uuid, bank_card, id
            FROM recurring_overrides_old
        """)
        connection.execSQL("DROP TABLE recurring_overrides_old")
    }
}