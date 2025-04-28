package com.davidlukash.bankapp.migrated.ui.screens.calendar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.davidlukash.bankapp.migrated.ViewModelFactory
import com.davidlukash.bankapp.migrated.viewmodels.CalendarScreenViewModel
import com.davidlukash.bankapp.migrated.viewmodels.GlobalViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen() {
    val globalViewModel: GlobalViewModel = viewModel(factory = ViewModelFactory)
    val account by remember { globalViewModel.currentAccountFlow }.collectAsState(null)
    val viewModel: CalendarScreenViewModel = viewModel(factory = ViewModelFactory)
    val currentDate by remember { viewModel.currentDate }.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scaffoldState = rememberBottomSheetScaffoldState(
        snackbarHostState = snackbarHostState,
        bottomSheetState = rememberStandardBottomSheetState(
            skipHiddenState = false,
            initialValue = SheetValue.Hidden
        )
    )

    LaunchedEffect(Unit) {
        viewModel.snackbarFlow.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    LaunchedEffect(account, currentDate) {
        account?.let { account ->
            viewModel.fetchTransactions(account)
        }
    }

    if (account == null) {
        Scaffold(
            topBar = {
                TopBar()
            },
            modifier = Modifier.fillMaxSize().padding(16.dp),
            containerColor = Color.Transparent,
        ) { innerPadding ->
            Column(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("No Account Opened")
            }
        }
        return
    }
    BottomSheetScaffold(
        sheetContent = {
        },
        scaffoldState = scaffoldState,
        topBar = {
            TopBar()
        },
        modifier = Modifier.fillMaxSize().padding(16.dp)
    ) { innerPadding ->
        Scaffold(
            bottomBar = {
                BottomBar()
            },
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            containerColor = Color.Transparent,
        ) { innerPadding ->
            MainContent(innerPadding, scaffoldState)
        }
    }
}