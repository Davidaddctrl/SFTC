package com.davidlukash.bankapp

import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.davidlukash.bankapp.migrated.database.entities.Settings
import com.davidlukash.bankapp.migrated.database.migrations.Migration10To11
import com.davidlukash.bankapp.migrated.database.migrations.Migration11To12
import com.patrykandpatrick.vico.multiplatform.cartesian.axis.rememberAxisGuidelineComponent
import com.patrykandpatrick.vico.multiplatform.cartesian.marker.CartesianMarker
import com.patrykandpatrick.vico.multiplatform.cartesian.marker.DefaultCartesianMarker
import com.patrykandpatrick.vico.multiplatform.cartesian.marker.rememberDefaultCartesianMarker
import com.patrykandpatrick.vico.multiplatform.common.Fill
import com.patrykandpatrick.vico.multiplatform.common.Insets
import com.patrykandpatrick.vico.multiplatform.common.LayeredComponent
import com.patrykandpatrick.vico.multiplatform.common.component.ShapeComponent
import com.patrykandpatrick.vico.multiplatform.common.component.TextComponent
import com.patrykandpatrick.vico.multiplatform.common.component.rememberShapeComponent
import com.patrykandpatrick.vico.multiplatform.common.component.rememberTextComponent
import com.patrykandpatrick.vico.multiplatform.common.shape.CorneredShape
import com.patrykandpatrick.vico.multiplatform.common.shape.MarkerCorneredShape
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
        Migration10To11,
        Migration11To12,
    ).setDriver(BundledSQLiteDriver()).build()

val isDarkTheme: Boolean
    @Composable get() {
        val settings by remember { db.settingsDao().get() }.collectAsState(initial = Settings())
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

fun Modifier.horizontalLazyGridScroll(coroutineScope: CoroutineScope, lazyState: LazyGridState): Modifier {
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

@Composable
internal fun rememberMarker(
    valueFormatter: DefaultCartesianMarker.ValueFormatter =
        DefaultCartesianMarker.ValueFormatter.default(),
    showIndicator: Boolean = true,
): CartesianMarker {
    val labelBackgroundShape = MarkerCorneredShape(CorneredShape.Corner.Rounded)
    val labelBackground =
        rememberShapeComponent(
            fill = Fill(MaterialTheme.colorScheme.background),
            shape = labelBackgroundShape,
            strokeFill = Fill(MaterialTheme.colorScheme.outline),
            strokeThickness = 1.dp,
        )
    val label =
        rememberTextComponent(
            style =
                TextStyle(
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    fontSize = 12.sp,
                ),
            padding = Insets(8.dp, 4.dp),
            background = labelBackground,
            minWidth = TextComponent.MinWidth.fixed(40.dp),
        )
    val indicatorFrontComponent =
        rememberShapeComponent(Fill(MaterialTheme.colorScheme.surface), CorneredShape.Pill)
    val guideline = rememberAxisGuidelineComponent()
    return rememberDefaultCartesianMarker(
        label = label,
        valueFormatter = valueFormatter,
        indicator =
            if (showIndicator) {
                { color ->
                    LayeredComponent(
                        back = ShapeComponent(Fill(color.copy(alpha = 0.15f)), CorneredShape.Pill),
                        front =
                            LayeredComponent(
                                back = ShapeComponent(fill = Fill(color), shape = CorneredShape.Pill),
                                front = indicatorFrontComponent,
                                padding = Insets(5.dp),
                            ),
                        padding = Insets(10.dp),
                    )
                }
            } else {
                null
            },
        indicatorSize = 36.dp,
        guideline = guideline,
    )
}

fun mixColors(color1: Color, color2: Color, scale: Float): Color {
    val clampedScale = scale.coerceIn(0f, 1f)
    return lerp(color1, color2, clampedScale)
}

fun moneyField(text: String, lastText: String): Pair<Double, String> {
    var input = text
    if (input.isBlank()) {
        input = "0.00"
    }
    if (!input.contains(".")) {
        input = input.dropLast(2) + "." + input.takeLast(2)
    }

    if (lastText.startsWith("0")) {
        input = input.replace("0", "")
    }
    var correctedInput = input.filter { it.isDigit() || it == '.' }

    // Ensure there's only one dot
    val dotCount = correctedInput.count { it == '.' }
    if (dotCount > 1) return Pair(lastText.toDouble(), lastText) // Ignore invalid input with multiple dots

    if (dotCount == 0) {
        correctedInput += "."
    }

    // Add a `0` if the dot is the first character
    if (correctedInput.startsWith(".")) {
        correctedInput = "0$correctedInput"
    }

    // Add a `0` if the dot is the last character
    if (correctedInput.endsWith(".")) {
        correctedInput += "00"
    }

    // Split into integer and decimal parts
    val parts = correctedInput.split('.')
    val integerPart = parts.getOrNull(0).orEmpty()
    val decimalPart = parts.getOrNull(1).orEmpty()

    // Ensure decimal part has at most 2 digits
    var validDecimalPart = decimalPart.take(2)
    if (validDecimalPart.length == 1) {
        validDecimalPart += "0"
    }

    // Combine integer and decimal parts
    val finalValue = if (validDecimalPart.isNotEmpty()) {
        "$integerPart.$validDecimalPart"
    } else {
        integerPart
    }

    return Pair(finalValue.toDouble(), finalValue)
}