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
import com.davidlukash.bankapp.migrated.database.TransactionType
import com.davidlukash.bankapp.migrated.database.entities.Transaction
import com.davidlukash.bankapp.migrated.ui.screens.calendar.sheet.TransactionEditCreateDrawer
import com.davidlukash.bankapp.migrated.ui.screens.calendar.sheet.TransactionInfoDrawer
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
    val drawerContent by viewModel.currentDrawerFlow.collectAsState()
    val drawerData by viewModel.drawerDataFlow.collectAsState()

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
            when (drawerContent) {
                CalendarScreenViewModel.CurrentDrawer.INFO_TRANSACTION -> {
                    (drawerData as? Transaction)?.let { transaction ->
                        //TODO: TransactionInfoDrawer(transaction)
                    }
                }
                CalendarScreenViewModel.CurrentDrawer.EDIT_TRANSACTION -> {
                    (drawerData as? Transaction)?.let { transaction ->
                        //TODO: TransactionEditCreateDrawer(transaction, scaffoldState)
                    }
                }
                CalendarScreenViewModel.CurrentDrawer.INFO_RECURRING -> {

                }
                CalendarScreenViewModel.CurrentDrawer.EDIT_RECURRING -> {

                }
                CalendarScreenViewModel.CurrentDrawer.DELETE_RECURRING -> {

                }
                CalendarScreenViewModel.CurrentDrawer.ADD_TRANSACTION -> {
                    (drawerData as? TransactionType)?.let { type ->
                        //TODO: TransactionEditCreateDrawer(null, scaffoldState, type)
                    }
                }
            }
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