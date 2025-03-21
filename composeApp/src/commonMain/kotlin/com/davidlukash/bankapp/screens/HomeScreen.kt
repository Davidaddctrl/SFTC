package com.davidlukash.bankapp.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import bankappcompose.composeapp.generated.resources.Res
import bankappcompose.composeapp.generated.resources.open_in_browser
import com.davidlukash.bankapp.*
import com.davidlukash.bankapp.category.getSpecificGreen
import com.davidlukash.bankapp.screens.calendar.CalendarScreen
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.vectorResource

object HomeScreen : Screen("HomeScreen") {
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
                    "Home",
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }) { innerPadding ->
            Column(
                modifier = Modifier.padding(innerPadding).fillMaxSize().padding(16.dp),
            ) {
                LazyRow(
                    modifier = Modifier.fillMaxWidth().height(150.dp),
                ) {
                    items(bankCards, key = {
                        it.name
                    }) { card ->
                        ListItem {
                            Row(
                                modifier = Modifier.padding(16.dp).width(300.dp).heightIn(max = 150.dp),
                                verticalAlignment = Alignment.Top,
                            ) {
                                Column {
                                    Text(
                                        text = card.name, style = MaterialTheme.typography.headlineSmall.copy(
                                            fontWeight = FontWeight.Normal,
                                        )
                                    )
//                                    Text(
//                                        text = formatMoney(789.0),
//                                        color = getSpecificGreen(),
//                                        style = MaterialTheme.typography.headlineLarge.copy(
//                                            fontWeight = FontWeight.Normal,
//                                        )
//                                    )
                                }

                                Spacer(modifier = Modifier.weight(1f))

                                Column(
                                    verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.Top),
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.weight(1f).fillMaxHeight()
                                    ) {
                                        IconButton(onClick = {
                                            currentBankCard = card
                                            CalendarScreen.navigateTo()
                                        }) { Icon(vectorResource(Res.drawable.open_in_browser), null) }
                                    }

                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.weight(1f).fillMaxHeight()
                                    ) {
                                        IconButton(onClick = { delete(card) }) { Icon(Icons.Default.Delete, null) }
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                    }
                }
            }

        }

    }
}
