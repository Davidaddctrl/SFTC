package com.davidlukash.bankapp.migrated.ui.screens.calendar

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SheetValue
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.material3.rememberStandardBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.davidlukash.bankapp.migrated.ViewModelFactory
import com.davidlukash.bankapp.migrated.viewmodels.CalendarScreenViewModel
import com.davidlukash.bankapp.migrated.viewmodels.HomeScreenViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen() {
    val viewModel: CalendarScreenViewModel = viewModel(factory = ViewModelFactory)
    val snackbarHostState = remember { SnackbarHostState() }
    val scaffoldState = rememberBottomSheetScaffoldState(
        snackbarHostState = snackbarHostState,
        bottomSheetState = rememberStandardBottomSheetState(
            skipHiddenState = false,
            initialValue = SheetValue.Hidden
        )
    )

    LaunchedEffect(Unit) {
        viewModel.snackbarFlow.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    BottomSheetScaffold(
        sheetContent = {
        },
        scaffoldState = scaffoldState,
        topBar = {
            TopBar()
        },
        modifier = Modifier.fillMaxSize().padding(16.dp)
    ) { innerPadding ->
        MainContent(innerPadding, scaffoldState)
    }
}