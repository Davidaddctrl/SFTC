package com.davidlukash.bankapp.datepicker

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import com.davidlukash.bankapp.dateFormat
import com.davidlukash.bankapp.logger
import kotlinx.datetime.LocalDate
import kotlinx.datetime.format
import kotlin.math.log2

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerField(
    initialDate: LocalDate,
    label: String,
    enabled: Boolean = true,
    onDateSelected: (LocalDate) -> Unit = {}
) {
    var showDatePicker by remember { mutableStateOf(false) } // Variable for the visibility of the date picker
    var date by remember { mutableStateOf(initialDate) } // Variable for the current date
    var dateText by remember { mutableStateOf(initialDate.format(dateFormat)) } // The date text

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        TextField(
            value = dateText,
            onValueChange = { },
            label = { Text(label) },
            readOnly = true,
            trailingIcon = {
                IconButton(onClick = {
                    showDatePicker = !showDatePicker
                }, enabled = enabled) {
                    Icon(
                        imageVector = Icons.Default.DateRange, contentDescription = "Select date"
                    )
                }
            },
            enabled = enabled,
            modifier = Modifier.width(280.dp)
        )

        if (showDatePicker)
            DatePickerModal(date, onDateSelected = { selectedDate ->
                onDateSelected(selectedDate)
                date = selectedDate
                dateText = selectedDate.format(dateFormat)
            }, onDismiss = {
                showDatePicker = false
            })
    }
}

