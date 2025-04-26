package com.davidlukash.bankapp.migrated.ui.screens.homescreen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.BottomSheetScaffoldState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davidlukash.bankapp.horizontalLazyRowScroll
import com.davidlukash.bankapp.migrated.database.entities.Account

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountCardRow(accounts: List<Pair<Double, Account>>, scaffoldState: BottomSheetScaffoldState, openAccount: (Account) -> Unit, onDelete: (Account) -> Unit) {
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
        items(accounts, key = { it.second.name }) { (total, account) ->
            AccountCard(account, total, {
                openAccount(account)
            }, {
                onDelete(account)
            })
        }

        item {
            AddAccountCard(scaffoldState)
        }
    }
}