package com.davidlukash.bankapp

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.davidlukash.bankapp.database.Database
import com.davidlukash.bankapp.database.JSONDatabase
import com.davidlukash.bankapp.screens.Screens.syncScreen
import com.davidlukash.bankapp.screens.SyncScreen.SyncType
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.install
import io.ktor.server.cio.CIO
import io.ktor.server.cio.CIOApplicationEngine
import io.ktor.server.engine.EmbeddedServer
import io.ktor.server.engine.embeddedServer
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.plugins.cors.routing.CORS
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.routing
import io.ktor.util.reflect.TypeInfo
import kotlinx.coroutines.flow.toList
import kotlinx.serialization.json.Json
import java.net.Inet4Address
import java.net.NetworkInterface
import java.net.ServerSocket
import java.text.NumberFormat
import java.util.Locale
import kotlin.random.Random

expect fun getDatabase(): Database

var server: EmbeddedServer<CIOApplicationEngine, CIOApplicationEngine.Configuration>? = null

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

fun startServer() {
    var code: String by (syncScreen.codeState)
    var port: Int by (syncScreen.portState)
    var serverSyncOption: SyncType by (syncScreen.serverSyncOption)
    AlertManager.openBasicMessageDialog(
        "Please Wait",
        "Please Wait Starting Server",
        hasDismiss = false,
        canDismiss = false
    )
    port = getRandomAvailablePort()
    code = IntRange(0, 3).map { Random.nextInt(0, 9) }.joinToString("")

    server = embeddedServer(CIO, port = syncScreen.portState.value, host = "0.0.0.0") {
        install(ContentNegotiation) {
            json(Json {
                prettyPrint = true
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
                val jsonDatabase = JSONDatabase(
                    entries = db.entryDao().getAllEntries(),
                    cards = db.cardDao().getCards(),
                    categories = db.categoryDao().getAllCategories().toList().first(),
                    selectedCategories = db.selectedCategoryDao().getSelectedCategories()
                )
                AlertManager.openBasicMessageDialog(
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
                syncScreen.loadDb(jsonDatabase)
                AlertManager.openBasicMessageDialog(
                    "Synced",
                    "Sync Successful",
                    hasDismiss = true,
                )
                call.respond(HttpStatusCode.OK, "Data sent")
            }
        }
    }

    server?.start(wait = false)
    AlertManager.close()
}

fun stopServer() {
    server?.stop()
}

fun getAddressText(): String = (NetworkInterface.getNetworkInterfaces()?.toList()
    ?.flatMap { it.inetAddresses.toList() }?.filter {
        it.isSiteLocalAddress && it.hostAddress?.startsWith("192.") == true or (it.hostAddress?.startsWith("127.") == true)
    } ?: listOf(
    Inet4Address.getByName("127.0.0.1"),
)).joinToString(" or ") { it.hostAddress }

fun format(number: Double): String = String.format("%.2f", number)
fun formatMoney(money: Double): String = NumberFormat.getCurrencyInstance(Locale.UK).format(money)