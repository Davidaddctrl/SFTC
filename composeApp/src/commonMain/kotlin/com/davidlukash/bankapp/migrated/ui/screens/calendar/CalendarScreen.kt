package com.davidlukash.bankapp.migrated.ui.screens.calendar

import androidx.compose.animation.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.davidlukash.bankapp.migrated.ViewModelFactory
import com.davidlukash.bankapp.migrated.database.TransactionType
import com.davidlukash.bankapp.migrated.database.entities.RecurringTransaction
import com.davidlukash.bankapp.migrated.database.entities.Transaction
import com.davidlukash.bankapp.migrated.ui.transaction.TransactionEditCreateDrawer
import com.davidlukash.bankapp.migrated.ui.transaction.TransactionInfoDrawer
import com.davidlukash.bankapp.migrated.viewmodels.AbstractTransactionHandlerViewModel
import com.davidlukash.bankapp.migrated.viewmodels.CalendarScreenViewModel
import com.davidlukash.bankapp.migrated.viewmodels.GlobalViewModel
import kotlinx.datetime.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen() {
    val globalViewModel: GlobalViewModel = viewModel(factory = ViewModelFactory)
    val account by remember { globalViewModel.currentAccountFlow }.collectAsState(null)
    val viewModel: CalendarScreenViewModel = viewModel(factory = ViewModelFactory)
    val currentDate by remember { viewModel.currentDate }.collectAsState()
    var datePickerVisible by viewModel.datePickerVisible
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
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = currentDate.atTime(12, 0).toInstant(TimeZone.currentSystemDefault())
            .toEpochMilliseconds()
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

    LaunchedEffect(datePickerState.selectedDateMillis) {
        datePickerState.selectedDateMillis?.let { millis ->
            val instant = Instant.fromEpochMilliseconds(millis)
            viewModel.changeDate(instant.toLocalDateTime(TimeZone.currentSystemDefault()).date)
            datePickerVisible = false
        }
    }

    BottomSheetScaffold(
        sheetContent = {
            when (drawerContent) {
                AbstractTransactionHandlerViewModel.CurrentDrawer.INFO_TRANSACTION -> {
                    (drawerData as? Transaction)?.let { transaction ->
                        TransactionInfoDrawer(viewModel, transaction)
                    }
                }

                AbstractTransactionHandlerViewModel.CurrentDrawer.EDIT_TRANSACTION -> {
                    (drawerData as? Transaction)?.let { transaction ->
                        TransactionEditCreateDrawer(viewModel, transaction, null, scaffoldState)
                    }

                    (drawerData as? RecurringTransaction)?.let { transaction ->
                        TransactionEditCreateDrawer(viewModel, null, transaction, scaffoldState)
                    }
                }

                AbstractTransactionHandlerViewModel.CurrentDrawer.INFO_RECURRING -> {
                    (drawerData as? RecurringTransaction)?.let { transaction ->
                        TransactionInfoDrawer(viewModel, transaction)
                    }
                }

                AbstractTransactionHandlerViewModel.CurrentDrawer.ADD_TRANSACTION -> {
                    (drawerData as? TransactionType)?.let { type ->
                        TransactionEditCreateDrawer(viewModel, null, null, scaffoldState, type)
                    }
                }

                AbstractTransactionHandlerViewModel.CurrentDrawer.NONE -> {}
            }
        },
        scaffoldState = scaffoldState,
        topBar = {
            TopBar()
        },
        modifier = Modifier.fillMaxSize().padding(16.dp)
    ) { innerPadding ->
        AnimatedVisibility(
            visible = !datePickerVisible,
            enter = fadeIn() + slideInVertically(),
            exit = fadeOut() + slideOutVertically(),
        ) {
            Scaffold(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                containerColor = Color.Transparent,
            ) { innerPadding ->
                MainContent(innerPadding, scaffoldState)
            }
        }
        AnimatedVisibility(
            visible = datePickerVisible,
            enter = fadeIn() + slideInVertically(),
            exit = fadeOut() + slideOutVertically(),
        ) {
            val colors = DatePickerDefaults.colors()
            Surface(
                color = colors.containerColor,
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    DatePicker(
                        state = datePickerState,
                        modifier = Modifier.fillMaxSize().weight(1f),
                    )
                    TextButton(
                        onClick = {
                            datePickerVisible = false
                        },
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text("Dismiss")
                    }
                }
            }
        }
    }
}