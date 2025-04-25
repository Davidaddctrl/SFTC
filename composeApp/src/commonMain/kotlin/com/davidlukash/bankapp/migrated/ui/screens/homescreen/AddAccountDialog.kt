package com.davidlukash.bankapp.migrated.ui.screens.homescreen

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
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
        icon = {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = null,
                modifier = Modifier.size(64.dp)
            )
        },
        text = {
            TextField(
                label = { Text("Account Name") },
                value = accountName,
                onValueChange = {
                    accountName = it
                    canCreate =
                        accountName == accountName.removePrefix(" ").removeSuffix(" ")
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