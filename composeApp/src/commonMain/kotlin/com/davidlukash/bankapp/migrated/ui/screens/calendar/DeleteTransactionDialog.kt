package com.davidlukash.bankapp.migrated.ui.screens.calendar

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetScaffoldState
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.davidlukash.bankapp.migrated.ViewModelFactory
import com.davidlukash.bankapp.migrated.database.entities.RecurringTransaction
import com.davidlukash.bankapp.migrated.database.entities.Transaction
import com.davidlukash.bankapp.migrated.viewmodels.CalendarScreenViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeleteTransactionDialog(data: Any, close: () -> Unit) {
    val viewModel: CalendarScreenViewModel = viewModel(factory = ViewModelFactory)
    if (data is RecurringTransaction || data is Transaction)
        AlertDialog(
            onDismissRequest = {
                close()
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (data is RecurringTransaction)
                            viewModel.deleteTransaction(data)
                        else if (data is Transaction)
                            viewModel.deleteTransaction(data)
                        close()
                    }
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    close()
                }) {
                    Text("Dismiss")
                }
            },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (data is RecurringTransaction)
                        Text(data.description)
                    else if (data is Transaction)
                        Text(data.description)
                    Text("Are you sure you want to delete this transaction?")
                }
            },
            title = {
                Text("Delete Transaction?", fontWeight = FontWeight.Medium)
            },
            icon = { Icon(imageVector = Icons.Filled.Delete, contentDescription = null, modifier = Modifier.size(64.dp)) },
        )
}