package com.davidlukash.bankapp.migrated.database.migrations

import androidx.room.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL

object Migration10To11 : Migration(10, 11) {
    override fun migrate(connection: SQLiteConnection) {
        connection.execSQL("ALTER TABLE bank_cards ADD COLUMN color INTEGER NOT NULL DEFAULT 0")
    }
}