package com.davidlukash.bankapp

import java.io.File
import com.davidlukash.bankapp.database.Database

actual fun getDatabase(): Database {
    return MainActivity.db!!
}

