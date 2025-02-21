package com.davidlukash.bankapp

import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.davidlukash.bankapp.database.Database
import com.davidlukash.bankapp.database.migrations.Migration4To5
import com.davidlukash.bankapp.database.migrations.Migration5To6
import com.davidlukash.bankapp.database.migrations.Migration6To7
import java.io.File
import java.nio.file.Paths

actual fun getPlatform(): Platform {
    val osName = System.getProperty("os.name")
    val isLinux = osName.startsWith("Linux")
    val isWindows = osName.startsWith("Windows")

    return if (isLinux) {
        Platform.LINUX
    } else if (isWindows) {
        Platform.WINDOWS
    } else {
        Platform.UNKNOWN
    }
}


fun getFilesFolder(): String {
    val platform = getPlatform()
    val userFolder = System.getProperty("user.home")!!
    return if (System.getenv("DEBUG") != null) {
        File(".")
    } else {
        when (platform) {
            Platform.LINUX -> File(userFolder, ".SimpleFinance")
            Platform.WINDOWS -> Paths.get(userFolder, "AppData", "Local", "SimpleFinance").toFile()
            else -> File(".")
        }
    }.absolutePath
}

actual fun getDatabase(): Database {
    return buildDatabase(Room.databaseBuilder<Database>(
        getDatabasePath().absolutePath
    ))
}

fun getDatabasePath(): File {
    return File(getFilesFolder(), "database.db")
}