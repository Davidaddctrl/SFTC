package com.davidlukash.bankapp.migrated.ui.screens.homescreen

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.davidlukash.bankapp.migrated.ViewModelFactory
import com.davidlukash.bankapp.migrated.database.entities.Account
import com.davidlukash.bankapp.migrated.viewmodels.GlobalViewModel
import kotlinx.coroutines.CoroutineScope

@Composable
fun AccountCard(account: Account, total: Double, openAccount: () -> Unit, onDelete: () -> Unit) {
    val viewModel: GlobalViewModel = viewModel(factory = ViewModelFactory)
    val currentAccount by remember { viewModel.currentAccountNameState }.collectAsState()
    Card(
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.shadow(8.dp, RoundedCornerShape(16.dp)).height(150.dp).widthIn(min = 300.dp).then(
            if (currentAccount == account.name)
                Modifier.border(
                    width = 6.dp,
                    account.color,
                    shape = RoundedCornerShape(16.dp)
                )
            else Modifier
        ),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(8.dp)
        ) {
            AccountItem(account, total, openAccount, onDelete)
        }
    }
}