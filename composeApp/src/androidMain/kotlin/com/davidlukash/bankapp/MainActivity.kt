 package com.davidlukash.bankapp

import android.net.wifi.WifiManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.davidlukash.bankapp.database.Database
import java.io.File


 class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Companion.filesDir = applicationContext.filesDir.absolutePath
        db = DatabaseAdapter(Room.databaseBuilder(
            context = applicationContext,
            DataDatabase::class.java,
            File(getFilesFolder(), "database.db").absolutePath
        ).fallbackToDestructiveMigration(true).setDriver(BundledSQLiteDriver()).build())
        init()
        wifiManager = applicationContext.getSystemService(WIFI_SERVICE) as WifiManager
        setContent {
            App()
        }
    }
    companion object {
        var filesDir: String? = null
        var db: Database? = null
        var wifiManager: WifiManager? = null
    }
}