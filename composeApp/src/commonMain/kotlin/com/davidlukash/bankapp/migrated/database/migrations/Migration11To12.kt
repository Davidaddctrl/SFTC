package com.davidlukash.bankapp.migrated.database.migrations

import androidx.room.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL

object Migration11To12 : Migration(11, 12) {
    override fun migrate(connection: SQLiteConnection) {
        connection.execSQL("ALTER TABLE entries ADD COLUMN notes TEXT NOT NULL DEFAULT ''")
        connection.execSQL("ALTER TABLE recurring_transactions ADD COLUMN notes TEXT NOT NULL DEFAULT ''")
    }
}