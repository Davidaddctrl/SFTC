package com.davidlukash.bankapp.migrated.ui.screens.home

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.davidlukash.bankapp.migrated.ViewModelFactory
import com.davidlukash.bankapp.migrated.database.entities.Account
import com.davidlukash.bankapp.migrated.viewmodels.HomeScreenViewModel

@Composable
fun DeleteAccountDialog(account: Account, closeDialog: () -> Unit = {}) {
    val viewModel: HomeScreenViewModel = viewModel(factory = ViewModelFactory)
    AlertDialog(
        icon = { Icon(imageVector = Icons.Filled.Delete, contentDescription = null, modifier = Modifier.size(64.dp)) },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(account.name, textAlign = TextAlign.Center)
                Text("This will delete this account and any transactions associated with it.", textAlign = TextAlign.Center)
            }
        },
        title = {
            Text("Delete Account?", style = LocalTextStyle.current.copy(fontWeight = FontWeight.Medium))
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