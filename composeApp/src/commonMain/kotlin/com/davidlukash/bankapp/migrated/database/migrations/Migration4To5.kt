package com.davidlukash.bankapp.migrated.database.migrations

import androidx.room.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL

object Migration4To5: Migration(4, 5) {
    override fun migrate(connection: SQLiteConnection) {
        // SQL statement to create the new "categories" table
        connection.execSQL(
            "CREATE TABLE IF NOT EXISTS categories (" +
                    "name TEXT NOT NULL PRIMARY KEY, " +
                    "color INTEGER NOT NULL)"
        )
        connection.execSQL(
            "CREATE TABLE IF NOT EXISTS selectedCategories (" +
                    "name TEXT NOT NULL, " +
                    "entry_uuid TEXT NOT NULL, " +
                    "id TEXT NOT NULL PRIMARY KEY)"
        )
    }
}
