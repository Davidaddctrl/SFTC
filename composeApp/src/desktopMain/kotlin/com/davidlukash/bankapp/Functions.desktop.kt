package com.davidlukash.bankapp

import androidx.room.Room
import com.davidlukash.bankapp.migrated.database.Database
import com.davidlukash.bankapp.legacy.License
import java.io.File
import java.nio.file.Paths

actual fun getLicense(type: License): String =
    object {}.javaClass.getResourceAsStream("/" + type.name.toList().joinToString(separator = "") { it.lowercase() } + ".txt")
        ?.bufferedReader()?.use { it.readText() } ?: "License not found"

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

actual fun getDatabase(): Database {
    return buildDatabase(
        Room.databaseBuilder<Database>(
            getDatabasePath().absolutePath
        )
    )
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

fun getDatabasePath(): File {
    return File(getFilesFolder(), "database.db")
}