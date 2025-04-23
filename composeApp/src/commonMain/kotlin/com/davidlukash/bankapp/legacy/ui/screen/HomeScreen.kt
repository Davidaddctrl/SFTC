package com.davidlukash.bankapp.legacy.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import bankappcompose.composeapp.generated.resources.Res
import bankappcompose.composeapp.generated.resources.open_in_browser
import com.davidlukash.bankapp.migrated.database.entities.Account
import com.davidlukash.bankapp.formatMoney
import com.davidlukash.bankapp.legacy.ui.accountState
import com.davidlukash.bankapp.legacy.ui.category.getSpecificGreen
import com.davidlukash.bankapp.legacy.ui.category.getSpecificRed
import com.davidlukash.bankapp.legacy.ui.item.ListItem
import com.davidlukash.bankapp.legacy.ui.item.OutlinedListItem
import com.davidlukash.bankapp.legacy.viewmodel.HomeScreenViewModel
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.vectorResource

object HomeScreen : Screen("HomeScreen") {
    fun openDeleteDialog(account: Account, viewModel: HomeScreenViewModel) {
        LocalAlertManager.openConfirmDismissDialog("Are you sure?", "Are you sure you want to delete this account?") {
            var currentBankCard by remember { accountState }
            Button(
                onClick = {
                    LocalAlertManager.close()
                    if (currentBankCard == account) currentBankCard = null
                    viewModel.deleteAccount(account, snackbarHostState)
                }
            ) {
                Text("Delete")
            }
        }
    }

    fun openAccountDialog(viewModel: HomeScreenViewModel) {
        LocalAlertManager.show {
            var accountName by remember { mutableStateOf("") }
            val createFocusRequester = remember { FocusRequester() }
            AlertDialog(onDismissRequest = { LocalAlertManager.close() }, confirmButton = {
                Button(onClick = {
                    viewModel.addAccount(Account(accountName), snackbarHostState)
                    accountName = ""
                    LocalAlertManager.close()
                }, modifier = Modifier.focusRequester(createFocusRequester)) {
                    Text("Create")
                }
            }, dismissButton = {
                TextButton(onClick = {
                    LocalAlertManager.close()
                }) {
                    Text("Cancel")
                }
            }, title = {
                Text("Create Account")
            }, text = {
                TextField(
                    value = accountName,
                    onValueChange = { accountName = it.replace("\n", "").replace("\r", "") },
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

    @OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
    @Composable
    override fun MainContent() {
        Scaffold()
    }

    @Composable
    fun TopBar() {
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
    }

    @Composable
    fun AccountItem(account: Account, total: Double) {
        val viewModel: HomeScreenViewModel = viewModel()
        var currentAccount by remember { accountState }
        Row(
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp)
                .widthIn(min = 300.dp)
                .heightIn(max = 150.dp)
                .height(150.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Column {
                Text(
                    text = account.name, style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Normal,
                    )
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.ArrowDropDown,
                        null,
                        Modifier.rotate(
                            if (
                                total >= 0
                            ) 180f else 0f
                        ).size(24.dp),
                        tint = if (total < 0) getSpecificRed() else getSpecificGreen()
                    )
                    Text(
                        text = formatMoney(total),
                        color = getSpecificGreen(),
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontWeight = FontWeight.Normal,
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Column(
                verticalArrangement = Arrangement.SpaceAround ,
            ) {
                var expanded by remember { mutableStateOf(false) }
                IconButton(onClick = {
                    currentAccount = account
                    navigateTo()
                }) { Icon(vectorResource(Res.drawable.open_in_browser), null) }


//                IconButton(onClick = {
//                    openDeleteDialog(
//                        account,
//                        viewModel
//                    )
//                }) { Icon(Icons.Default.Delete, null) }

                IconButton(onClick = {
                    expanded = true
                }) {
                    Icon(Icons.Default.MoreVert, null, modifier = Modifier.size(24.dp))
                    DropdownMenu(
                        expanded = !expanded,
                        onDismissRequest = { expanded = false } // Close the menu when clicked outside
                    ) {
                        DropdownMenuItem(onClick = {
                            openDeleteDialog(
                                account,
                                viewModel
                            )
                        }, text = { Text("Delete") }, leadingIcon = { Icon(Icons.Default.Delete, null) })
                    }
                }
            }
        }
    }

    @Composable
    fun ScaffoldContent(innerPadding: PaddingValues) {
        val viewModel: HomeScreenViewModel = viewModel()
        val accounts by remember { viewModel.accounts }.collectAsState()
        Column(
            modifier = Modifier.padding(innerPadding).fillMaxSize().padding(16.dp),
        ) {
            val lazyState = rememberLazyListState()
            val coroutineScope = rememberCoroutineScope()
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .pointerInput(Unit) {
                        detectHorizontalDragGestures { change, dragAmount ->
                            coroutineScope.launch {
                                lazyState.scrollBy(-dragAmount)
                            }
                        }
                    },
                state = lazyState
            ) {
                items(accounts.toList(), key = {
                    it.first.name
                }) { (account, total) ->
                    ListItem {
                        AccountItem(account, total)
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                }
                item {
                    OutlinedListItem(
                        modifier = Modifier.clickable {
                            openAccountDialog(viewModel)
                        }.clip(RoundedCornerShape(10.dp)).clipToBounds()
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 4.dp, vertical = 8.dp)
                                .width(300.dp)
                                .heightIn(max = 150.dp)
                                .height(150.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clipToBounds(),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Outlined.Add, null, modifier = Modifier.size(48.dp))
                        }
                    }
                }
            }
        }
    }

    @Composable
    fun Scaffold() {
        val viewModel: HomeScreenViewModel = viewModel { HomeScreenViewModel() }

        LaunchedEffect(Unit) {
            viewModel.fetchAccounts()
        }

        LocalSheetManager {
            Scaffold(modifier = Modifier.fillMaxSize(), topBar = {
                TopBar()
            }, snackbarHost = { Snackbar() }) { innerPadding ->
                ScaffoldContent(innerPadding)
            }
        }
    }
}