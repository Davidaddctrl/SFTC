package com.davidlukash.bankapp

import com.davidlukash.bankapp.legacy.License
import com.davidlukash.bankapp.migrated.database.Database

actual fun getDatabase(): Database {
    return MainActivity.db!!
}

actual fun getLicense(type: License): String =

    try {
        MainActivity.assets!!.open(type.name.toList().joinToString(separator = "") { it.lowercase() } + ".txt").reader()
            .use { it.readText() }
    } catch (e: Exception) {
        e.printStackTrace()
        "License not found"
    }
