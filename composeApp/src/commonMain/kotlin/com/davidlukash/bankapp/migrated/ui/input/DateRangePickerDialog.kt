package com.davidlukash.bankapp.migrated.ui.input

import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.datetime.*

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun DateRangePickerDialog(
    dateRange: Pair<LocalDate, LocalDate>,
    onDateSelected: (Pair<LocalDate, LocalDate>) -> Unit = {},
    onDismiss: () -> Unit = {},
) {

    val datePickerState = rememberDateRangePickerState(
        initialSelectedStartDateMillis = dateRange.first // Convert the date to epoch milliseconds
            .atTime(12, 0).toInstant(TimeZone.currentSystemDefault()).toEpochMilliseconds(),

        initialSelectedEndDateMillis = dateRange.first // Convert the date to epoch milliseconds
            .atTime(12, 0).toInstant(TimeZone.currentSystemDefault()).toEpochMilliseconds()
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(onClick = {
                datePickerState.selectedStartDateMillis?.let { startMillis ->
                    datePickerState.selectedEndDateMillis?.let { endMillis ->
                        val startInstant = Instant.fromEpochMilliseconds(startMillis)
                        val endInstant = Instant.fromEpochMilliseconds(endMillis)
                        onDateSelected(
                            Pair(
                                startInstant.toLocalDateTime(TimeZone.currentSystemDefault()).date,
                                endInstant.toLocalDateTime(TimeZone.currentSystemDefault()).date
                            )
                        )
                    }
                }
                onDismiss()
            }) {
                Text("OK")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
        modifier = Modifier.wrapContentHeight().requiredWidth(480.dp)
            .heightIn(max = 568.dp),
        text = {
            DateRangePicker(state = datePickerState)
        }
    )

}