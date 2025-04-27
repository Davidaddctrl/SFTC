package com.davidlukash.bankapp.migrated.ui.screens.calendar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import com.davidlukash.bankapp.migrated.ViewModelFactory
import com.davidlukash.bankapp.migrated.viewmodels.CalendarScreenViewModel
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.davidlukash.bankapp.migrated.ui.input.DatePickerField

@Composable
fun BottomBar() {
    Row(
        horizontalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxWidth()
    ) {
        val viewModel: CalendarScreenViewModel = viewModel(factory = ViewModelFactory)
        val currentDate by remember { viewModel.currentDate }.collectAsState()
        DatePickerField(
            currentDate,
            "Current Date",
        ) { viewModel.changeDate(it) }
    }
}