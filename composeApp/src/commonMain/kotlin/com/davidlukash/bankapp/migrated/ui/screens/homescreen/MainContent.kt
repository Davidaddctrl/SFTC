package com.davidlukash.bankapp.migrated.ui.screens.homescreen

import androidx.compose.foundation.layout.*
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

@Composable
fun MainContent(innerPadding: PaddingValues) {
    val viewModel: HomeScreenViewModel = viewModel(factory = ViewModelFactory)
    val accounts by remember { viewModel.accounts }.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.fetchAccounts()
    }

    Column(
        modifier = Modifier.padding(innerPadding)
    ) {
        Text("Accounts", modifier = Modifier.padding(bottom = 8.dp), style = MaterialTheme.typography.headlineSmall)
        HorizontalDivider()
        AccountCardRow(accounts, openAccount = {}, onDelete = {})
        HorizontalDivider()
    }
}