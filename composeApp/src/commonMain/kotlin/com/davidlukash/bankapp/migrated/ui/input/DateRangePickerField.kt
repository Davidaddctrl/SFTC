package com.davidlukash.bankapp.migrated.ui.input

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davidlukash.bankapp.migrated.ui.dateFormat
import kotlinx.datetime.LocalDate
import kotlinx.datetime.format

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateRangePickerField(
    dateRange: Pair<LocalDate, LocalDate>,
    label: String,
    iconEnabled: Boolean = true,
    fieldEnabled: Boolean = true,
    trailingIcon: @Composable () -> Unit = {},
    onDateSelected: (Pair<LocalDate, LocalDate>) -> Unit = {},
) {
    var showDatePicker by remember { mutableStateOf(false) } // Variable for the visibility of the date picker
    val startDateText by derivedStateOf { dateRange.first.format(dateFormat) }  // The date text
    val endDateText by derivedStateOf { dateRange.second.format(dateFormat) }  // The date text
    val dateText by derivedStateOf { "$startDateText - $endDateText" }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        TextField(
            value = dateText,
            onValueChange = { },
            label = { Text(label) },
            readOnly = true,
            trailingIcon = {
                Row {
                    IconButton(onClick = {
                        showDatePicker = !showDatePicker
                    }, enabled = iconEnabled) {
                        Icon(
                            imageVector = Icons.Default.DateRange, contentDescription = "Select date"
                        )
                    }
                    trailingIcon.invoke()
                }
            },
            enabled = fieldEnabled,
            modifier = Modifier.width(280.dp).focusable(),
        )

        if (showDatePicker)
            DateRangePickerDialog(dateRange, onDateSelected = { selectedDate ->
                onDateSelected(selectedDate)
            }, onDismiss = {
                showDatePicker = false
            })
    }
}

