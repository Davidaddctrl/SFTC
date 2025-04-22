package com.davidlukash.bankapp.legacy.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.davidlukash.bankapp.legacy.client
import com.davidlukash.bankapp.migrated.database.JSONDatabase
import com.davidlukash.bankapp.legacy.db
import com.davidlukash.bankapp.getRandomAvailablePort
import com.davidlukash.bankapp.legacy.database.repository.AccountRepository
import com.davidlukash.bankapp.legacy.database.repository.CategoryRepository
import com.davidlukash.bankapp.legacy.database.repository.RecurringOverrideRepository
import com.davidlukash.bankapp.legacy.database.repository.RecurringTransactionRepository
import com.davidlukash.bankapp.legacy.database.repository.SelectedCategoryRepository
import com.davidlukash.bankapp.legacy.database.repository.SelectedRecurringCategoryRepository
import com.davidlukash.bankapp.legacy.database.repository.SettingsRepository
import com.davidlukash.bankapp.legacy.database.repository.TransactionRepository
import com.davidlukash.bankapp.legacy.ui.GLOBAL_VERSION
import com.davidlukash.bankapp.legacy.ui.currentScreenState
import com.davidlukash.bankapp.legacy.ui.manager.GlobalAlertManager
import com.davidlukash.bankapp.legacy.ui.screen.SyncScreen
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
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
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.serialization.json.Json
import java.net.Inet4Address
import java.net.InetAddress
import java.net.NetworkInterface
import kotlin.random.Random

class SyncScreenViewModel : ViewModel() {
    private val _serverAddressText = MutableStateFlow("N/A at the moment")
    val serverAddressText: StateFlow<String> = _serverAddressText
    val addresses: MutableList<InetAddress> = mutableListOf()

    companion object {
        private var job: Job? = null
        private val _serverStarted = MutableStateFlow(false)
        private val _port = MutableStateFlow(0)
        private val _code = MutableStateFlow("")
    }
    val port: StateFlow<Int> = _port
    val code: StateFlow<String> = _code
    val serverStarted: StateFlow<Boolean> = _serverStarted

    val serverSyncOption = mutableStateOf(SyncScreen.SyncType.SEND)

    val accountRepository = AccountRepository(db.cardDao())
    val transactionRepository = TransactionRepository(db.transactionDao())
    val categoryRepository = CategoryRepository(db.categoryDao())
    val selectedCategoryRepository = SelectedCategoryRepository(db.selectedCategoryDao())
    val recurringTransactionRepository = RecurringTransactionRepository(db.recurringTransactionDao())
    val selectedRecurringCategoryRepository = SelectedRecurringCategoryRepository(db.selectedRecurringCategoryDao())
    val recurringOverrideRepository = RecurringOverrideRepository(db.recurringOverrideDao())
    val settingsRepository = SettingsRepository(db.settingsDao())

    private suspend fun _getAddresses() {
        val newAddresses = withContext(Dispatchers.IO) {
            val allAddressesVisible = settingsRepository.getObject()!!.all_ip_addresses_visible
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
            addresses
        }
        addresses.clear()
        addresses.addAll(newAddresses)
        _serverAddressText.value = addresses.joinToString(" or ") { it.hostAddress }
    }

    fun getAddresses() {
        viewModelScope.launch {
            _getAddresses()
        }
    }

    private suspend fun _clientSync(host: String, port: String, code: String, type: SyncScreen.LimitedSyncType) {
        withContext(Dispatchers.IO) {
            try {
                GlobalAlertManager.openBasicMessageDialog(
                    "Please Wait", "Please Wait Syncing", hasDismiss = false, canDismiss = false
                )
                val version = client.get("http://$host:$port/version").bodyAsText()
                if (version != GLOBAL_VERSION) {
                    GlobalAlertManager.openBasicMessageDialog(
                        "Sync Failed",
                        "Sync Failed incompatible version",
                        hasDismiss = true,
                    )
                    return@withContext
                }
                val url = "http://$host:$port/$code/${
                    when (type) {
                        SyncScreen.LimitedSyncType.RECEIVE -> "get"
                        SyncScreen.LimitedSyncType.SEND -> "send"
                    }
                }?version=${GLOBAL_VERSION}"
                val response = when (type) {
                    SyncScreen.LimitedSyncType.RECEIVE -> client.get(url)
                    SyncScreen.LimitedSyncType.SEND -> client.post(url) {
                        contentType(ContentType.Application.Json)
                        setBody(
                            JSONDatabase.Companion.create(
                                accountRepository,
                                transactionRepository,
                                categoryRepository,
                                selectedCategoryRepository,
                                recurringTransactionRepository,
                                recurringOverrideRepository,
                                selectedRecurringCategoryRepository,
                            )
                        )
                    }
                }
                if (!response.status.isSuccess()) {
                    throw Exception(response.body<String>())
                }
                if (type == SyncScreen.LimitedSyncType.RECEIVE) {
                    val database = response.body<JSONDatabase>(TypeInfo(JSONDatabase::class))
                    database.load(
                        accountRepository,
                        transactionRepository,
                        categoryRepository,
                        selectedCategoryRepository,
                        recurringTransactionRepository,
                        recurringOverrideRepository,
                        selectedRecurringCategoryRepository,
                    )
                }
                GlobalAlertManager.openBasicMessageDialog(
                    "Synced",
                    "Sync Successful",
                    hasDismiss = true,
                )
            } catch (e: Exception) {
                e.printStackTrace()
                GlobalAlertManager.openErrorDialog(e)
            }
        }
    }

    fun clientSync(host: String, port: String, code: String, type: SyncScreen.LimitedSyncType) {
        viewModelScope.launch {
            _clientSync(host, port, code, type)
        }
    }

    private fun _startServer() {
        GlobalAlertManager.openBasicMessageDialog(
            "Please Wait",
            "Please Wait Starting Server",
            hasDismiss = false,
            canDismiss = false
        )
        _port.value = getRandomAvailablePort()
        _code.value = IntRange(0, 3).map { Random.nextInt(0, 9) }.joinToString("")
        _serverStarted.value = true

        job = CoroutineScope(Dispatchers.IO).launch {
            embeddedServer(CIO, port = _port.value, host = "0.0.0.0") {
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
                    get("/${code.value}/get") {
                        GlobalAlertManager.openBasicMessageDialog(
                            "Please Wait", "Please Wait Syncing", hasDismiss = false, canDismiss = false
                        )
                        if (serverSyncOption.value == SyncScreen.SyncType.RECEIVE) {
                            call.respond<String>(
                                HttpStatusCode.NotFound,
                                "The server is in receive only mode"
                            )
                            GlobalAlertManager.close()
                            return@get
                        }
                        val version = call.parameters["version"]
                        if (version != GLOBAL_VERSION) {
                            GlobalAlertManager.openBasicMessageDialog(
                                "Sync Failed",
                                "Sync Failed incompatible version",
                                hasDismiss = true,
                            )
                            call.respond<String>(
                                HttpStatusCode.NotFound,
                                "The server is not compatible with your version"
                            )
                            return@get
                        }
                        val jsonDatabase = JSONDatabase.Companion.create(
                            accountRepository,
                            transactionRepository,
                            categoryRepository,
                            selectedCategoryRepository,
                            recurringTransactionRepository,
                            recurringOverrideRepository,
                            selectedRecurringCategoryRepository,
                        )
                        GlobalAlertManager.openBasicMessageDialog(
                            "Synced",
                            "Sync Successful",
                            hasDismiss = true,
                        )
                        withContext(Dispatchers.Main) {
                            currentScreenState.value.navigateTo()
                        }
                        call.respond(jsonDatabase, TypeInfo(JSONDatabase::class))
                    }
                    post("/${code.value}/send") {
                        GlobalAlertManager.openBasicMessageDialog(
                            "Please Wait", "Please Wait Syncing", hasDismiss = false, canDismiss = false
                        )
                        if (serverSyncOption.value == SyncScreen.SyncType.SEND) {
                            call.respond<String>(
                                HttpStatusCode.NotFound,
                                "The server is in send only mode"
                            )
                            GlobalAlertManager.close()
                            return@post
                        }
                        val version = call.parameters["version"]
                        if (version != GLOBAL_VERSION) {
                            GlobalAlertManager.openBasicMessageDialog(
                                "Sync Failed",
                                "Sync Failed incompatible version",
                                hasDismiss = true,
                            )
                            call.respond<String>(
                                HttpStatusCode.NotFound,
                                "The server is not compatible with your version"
                            )
                            return@post
                        }
                        val jsonDatabase = call.receive(JSONDatabase::class)
                        jsonDatabase.load(
                            accountRepository,
                            transactionRepository,
                            categoryRepository,
                            selectedCategoryRepository,
                            recurringTransactionRepository,
                            recurringOverrideRepository,
                            selectedRecurringCategoryRepository,
                        )
                        GlobalAlertManager.openBasicMessageDialog(
                            "Synced",
                            "Sync Successful",
                            hasDismiss = true,
                        )
                        call.respond(HttpStatusCode.OK, "Data sent")
                        currentScreenState.value.navigateTo()
                    }
                    get("/version") {
                        call.respondText(GLOBAL_VERSION)
                    }
                }
            }.start(wait = false)
        }
        GlobalAlertManager.close()
    }

    private suspend fun _stopServer() {
        withContext(Dispatchers.IO) {
            job?.cancel()
        }
        _port.value = 0
        _code.value = ""
        _serverStarted.value = false
    }

    fun startServer() {
        viewModelScope.launch {
            _startServer()
        }
    }


    fun stopServer() {
        viewModelScope.launch {
            _stopServer()
        }
    }
}