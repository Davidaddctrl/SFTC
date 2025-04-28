package com.davidlukash.bankapp.migrated.ui.screens.home

import androidx.compose.foundation.layout.*
import androidx.compose.material3.BottomSheetScaffoldState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.davidlukash.bankapp.migrated.ViewModelFactory
import com.davidlukash.bankapp.migrated.database.entities.Account
import com.davidlukash.bankapp.migrated.ui.Screen
import com.davidlukash.bankapp.migrated.viewmodels.GlobalViewModel
import com.davidlukash.bankapp.migrated.viewmodels.HomeScreenViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainContent(innerPadding: PaddingValues, scaffoldState: BottomSheetScaffoldState, navController: NavController) {
    val viewModel: HomeScreenViewModel = viewModel(factory = ViewModelFactory)
    val globalViewModel: GlobalViewModel = viewModel(factory = ViewModelFactory)
    val accounts by remember { viewModel.accounts }.collectAsState()
    var dialogOpened by remember { mutableStateOf(false) }
    var account: Account? by remember { mutableStateOf(null) }
    account?.let { account ->
        if (dialogOpened) {
            DeleteAccountDialog(account) {
                dialogOpened = false
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.fetchAccounts()
    }

    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = Modifier.padding(innerPadding)
    ) {
        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
        Text("Accounts", style = MaterialTheme.typography.headlineMedium.copy(
            fontWeight = FontWeight.SemiBold,
        ))
        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
        AccountCardRow(accounts, scaffoldState = scaffoldState, openAccount = {
            globalViewModel.setAccount(it.name)
            coroutineScope.launch {
                delay(500)
                navController.navigate(Screen.CalendarScreen)
            }
        }, onDelete = {
            account = it
            dialogOpened = true
        })
        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
        GraphGrid()
    }
}