package com.davidlukash.bankapp.migrated.ui.screens.homescreen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.davidlukash.bankapp.migrated.ViewModelFactory
import com.davidlukash.bankapp.migrated.viewmodels.HomeScreenViewModel
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.davidlukash.bankapp.migrated.database.entities.Account

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainContent(innerPadding: PaddingValues) {
    val viewModel: HomeScreenViewModel = viewModel(factory = ViewModelFactory)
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

    Column(
        modifier = Modifier.padding(innerPadding).verticalScroll(rememberScrollState())
    ) {
        Text("Accounts", modifier = Modifier.padding(bottom = 8.dp), style = MaterialTheme.typography.headlineSmall)
        HorizontalDivider()
        AccountCardRow(accounts, openAccount = {}, onDelete = {
            account = it
            dialogOpened = true
        })
        HorizontalDivider()
        Spacer(modifier = Modifier.height(8.dp))
    }
}