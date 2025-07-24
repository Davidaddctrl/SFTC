package com.davidlukash.bankapp.migrated.ui.screens.calendar

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.davidlukash.bankapp.migrated.ViewModelFactory
import com.davidlukash.bankapp.migrated.database.TransactionType
import com.davidlukash.bankapp.migrated.ui.dateFormat
import com.davidlukash.bankapp.migrated.viewmodels.AbstractTransactionHandlerViewModel
import com.davidlukash.bankapp.migrated.viewmodels.CalendarScreenViewModel
import kotlinx.coroutines.launch
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.format
import kotlinx.datetime.minus
import kotlinx.datetime.plus


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainContent(innerPadding: PaddingValues, scaffoldState: BottomSheetScaffoldState) {
    val viewModel: CalendarScreenViewModel = viewModel(factory = ViewModelFactory)
    val coroutineScope = rememberCoroutineScope()
    var transactionToDelete: Any? by remember { mutableStateOf(null) }
    transactionToDelete?.let { transaction ->
        DeleteTransactionDialog(transaction) {
            transactionToDelete = null
        }
    }
    Column(
        modifier = Modifier.padding(innerPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
        val currentDate by viewModel.currentDate.collectAsState()
        var datePickerVisible by viewModel.datePickerVisible
        val dateText by derivedStateOf { currentDate.format(dateFormat) } // The date text
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(
                onClick = {
                    viewModel.changeDate(
                        currentDate.minus(DatePeriod(days = 1))
                    )
                }
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = "Yesterday",
                    modifier = Modifier.rotate(90f)
                )
            }
            TextField(
                value = dateText,
                onValueChange = { },
                label = { Text("Current Date") },
                readOnly = true,
                trailingIcon = {
                    Row {
                        IconButton(onClick = {
                            datePickerVisible = !datePickerVisible
                        }) {
                            Icon(
                                imageVector = Icons.Default.DateRange, contentDescription = "Select date"
                            )
                        }
                    }
                },
                modifier = Modifier.width(280.dp).focusable(),
            )
            IconButton(
                onClick = {
                    viewModel.changeDate(
                        currentDate.plus(DatePeriod(days = 1))
                    )
                }
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = "Tomorrow",
                    modifier = Modifier.rotate(270f)
                )
            }
        }
        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
        TopTotalDisplay()
        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
        FullDisplay(
            onInfoTransaction = {
                viewModel.setCurrentDrawer(
                    AbstractTransactionHandlerViewModel.CurrentDrawer.INFO_TRANSACTION,
                    it
                )
                coroutineScope.launch {
                    scaffoldState.bottomSheetState.expand()
                }
            },
            onEditTransaction = {
                viewModel.setCurrentDrawer(
                    AbstractTransactionHandlerViewModel.CurrentDrawer.EDIT_TRANSACTION,
                    it
                )
                coroutineScope.launch {
                    scaffoldState.bottomSheetState.expand()
                }
            },
            onDeleteTransaction = {
                transactionToDelete = it
            },
            onInfoRecurringTransaction = {
                viewModel.setCurrentDrawer(
                    AbstractTransactionHandlerViewModel.CurrentDrawer.INFO_RECURRING,
                    it
                )
                coroutineScope.launch {
                    scaffoldState.bottomSheetState.expand()
                }
            },
            onEditRecurringTransaction = {
                viewModel.setCurrentDrawer(
                    AbstractTransactionHandlerViewModel.CurrentDrawer.EDIT_TRANSACTION,
                    it
                )
                coroutineScope.launch {
                    scaffoldState.bottomSheetState.expand()
                }
            },
            onDeleteRecurringTransaction = {
                transactionToDelete = it
            },
            onAddTransaction = {
                viewModel.setCurrentDrawer(
                    AbstractTransactionHandlerViewModel.CurrentDrawer.ADD_TRANSACTION,
                    it ?: TransactionType.SPENT
                )
                coroutineScope.launch {
                    scaffoldState.bottomSheetState.expand()
                }
            }
        )
    }
}