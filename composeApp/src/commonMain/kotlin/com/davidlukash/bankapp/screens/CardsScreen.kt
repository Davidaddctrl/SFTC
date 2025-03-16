package com.davidlukash.bankapp.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.davidlukash.bankapp.*
import com.davidlukash.bankapp.screens.calendar.CalendarScreen
import kotlinx.coroutines.runBlocking

object CardsScreen : Screen("CardsScreen") {
    fun delete(bankCard: BankCard) {
        LocalAlertManager.openConfirmDismissDialog("Are you sure?", "Are you sure you want to delete this account?") {
            var currentBankCard by remember { bankCardState }
            Button(
                onClick = {
                    close()
                    dispatchIO {
                        if (currentBankCard == bankCard) currentBankCard = null
                        cardDao.delete(bankCard)
                    }
                }
            ) {
                Text("Delete")
            }
        }
    }

    fun add(card: String): Boolean {
        var contains = false
        runBlocking {
            contains = cardDao.getAllAsList().contains(BankCard(card))
        }
        if (contains) return contains
        val card = BankCard(card)
        dispatchIO { cardDao.insert(card) }
        return false
    }

    fun openCardDialog() {
        LocalAlertManager.show {
            var cardName by remember { mutableStateOf("") }
            val createFocusRequester = remember { FocusRequester() }
            AlertDialog(onDismissRequest = { close() }, confirmButton = {
                Button(onClick = {
                    if (add(cardName)) {
                        close()
                        openCardExistsDialog()
                    } else {
                        close()
                    }
                    cardName = ""
                }, modifier = Modifier.focusRequester(createFocusRequester)) {
                    Text("Create")
                }
            }, dismissButton = {
                TextButton(onClick = {
                    close()
                }) {
                    Text("Cancel")
                }
            }, title = {
                Text("Create Account")
            }, text = {
                TextField(
                    value = cardName,
                    onValueChange = { cardName = it.replace("\n", "").replace("\r", "") },
                    singleLine = true,
                    label = { Text("Account Name") },
                    keyboardOptions = KeyboardOptions.Default.copy(
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            createFocusRequester.requestFocus()
                        }
                    )
                )
            })
        }
    }

    fun openCardExistsDialog() {
        LocalAlertManager.openBasicMessageDialog(
            "Already Exists",
            "This account already exists",
            hasDismiss = true,
        )
    }

    @OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
    @Composable
    override fun MainContent() {
        val bankCards by remember { cardDao.getAll() }.collectAsState(listOf<BankCard>())
        var currentBankCard by remember { bankCardState }

        Scaffold(modifier = Modifier.fillMaxSize(), topBar = {
            Column(
                modifier = Modifier.padding(16.dp).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Top
            ) {
                Text(
                    "Accounts",
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }, floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    openCardDialog()
                }, icon = { Icon(Icons.Default.Add, contentDescription = "Add Account") },
                text = { Text("Add Account") })
        }) { innerPadding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(innerPadding).padding(horizontal = 16.dp),
            ) {
                items(bankCards, key = {
                    it.name
                }) { card ->
                    ListItem {
                        Column(
                            modifier = Modifier.padding(16.dp).fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(text = card.name, style = MaterialTheme.typography.bodyLarge)
                            Spacer(modifier = Modifier.height(8.dp))

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.fillMaxWidth().weight(1f)
                                ) {
                                    Button(onClick = {
                                        currentBankCard = card
                                        CalendarScreen.navigateTo()
                                    }) { Text("Open") }
                                }

                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.fillMaxWidth().weight(1f)
                                ) {

                                    Button(onClick = { delete(card) }) { Text("Delete") }
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }

        }

    }
}
