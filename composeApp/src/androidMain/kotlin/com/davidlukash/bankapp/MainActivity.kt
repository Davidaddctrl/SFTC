package com.davidlukash.bankapp

import android.content.pm.ActivityInfo
import android.content.res.AssetManager
import android.net.wifi.WifiManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.annotation.RequiresApi
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpSize
import androidx.room.Room
import com.davidlukash.bankapp.legacy.init
import com.davidlukash.bankapp.migrated.database.Database
import com.davidlukash.bankapp.migrated.ui.App
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.cio.*
import io.ktor.server.engine.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.io.IOException
import java.io.File


class MainActivity : ComponentActivity() {
    private var serverJob: Job? = null

    @RequiresApi(Build.VERSION_CODES.S)
    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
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
            val windowSizeClass = calculateWindowSizeClass(this@MainActivity)

            // Adjust orientation based on window size class
            if ((windowSizeClass.widthSizeClass == WindowWidthSizeClass.Compact)) {
                requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            } else {
                requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            }

            MaterialTheme(
                colorScheme = if (isSystemInDarkTheme()) dynamicDarkColorScheme(LocalContext.current) else dynamicLightColorScheme(
                    LocalContext.current
                ),
            ) {
                App(
                    calculateWindowSizeClass(this@MainActivity)
                )
            }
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
                        call.respondText(
                            contentType = ContentType.defaultForFileExtension(".html"),
                            HttpStatusCode.OK
                        ) {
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

@OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
@Composable
@Preview
fun AppPreview() {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        App(WindowSizeClass.calculateFromSize(DpSize(maxWidth, maxHeight)))
    }
}