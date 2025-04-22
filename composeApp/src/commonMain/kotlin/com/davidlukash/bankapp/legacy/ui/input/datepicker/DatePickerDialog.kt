package com.davidlukash.bankapp.legacy.ui.input.datepicker

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.ExperimentalComposeUiApi
import kotlinx.datetime.*

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun DatePickerDialog(
    initialDate: LocalDate,
    onDateSelected: (LocalDate) -> Unit = {},
    onDismiss: () -> Unit = {},
) {

    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = initialDate // Convert the date to epoch milliseconds
            .atTime(0, 0).toInstant(TimeZone.currentSystemDefault()).toEpochMilliseconds()
    )

    DatePickerDialog(onDismissRequest = onDismiss, confirmButton = {
        Button(onClick = {
            datePickerState.selectedDateMillis?.let { millis ->
                val instant = Instant.fromEpochMilliseconds(millis)
                onDateSelected(instant.toLocalDateTime(TimeZone.currentSystemDefault()).date)
            }
            onDismiss()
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