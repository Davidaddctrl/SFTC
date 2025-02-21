package com.davidlukash.bankapp.datepicker

import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import kotlinx.datetime.*

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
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

    LaunchedEffect(datePickerState.selectedDateMillis) {
        if (datePickerState.selectedDateMillis != null) {
            val instant = Instant.fromEpochMilliseconds(datePickerState.selectedDateMillis!!)
            val date = instant.toLocalDateTime(TimeZone.currentSystemDefault()).date
            if (date != initialDate)
                onDateSelected(date)
        }
    }

    val density = LocalDensity.current

    CompositionLocalProvider(LocalDensity provides density) {
        val offset = IntOffset(x = (-35 * density.density).toInt(), y = (60 * density.density).toInt())
        Popup(
            onDismissRequest = onDismiss,
            properties = PopupProperties(focusable = true),
            offset = offset,
        ) {
            CompositionLocalProvider(LocalDensity provides density) {
                Surface(
                    modifier = Modifier.width(350.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.background,
                    shadowElevation = 8.dp
                ) {
                    DatePicker(state = datePickerState)
                }
            }
        }
    }

}