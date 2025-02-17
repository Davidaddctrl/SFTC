package com.davidlukash.bankapp.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.davidlukash.bankapp.*
import com.davidlukash.bankapp.screens.Screens.calendarScreen

class CardsScreen : Screen("CardsScreen") {
    var bankCardsState = mutableStateOf(listOf<BankCard>())
    var bankCards by bankCardsState

    fun delete(bankCard: BankCard) {
        dispatchIO {
            if (currentBankCard == bankCard) currentBankCard = null
            db.cardDao().delete(bankCard)
            db.entryDao().deleteByCard(bankCard.name)
        }
        bankCards = bankCards.filter { it != bankCard }
    }

    fun add(card: String): Boolean {
        if (bankCards.any { it.name.equals(card, ignoreCase = true) }) {
            return true
        }
        bankCards += BankCard(card)
        dispatchIO { db.cardDao().insert(card) }
        return false
    }

    fun openCardDialog() {
        AlertManager.show {
            var cardName by remember { mutableStateOf("") }
            AlertDialog(onDismissRequest = { close() }, confirmButton = {
                Button(onClick = {
                    if (add(cardName)) {
                        close()
                        openCardExistsDialog()
                    } else {
                        close()
                    }
                    cardName = ""
                }) {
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
                    label = { Text("Account Name") })
            })
        }
    }

    fun openCardExistsDialog() {
        AlertManager.openBasicMessageDialog(
            "Already Exists",
            "This account already exists",
            hasDismiss = true,
        )
    }

    @OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
    @Composable
    override fun buildUI() {
        var bankCards by remember { bankCardsState }

        Scaffold(modifier = Modifier.fillMaxSize(), topBar = {
            Column(
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 4.dp, top = 16.dp).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Top
            ) {
                Text(
                    "Accounts",
                    style = MaterialTheme.typography.headlineMedium,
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
                items(bankCards.size) { index ->
                    val card = bankCards[index]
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
                                        calendarScreen.navigateTo()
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

    override fun initialize() {
        listCards()
    }

    override fun switchTo() = listCards()

    fun listCards() {
        dispatchIO {
            bankCards = db.cardDao().getCards()
        }
    }
}
