package com.davidlukash.bankapp.migrated.ui.screens.home

import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.*
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.davidlukash.bankapp.migrated.ViewModelFactory
import com.davidlukash.bankapp.migrated.viewmodels.HomeScreenViewModel
import kotlinx.coroutines.delay

@Composable
fun GraphGrid() {
    val viewModel: HomeScreenViewModel = viewModel(factory = ViewModelFactory)
    val accountReducedData by remember { viewModel.accountReducedData }.collectAsState()
    var graphOpened by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(1000)
        graphOpened = true
    }

    LazyVerticalGrid(columns = GridCells.Adaptive(512.dp)) {
        items(accountReducedData.keys.toList()) { account ->
            val reducedData = accountReducedData[account]
            reducedData?.let { reducedData ->
                val dates =
                    reducedData.map { "${it.date.dayOfMonth}" }
                val totalData = reducedData.map { it.total }
                LineGraph(account = account, totalData = totalData, dates = dates, loading = !graphOpened)
            }
        }
    }
}