package com.davidlukash.bankapp

import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.room.RoomDatabase
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.davidlukash.bankapp.legacy.License
import com.davidlukash.bankapp.migrated.database.Database
import com.davidlukash.bankapp.migrated.database.migrations.Migration4To5
import com.davidlukash.bankapp.migrated.database.migrations.Migration5To6
import com.davidlukash.bankapp.migrated.database.migrations.Migration6To7
import com.davidlukash.bankapp.migrated.database.migrations.Migration7To8
import com.davidlukash.bankapp.migrated.database.migrations.Migration8To9
import com.davidlukash.bankapp.migrated.database.migrations.Migration9To10
import com.davidlukash.bankapp.legacy.db
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import java.io.File
import java.net.ServerSocket
import java.text.NumberFormat
import java.util.*
import kotlin.math.pow
import kotlin.random.Random

expect fun getDatabase(): Database

val database: Database get() = getDatabase()

fun buildDatabase(builder: RoomDatabase.Builder<Database>): Database =
    builder.addMigrations(
        Migration4To5,
        Migration5To6,
        Migration6To7,
        Migration7To8,
        Migration8To9,
        Migration9To10,
    ).setDriver(BundledSQLiteDriver()).build()

val isDarkTheme: Boolean
    @Composable get() {
        val settings by remember { db.settingsDao().get() }.collectAsState(initial = com.davidlukash.bankapp.migrated.database.entities.Settings())
        return settings.dark_theme_enabled
    }


fun getRandomAvailablePort(): Int {
    var port: Int
    var serverSocket: ServerSocket? = null

    try {
        // Try to get a random port between 1024 and 65535
        port = Random.nextInt(1024, 65536)

        // Bind to the port and check if it's available
        serverSocket = ServerSocket(port)
        serverSocket.reuseAddress = true
    } catch (_: Exception) {
        // If the port is already in use, try again
        return getRandomAvailablePort()
    } finally {
        serverSocket?.close()
    }

    return port
}

expect fun getLicense(type: License): String

fun format(number: Double): String = String.format("%.2f", number)
fun formatMoney(money: Double): String = NumberFormat.getCurrencyInstance(Locale.UK).format(money)

val Color.luminance get(): Float {
    // Convert the Color's RGBA components to values between 0 and 1
    val r = red
    val g = green
    val b = blue

    // Apply gamma correction (linearize the values)
    val rLinear = if (r <= 0.03928f) r / 12.92f else ((r + 0.055f) / 1.055f).pow(2.4f)
    val gLinear = if (g <= 0.03928f) g / 12.92f else ((g + 0.055f) / 1.055f).pow(2.4f)
    val bLinear = if (b <= 0.03928f) b / 12.92f else ((b + 0.055f) / 1.055f).pow(2.4f)

    // Calculate luminance
    return 0.2126f * rLinear + 0.7152f * gLinear + 0.0722f * bLinear
}

val Color.isDark get(): Boolean {
    return luminance <= 0.5f
}

val Color.isLight get(): Boolean {
    return luminance > 0.5f
}

fun Modifier.horizontalLazyRowScroll(coroutineScope: CoroutineScope, lazyState: LazyListState): Modifier {
    return this.pointerInput(Unit) {
        detectHorizontalDragGestures { change, dragAmount ->
            coroutineScope.launch {
                lazyState.scrollBy(-dragAmount)
            }
        }
    }
        .pointerInput(Unit) {
            awaitPointerEventScope {
                while (true) {
                    val event = awaitPointerEvent()
                    val scrollDelta = event.changes.firstOrNull()?.scrollDelta?.y
                    if (scrollDelta != null && scrollDelta != 0f) {
                        coroutineScope.launch {
                            lazyState.scrollBy(scrollDelta * 96)
                        }
                    }
                }
            }
        }
}