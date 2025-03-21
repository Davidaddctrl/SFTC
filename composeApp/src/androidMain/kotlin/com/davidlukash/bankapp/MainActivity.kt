package com.davidlukash.bankapp

import android.content.res.AssetManager
import android.net.wifi.WifiManager
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.room.Room
import com.davidlukash.bankapp.database.Database
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.defaultForFileExtension
import io.ktor.server.application.install
import io.ktor.server.cio.CIO
import io.ktor.server.engine.embeddedServer
import io.ktor.server.http.content.static
import io.ktor.server.http.content.staticFiles
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.response.respondFile
import io.ktor.server.response.respondText
import io.ktor.server.routing.get
import io.ktor.server.routing.route
import io.ktor.server.routing.routing
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.io.IOException
import java.io.File


class MainActivity : ComponentActivity() {
    private var serverJob: Job? = null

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
        filesFolder = filesDir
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

    override fun onStart() {
        super.onStart()
        // Start the Ktor server when the activity starts
        startKtorServer()
    }

    override fun onStop() {
        super.onStop()
        // Stop the Ktor server when the activity stops
        stopKtorServer()
    }

    private fun startKtorServer() {
        serverJob = CoroutineScope(Dispatchers.IO).launch {
            embeddedServer(CIO, port = 8080, host = "127.0.0.1") {
                install(ContentNegotiation) {}
                routing {
                    get("/chart.html") {
                        call.respondText(contentType = ContentType.defaultForFileExtension(".html"), HttpStatusCode.OK) {
                            val bytes = assets.open("chart.html").readBytes()
                            bytes.toString(Charsets.UTF_8)
                        }
                    }

                    get("chart.js") {
                        call.respondText(contentType = ContentType.defaultForFileExtension(".js"), HttpStatusCode.OK) {
                            val bytes = assets.open("chart.js").readBytes()
                            bytes.toString(Charsets.UTF_8)
                        }
                    }
                }
            }.start(wait = false)
        }
    }

    private fun stopKtorServer() {
        serverJob?.cancel()
    }


    companion object {
        var filesFolder: File? = null
        var db: Database? = null
        var wifiManager: WifiManager? = null
        var assets: AssetManager? = null
    }
}