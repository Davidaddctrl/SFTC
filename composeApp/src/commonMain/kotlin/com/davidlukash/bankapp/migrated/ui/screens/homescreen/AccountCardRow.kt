package com.davidlukash.bankapp.migrated.ui.screens.homescreen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedCard
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.dp
import com.davidlukash.bankapp.horizontalLazyRowScroll
import com.davidlukash.bankapp.migrated.database.entities.Account

@Composable
fun AccountCardRow(accounts: List<Pair<Double, Account>>, openAccount: (Account) -> Unit, onDelete: () -> Unit) {
    val coroutineScope = rememberCoroutineScope()
    val lazyState = rememberLazyListState()
    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp)
            .horizontalLazyRowScroll(coroutineScope, lazyState)
            .padding(vertical = 8.dp),
        state = lazyState,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(accounts) { (total, account) ->
            AccountCard(account, total, {
                openAccount(account)
            }, onDelete)
        }

        item {
            AddAccountCard()
        }
    }
}