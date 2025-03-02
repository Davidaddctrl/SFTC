package com.davidlukash.bankapp

import android.content.res.AssetManager
import android.net.wifi.WifiManager
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.room.Room
import com.davidlukash.bankapp.database.Database
import kotlinx.io.IOException
import java.io.File


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        migrateDatabaseIfNeeded()
        db = buildDatabase(
            Room.databaseBuilder(
                context = applicationContext,
                Database::class.java,
                getDatabasePath("database.db").absolutePath
            )
        )
        wifiManager = applicationContext.getSystemService(WIFI_SERVICE) as WifiManager
        Companion.assets = applicationContext.assets
        init()
        setContent {
            App()
        }

    }

    private fun migrateDatabaseIfNeeded() {
        val oldDbFile = File(applicationContext.filesDir, "database.db")
        val newDbFile = applicationContext.getDatabasePath("database.db") // Correct Room location

        // Only migrate if the old database exists and the new one doesn't
        if (oldDbFile.exists() && !newDbFile.exists()) {
            try {
                // Ensure parent directory exists for the new database location
                newDbFile.parentFile?.mkdirs()

                // Move the main database file
                oldDbFile.copyTo(newDbFile, overwrite = true)

                // Move associated WAL and SHM files if they exist
                val oldWalFile = File(applicationContext.filesDir, "database.db-wal")
                val oldShmFile = File(applicationContext.filesDir, "database.db-shm")

                val newWalFile = File(newDbFile.absolutePath + "-wal")
                val newShmFile = File(newDbFile.absolutePath + "-shm")

                if (oldWalFile.exists()) oldWalFile.copyTo(newWalFile, overwrite = true)
                if (oldShmFile.exists()) oldShmFile.copyTo(newShmFile, overwrite = true)

                // Delete old database files after successful migration
                oldDbFile.delete()
                oldWalFile.delete()
                oldShmFile.delete()

                Log.d("DatabaseMigration", "Database successfully migrated to ${newDbFile.absolutePath}")

            } catch (e: IOException) {
                e.printStackTrace()
                Log.e("DatabaseMigration", "Failed to migrate database: ${e.message}")
            }
        }
    }


    companion object {
        var db: Database? = null
        var wifiManager: WifiManager? = null
        var assets: AssetManager? = null
    }
}