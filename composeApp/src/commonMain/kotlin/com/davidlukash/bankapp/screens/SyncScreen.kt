package com.davidlukash.bankapp.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.davidlukash.bankapp.*
import com.davidlukash.bankapp.database.JSONDatabase
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.http.*
import io.ktor.util.reflect.*
import java.net.InetAddress

object SyncScreen : Screen("SyncScreen") {
    val serverStartedState = mutableStateOf(false)
    var serverAddressText = mutableStateOf("N/A at this moment")
    val portState = mutableStateOf(0)
    val codeState = mutableStateOf("")
    val ipPattern = Regex(
        "^((25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.){3}(25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)$"
    )
    val serverSyncOption = mutableStateOf(SyncType.SEND)
    val addresses: MutableList<InetAddress> = mutableListOf()

    enum class LimitedSyncType {
        RECEIVE, SEND
    }

    enum class SyncType {
        RECEIVE, SEND, DUAL
    }

    fun clientSync(host: String, port: String, code: String, type: LimitedSyncType) {
        dispatchIO {
            try {
                LocalAlertManager.openBasicMessageDialog(
                    "Please Wait", "Please Wait Syncing", hasDismiss = false, canDismiss = false
                )
                val url = "http://$host:$port/$code/${
                    when (type) {
                        LimitedSyncType.RECEIVE -> "get"
                        LimitedSyncType.SEND -> "send"
                    }
                }"
                val response = when (type) {
                    LimitedSyncType.RECEIVE -> client.get(url)
                    LimitedSyncType.SEND -> client.post(url) {
                        contentType(ContentType.Application.Json)
                        setBody(
                            JSONDatabase.create()
                        )
                    }
                }
                if (!response.status.isSuccess()) {
                    throw Exception(response.body<String>())
                }
                if (type == LimitedSyncType.RECEIVE) {
                    val database = response.body<JSONDatabase>(TypeInfo(JSONDatabase::class))
                    database.load()
                }
                LocalAlertManager.openBasicMessageDialog(
                    "Synced",
                    "Sync Successful",
                    hasDismiss = true,
                )
            } catch (e: Exception) {
                e.printStackTrace()
                LocalAlertManager.openErrorDialog(e)
            }
        }
    }

    @OptIn(ExperimentalLayoutApi::class)
    @Composable
    fun serverMenu() {
        var serverStarted by remember { serverStartedState }
        var port by remember { portState }
        var code by remember { codeState }
        var serverSyncOption by remember { serverSyncOption }
        Button(onClick = {
            dispatchIO {
                if (serverStarted) {
                    port = 0
                    code = ""
                    stopServer()
                } else {
                    try {
                        startServer()
                    } catch (e: Exception) {
                        e.printStackTrace()
                        LocalAlertManager.openErrorDialog(e)
                    }
                }
                serverStarted = !serverStarted
            }
        }) {
            Text(if (serverStarted) "Stop Server" else "Start Server")
        }
        Column {
            SelectionContainer {
                Text("Port: $port")
            }
            SelectionContainer {
                Text("Code: $code")
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text("Sync Type", style = MaterialTheme.typography.bodyLarge)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().weight(1f)
                ) {
                    RadioButton(
                        selected = serverSyncOption == SyncType.RECEIVE, onClick = {
                            serverSyncOption = SyncType.RECEIVE
                        }, modifier = Modifier.semantics {
                            contentDescription = "Set Sync Mode To Receive For Server"
                        })
                    Text("Receive", modifier = Modifier.clickable { serverSyncOption = SyncType.RECEIVE }.semantics {
                        contentDescription = "Set Sync Mode To Receive For Server"
                    })
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().weight(1f)
                ) {
                    RadioButton(
                        selected = serverSyncOption == SyncType.SEND, onClick = {
                            serverSyncOption = SyncType.SEND
                        }, modifier = Modifier.semantics {
                            contentDescription = "Set Sync Mode To Send For Server"
                        })
                    Text("Send", modifier = Modifier.clickable { serverSyncOption = SyncType.SEND }.semantics {
                        contentDescription = "Set Sync Mode To Send For Server"
                    })
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().weight(1f)
                ) {
                    RadioButton(
                        selected = serverSyncOption == SyncType.DUAL, onClick = {
                            serverSyncOption = SyncType.DUAL
                        }, modifier = Modifier.semantics {
                            contentDescription = "Set Sync Mode To Dual For Server"
                        })
                    Text("Dual", modifier = Modifier.clickable { serverSyncOption = SyncType.DUAL }.semantics {
                        contentDescription = "Set Sync Mode To Dual For Server"
                    })
                }
            }
        }
    }

    val clientHost = mutableStateOf("")
    val clientPort = mutableStateOf("")
    val clientCode = mutableStateOf("")

    @OptIn(ExperimentalLayoutApi::class)
    @Composable
    fun clientMenu() {
        var host by remember { clientHost }
        var port by remember { clientPort }
        var code by remember { clientCode }
        val focusManager = LocalFocusManager.current
        val softwareKeyboardController = LocalSoftwareKeyboardController.current
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth().weight(1f)
            ) {
                TextField(
                    value = host,
                    onValueChange = {
                        host = it.filter {
                            "1234567890.".contains(it)
                        }
                    },
                    label = {
                        Text("Host")
                    },
                    singleLine = true,
                    placeholder = { Text("123.45.67.89", color = Color.LightGray) },
                    keyboardOptions = KeyboardOptions.Default.copy(
                        keyboardType = KeyboardType.Decimal,
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = {
                            focusManager.moveFocus(FocusDirection.Next)
                        }
                    )
                )
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth().weight(1f)
            ) {
                TextField(
                    value = port,
                    onValueChange = {
                        port = it.filter {
                            "1234567890".contains(it)
                        }.take(5)
                    },
                    label = {
                        Text("Port")
                    },
                    singleLine = true,
                    placeholder = { Text("12345", color = Color.LightGray) },
                    keyboardOptions = KeyboardOptions.Default.copy(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = {
                            focusManager.moveFocus(FocusDirection.Next)
                        }
                    )
                )
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth().weight(1f)
            ) {
                TextField(
                    value = code,
                    onValueChange = {
                        code = it.filter {
                            "1234567890".contains(it)
                        }.take(4)
                    },
                    label = {
                        Text("Code")
                    },
                    singleLine = true,
                    placeholder = { Text("1234", color = Color.LightGray) },
                    keyboardOptions = KeyboardOptions.Default.copy(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            softwareKeyboardController?.hide()
                        }
                    )
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        val enabled = ipPattern.matches(host) and (IntRange(1024, 65536).contains(
            port.toIntOrNull() ?: 0
        )) and (code.length == 4)
        Button(
            onClick = {
                clientSync(host, port, code, LimitedSyncType.RECEIVE)
            }, enabled = enabled
        ) {
            Text("Receive")
        }
        Button(
            onClick = {
                clientSync(host, port, code, LimitedSyncType.SEND)
            }, enabled = enabled
        ) {
            Text("Send")
        }
    }

    @OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
    @Composable
    override fun MainContent() {
        var serverAddressText: String by remember { this@SyncScreen.serverAddressText }
        var serverExpanded by remember { mutableStateOf(false) }
        var clientExpanded by remember { mutableStateOf(false) }

        Scaffold(
            topBar = {
                Column(
                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Top
                ) {
                    Text(
                        "Sync",
                        style = MaterialTheme.typography.titleLarge,
                        textAlign = TextAlign.Center
                    )
                }
            }) { innerPadding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(16.dp).padding(innerPadding),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                item {
                    SelectionContainer {
                        Text("Host(s): $serverAddressText", textAlign = TextAlign.Center)
                    }
                    Text("When syncing data use host where the first 3 numbers match", textAlign = TextAlign.Center)
                    TextButton(
                        onClick = {
                            dispatchIO {
                                addresses.clear()
                                addresses.addAll(getAddresses())
                                serverAddressText = addresses.joinToString(" or ") { it.hostAddress }
                            }
                        }
                    ) {
                        Text("Refresh addresses")
                    }
                    Column(
                        modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.Start
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { serverExpanded = !serverExpanded },
                                modifier = Modifier.semantics {
                                    contentDescription =
                                        when (clientExpanded) {
                                            true -> "Close"
                                            false -> "Open"
                                        } + "Server Menu"
                                }
                            ) {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = serverExpanded)
                            }
                            Text("Server Menu")
                        }
                        if (serverExpanded) {
                            serverMenu()
                        }
                    }

                    Column(
                        modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.Start
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { clientExpanded = !clientExpanded },
                                modifier = Modifier.semantics {
                                    contentDescription =
                                        when (clientExpanded) {
                                            true -> "Close"
                                            false -> "Open"
                                        } + "Client Menu"
                                }
                            ) {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = clientExpanded)
                            }
                            Text("Client Menu")
                        }
                        if (clientExpanded) {
                            clientMenu()
                        }
                    }
                }
            }
        }


    }

    override fun switchTo() {
        dispatchIO {
            addresses.clear()
            addresses.addAll(getAddresses())
            serverAddressText.value = addresses.joinToString(" or ") { it.hostAddress }
        }
    }
}