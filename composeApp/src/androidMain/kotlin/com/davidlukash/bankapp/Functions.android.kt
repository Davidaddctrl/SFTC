package com.davidlukash.bankapp

import java.io.File
import com.davidlukash.bankapp.database.Database

fun getFilesFolder(): String {
    return MainActivity.filesDir!!
}

actual fun getDatabase(): Database {
    return MainActivity.db!!
}

fun getDatabasePath(): File {
    return File(getFilesFolder(), "database.db")
}

