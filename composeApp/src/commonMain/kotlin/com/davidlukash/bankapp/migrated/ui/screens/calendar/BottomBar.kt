package com.davidlukash.bankapp.migrated.ui.screens.calendar

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.davidlukash.bankapp.migrated.ViewModelFactory
import com.davidlukash.bankapp.migrated.ui.dateFormat
import com.davidlukash.bankapp.migrated.viewmodels.CalendarScreenViewModel
import kotlinx.datetime.format

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BottomBar() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        val viewModel: CalendarScreenViewModel = viewModel(factory = ViewModelFactory)
        val currentDate by viewModel.currentDate.collectAsState()
        var datePickerVisible by viewModel.datePickerVisible
        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
        val dateText by derivedStateOf { currentDate.format(dateFormat) } // The date text

        TextField(
            value = dateText,
            onValueChange = { },
            label = { Text("Current Date") },
            readOnly = true,
            trailingIcon = {
                Row {
                    IconButton(onClick = {
                        datePickerVisible = !datePickerVisible
                    }) {
                        Icon(
                            imageVector = Icons.Default.DateRange, contentDescription = "Select date"
                        )
                    }
                }
            },
            modifier = Modifier.width(280.dp).focusable(),
        )

        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
    }
}