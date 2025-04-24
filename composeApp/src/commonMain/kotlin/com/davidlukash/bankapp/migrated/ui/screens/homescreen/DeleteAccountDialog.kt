package com.davidlukash.bankapp.migrated.ui.screens.homescreen

import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.davidlukash.bankapp.migrated.ViewModelFactory
import com.davidlukash.bankapp.migrated.database.entities.Account
import com.davidlukash.bankapp.migrated.viewmodels.HomeScreenViewModel

@Composable
fun DeleteAccountDialog(account: Account, closeDialog: () -> Unit = {}) {
    val viewModel: HomeScreenViewModel = viewModel(factory = ViewModelFactory)
    AlertDialog(
        text = {
            Text("Are you sure you want to delete account named ${account.name}?")
        },
        title = {
            Text("Are You Sure?")
        },
        confirmButton = {
            Button(
                onClick = {
                    closeDialog()
                    viewModel.deleteAccount(account.name)
                },
            ) {
                Text("Delete")
            }
        },
        dismissButton = {
            TextButton(onClick = { closeDialog() }) {
                Text("Dismiss")
            }
        },
        onDismissRequest = {
            closeDialog()
        }
    )
}