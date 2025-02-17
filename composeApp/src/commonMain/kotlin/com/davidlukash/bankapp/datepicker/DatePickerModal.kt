package com.davidlukash.bankapp.datepicker

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import kotlinx.datetime.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerModal(
    initialDate: LocalDate,
    onDateSelected: (LocalDate) -> Unit = {},
    onDismiss: () -> Unit = {},
) {

    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = initialDate // Convert the date to epoch milliseconds
            .atTime(0, 0).toInstant(TimeZone.currentSystemDefault()).toEpochMilliseconds()
    )


    DatePickerDialog(onDismissRequest = onDismiss, confirmButton = {
        TextButton(onClick = {
            val instant = Instant.fromEpochMilliseconds(datePickerState.selectedDateMillis!!)
            onDateSelected(instant.toLocalDateTime(TimeZone.currentSystemDefault()).date)
        }) {
            Text("OK")
        }
    }, dismissButton = {
        TextButton(onClick = onDismiss) {
            Text("Cancel")
        }
    }) {
        DatePicker(state = datePickerState)
    }
}