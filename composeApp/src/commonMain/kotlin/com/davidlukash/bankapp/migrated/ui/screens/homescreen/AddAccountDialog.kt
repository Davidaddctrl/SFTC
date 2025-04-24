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
import com.davidlukash.bankapp.migrated.viewmodels.HomeScreenViewModel

@Composable
fun AddAccountDialog(closeDialog: () -> Unit = {}) {
    val viewModel: HomeScreenViewModel = viewModel(factory = ViewModelFactory)
    val accounts by remember { viewModel.accounts }.collectAsState()
    val accountNames by derivedStateOf {
        accounts.map {
            it.second.name
        }
    }
    var accountName by remember { mutableStateOf("") }
    var canCreate by remember { mutableStateOf(false) }
    AlertDialog(
        text = {
            TextField(
                label = { Text("Account Name") },
                value = accountName,
                onValueChange = {
                    accountName = it
                    canCreate =
                        accountName == accountName.removeSurrounding(" ")
                                && accountName.isNotBlank()
                                && !accountNames.contains(accountName)
                },
                singleLine = true,
                keyboardActions = KeyboardActions(onDone = {
                    if (canCreate) {
                        closeDialog()
                        viewModel.addAccount(accountName)
                    }
                }),
            )
        },
        title = {
            Text("Create Account")
        },
        confirmButton = {
            Button(
                onClick = {
                    closeDialog()
                    viewModel.addAccount(accountName)
                },
                enabled = canCreate
            ) {
                Text("Create")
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