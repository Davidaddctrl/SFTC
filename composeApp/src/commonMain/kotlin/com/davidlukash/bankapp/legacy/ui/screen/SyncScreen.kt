package com.davidlukash.bankapp.legacy.ui.screen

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
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.davidlukash.bankapp.legacy.viewmodel.SyncScreenViewModel

object SyncScreen : Screen("SyncScreen") {
    val ipPattern = Regex(
        "^((25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.){3}(25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)$"
    )

    enum class LimitedSyncType {
        RECEIVE, SEND
    }

    enum class SyncType {
        RECEIVE, SEND, DUAL
    }

    @OptIn(ExperimentalLayoutApi::class)
    @Composable
    fun serverMenu() {
        val viewModel: SyncScreenViewModel = viewModel()
        val serverStarted by remember { viewModel.serverStarted }.collectAsState()
        val port by remember { viewModel.port }.collectAsState()
        val code by remember { viewModel.code }.collectAsState()
        var serverSyncOption by remember { viewModel.serverSyncOption }
        Button(onClick = {
            if (serverStarted) {
                viewModel.stopServer()
            } else {
                try {
                    viewModel.startServer()
                } catch (e: Exception) {
                    e.printStackTrace()
                    LocalAlertManager.openErrorDialog(e)
                }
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
                horizontalArrangement = Arrangement.SpaceAround, verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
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
                    verticalAlignment = Alignment.CenterVertically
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
                    verticalAlignment = Alignment.CenterVertically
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

    @OptIn(ExperimentalLayoutApi::class)
    @Composable
    fun clientMenu() {
        var host by remember { mutableStateOf("") }
        var port by remember { mutableStateOf("") }
        var code by remember { mutableStateOf("") }
        val focusManager = LocalFocusManager.current
        val softwareKeyboardController = LocalSoftwareKeyboardController.current
        val viewModel: SyncScreenViewModel = viewModel()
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
                    placeholder = { Text("123.45.67.89") },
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
                    placeholder = { Text("12345") },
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
                    placeholder = { Text("1234") },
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
                viewModel.clientSync(host, port, code, LimitedSyncType.RECEIVE)
            }, enabled = enabled
        ) {
            Text("Receive")
        }
        Button(
            onClick = {
                viewModel.clientSync(host, port, code, LimitedSyncType.SEND)
            }, enabled = enabled
        ) {
            Text("Send")
        }
    }

    @OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
    @Composable
    override fun MainContent() {
        val viewModel: SyncScreenViewModel = viewModel() { SyncScreenViewModel() }
        val serverAddressText by viewModel.serverAddressText.collectAsState()
        var serverExpanded by remember { mutableStateOf(false) }
        var clientExpanded by remember { mutableStateOf(false) }

        LaunchedEffect(Unit) {
            viewModel.getAddresses()
        }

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
                            viewModel.getAddresses()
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
}