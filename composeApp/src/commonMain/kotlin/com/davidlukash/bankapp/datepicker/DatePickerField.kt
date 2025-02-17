package com.davidlukash.bankapp.datepicker

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import com.davidlukash.bankapp.dateFormat
import kotlinx.datetime.LocalDate
import kotlinx.datetime.format

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePicker(
    initialDate: LocalDate,
    label: String,
    onDateSelected: (LocalDate) -> Unit = {},
    onDismiss: () -> Unit = {},
) {
    var showDatePicker by remember { mutableStateOf(false) } // Variable for the visibility of the date picker
    var date by remember { mutableStateOf(initialDate) } // Variable for the current date
    var dateText by remember { mutableStateOf(initialDate.format(dateFormat)) } // The date text

    OutlinedTextField(
        value = dateText,
        onValueChange = { },
        label = { Text(label) },
        readOnly = true,
        trailingIcon = {
            IconButton(onClick = { showDatePicker = !showDatePicker }) {
                Icon(
                    imageVector = Icons.Default.DateRange, contentDescription = "Select date"
                )
            }
        },
    )

    if (showDatePicker) {
        DatePickerModal(date, onDateSelected = { selectedDate ->
            onDateSelected(selectedDate)
            date = selectedDate
            dateText = selectedDate.format(dateFormat)
            showDatePicker = false
        }, onDismiss = {
            onDismiss()
            showDatePicker = false
        })
    }
}

