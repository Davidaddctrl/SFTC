package com.davidlukash.bankapp.migrated.ui.screens.calendar

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.BottomSheetScaffoldState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.davidlukash.bankapp.migrated.ViewModelFactory
import com.davidlukash.bankapp.migrated.database.TransactionType
import com.davidlukash.bankapp.migrated.viewmodels.CalendarScreenViewModel
import com.davidlukash.bankapp.migrated.viewmodels.CalendarScreenViewModel.CurrentDrawer
import kotlinx.coroutines.launch


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainContent(innerPadding: PaddingValues, scaffoldState: BottomSheetScaffoldState) {
    val viewModel: CalendarScreenViewModel = viewModel(factory = ViewModelFactory)
    val coroutineScope = rememberCoroutineScope()
    Column(
        modifier = Modifier.padding(innerPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
        TopTotalDisplay()
        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
        FullDisplay(
            onInfoTransaction = {
                viewModel.setCurrentDrawer(
                    CurrentDrawer.INFO_TRANSACTION,
                    it
                )
                coroutineScope.launch {
                    scaffoldState.bottomSheetState.expand()
                }
            },
            onEditTransaction = {
                viewModel.setCurrentDrawer(
                    CurrentDrawer.EDIT_TRANSACTION,
                    it
                )
                coroutineScope.launch {
                    scaffoldState.bottomSheetState.expand()
                }
            },
            onDeleteTransaction = { },
            onInfoRecurringTransaction = { },
            onEditRecurringTransaction = { },
            onDeleteRecurringTransaction = { },
            onAddTransaction = {
                viewModel.setCurrentDrawer(
                    CurrentDrawer.ADD_TRANSACTION,
                    it ?: TransactionType.SPENT
                )
                coroutineScope.launch {
                    scaffoldState.bottomSheetState.expand()
                }
            }
        )
    }
}