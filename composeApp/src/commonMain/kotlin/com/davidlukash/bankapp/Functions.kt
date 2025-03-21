package com.davidlukash.bankapp

import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.room.RoomDatabase
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.davidlukash.bankapp.database.Database
import com.davidlukash.bankapp.database.JSONDatabase
import com.davidlukash.bankapp.database.Settings
import com.davidlukash.bankapp.database.migrations.*
import com.davidlukash.bankapp.screens.SyncScreen
import com.davidlukash.bankapp.screens.SyncScreen.SyncType
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.cio.*
import io.ktor.server.engine.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.plugins.cors.routing.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.util.reflect.*
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import java.io.File
import java.net.Inet4Address
import java.net.InetAddress
import java.net.NetworkInterface
import java.net.ServerSocket
import java.text.NumberFormat
import java.util.*
import kotlin.random.Random

expect fun getDatabase(): Database

fun buildDatabase(builder: RoomDatabase.Builder<Database>): Database =
    builder.addMigrations(
        Migration4To5,
        Migration5To6,
        Migration6To7,
        Migration7To8,
        Migration8To9,
        Migration9To10
    ).setDriver(BundledSQLiteDriver()).build()

var server: EmbeddedServer<CIOApplicationEngine, CIOApplicationEngine.Configuration>? = null

val isDarkTheme: Boolean
    @Composable get() {
        val settings by remember { settingsDao.get() }.collectAsState(initial = Settings())
        return settings.dark_theme_enabled
    }

@Composable
expect fun JetpackWebChart(
    configuration: JsonObject,
    backgroundColor: Color = Color.Transparent,
    modifier: Modifier = Modifier,
)

fun Color.toHtmlColor(): String {
    return "rgba(${(red * 255).toInt()}, ${(green * 255).toInt()}, ${(blue * 255).toInt()}, $alpha)"
}

fun escapeForJavaScript(input: String): String {
    return input
        .replace("\\", "\\\\")  // Escape backslash first
        .replace("\"", "\\\"")  // Escape double quotes
        .replace("'", "\\'")    // Escape single quotes
        .replace("\n", "\\n")   // Escape new lines
        .replace("\r", "\\r")   // Escape carriage return
        .replace("\t", "\\t")   // Escape tab
}


fun buildHTMLChart(configuration: JsonObject, chartJsPath: File?, backgroundColor: Color, contentColor: Color) = """
                        <!DOCTYPE html>
                        <html lang="en">
                        <head>
                            <meta charset="UTF-8">
                            <style>
                            html, body {
                              margin: 0;
                              padding: 0;
                              width: 100%;
                              height: 100%;
                              background-color: ${backgroundColor.toHtmlColor()};
                            }
                            
                            #chart-container {
                              width: 100vw;  /* Full width */
                              height: 100vh; /* Full height */
                              background-color: ${backgroundColor.toHtmlColor()};
                            }
                            
                            canvas {
                              width: 100% !important;
                              height: 100% !important;
                            }
                            </style>
                        </head>
                        <body>
                        <div id="chart-container">
                          <canvas id="chart"></canvas>
                        </div>
                        <script src="file://${chartJsPath?.path}"></script>
                        <script>
                            contentColor = "${contentColor.toHex()}";
                            backgroundColor = "${backgroundColor.toHex()}";
                            Chart.defaults.color = contentColor; // Default text color
                            Chart.defaults.backgroundColor = backgroundColor; // Background color (for tooltips, etc.)
                            Chart.defaults.borderColor = contentColor + '33'; // Border color (subtle)

                            // Plugin settings
                            Chart.defaults.plugins.legend.labels.color = contentColor; // Legend text color
                            Chart.defaults.plugins.tooltip.backgroundColor = contentColor; // Tooltip background
                            Chart.defaults.plugins.tooltip.titleColor = backgroundColor; // Tooltip title color
                            Chart.defaults.plugins.tooltip.bodyColor = backgroundColor; // Tooltip text color
                            var ctx = document.getElementById('chart').getContext('2d');
                            var chart = new Chart(ctx, JSON.parse("${escapeForJavaScript(Json.encodeToString(configuration))}"));
                        </script>
                        </body>
                        </html>
                    """.trimIndent()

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

fun Color.toHex(): String {
    val argb = this.toArgb()
    return String.format("#%06X", (argb and 0xFFFFFF))
}

fun startServer() {
    var code: String by (SyncScreen.codeState)
    var port: Int by (SyncScreen.portState)
    var serverSyncOption: SyncType by (SyncScreen.serverSyncOption)
    GlobalAlertManager.openBasicMessageDialog(
        "Please Wait",
        "Please Wait Starting Server",
        hasDismiss = false,
        canDismiss = false
    )
    port = getRandomAvailablePort()
    code = IntRange(0, 3).map { Random.nextInt(0, 9) }.joinToString("")

    server = embeddedServer(CIO, port = SyncScreen.portState.value, host = "0.0.0.0") {
        install(ContentNegotiation) {
            json(Json {
                prettyPrint = false
                isLenient = true
            })
        }
        install(CORS) {
            anyHost()
            allowMethod(HttpMethod.Get)
            allowMethod(HttpMethod.Post)
        }

        routing {
            get("/$code/get") {
                if (serverSyncOption == SyncType.RECEIVE) {
                    call.respond<String>(
                        HttpStatusCode.NotFound,
                        "The server is in send only mode"
                    )
                    return@get
                }
                val jsonDatabase = JSONDatabase.create()
                GlobalAlertManager.openBasicMessageDialog(
                    "Synced",
                    "Sync Successful",
                    hasDismiss = true,
                )
                call.respond(jsonDatabase, TypeInfo(JSONDatabase::class))
            }
            post("/$code/send") {

                if (serverSyncOption == SyncType.SEND) {
                    call.respond<String>(
                        HttpStatusCode.NotFound,
                        "The server is in receive only mode"
                    )
                    return@post
                }
                val jsonDatabase = call.receive(JSONDatabase::class)
                jsonDatabase.load()
                GlobalAlertManager.openBasicMessageDialog(
                    "Synced",
                    "Sync Successful",
                    hasDismiss = true,
                )
                call.respond(HttpStatusCode.OK, "Data sent")
            }
        }
    }

    server?.start(wait = false)
    GlobalAlertManager.close()
}

fun stopServer() {
    server?.stop()
}

suspend fun getAddresses(): List<InetAddress> {
    val allAddressesVisible = settingsDao.getObject()!!.all_ip_addresses_visible
    var addresses = NetworkInterface
        .getNetworkInterfaces()
        ?.toList()
        ?.flatMap { it.inetAddresses.toList() }
        ?.filter { it is Inet4Address }
        ?: listOf(Inet4Address.getByName("127.0.0.1"))
    if (!allAddressesVisible) {
        addresses = addresses.filter {
            it.hostAddress.startsWith("192") or it.hostAddress.startsWith("127.")
        }
    }
    return addresses
}

fun format(number: Double): String = String.format("%.2f", number)
fun formatMoney(money: Double): String = NumberFormat.getCurrencyInstance(Locale.UK).format(money)
