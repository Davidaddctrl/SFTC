package com.davidlukash.bankapp.migrated.ui.screens.calendar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import com.davidlukash.bankapp.migrated.ViewModelFactory
import com.davidlukash.bankapp.migrated.viewmodels.CalendarScreenViewModel
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.davidlukash.bankapp.migrated.ui.input.DatePickerDialog
import com.davidlukash.bankapp.migrated.ui.input.DatePickerField
import com.davidlukash.bankapp.migrated.ui.input.DropdownSelection
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.plus
import java.time.YearMonth

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BottomBar() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        val viewModel: CalendarScreenViewModel = viewModel(factory = ViewModelFactory)
        val currentDate by remember { viewModel.currentDate }.collectAsState()
        var pickerOpened by remember { mutableStateOf(false) }
        if (pickerOpened) {
            DatePickerDialog(
                currentDate,
                { viewModel.changeDate(it) },
                { pickerOpened = false }
            )
        }
        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp, alignment = Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically)
        ) {
            key(currentDate) {
                val years = ((currentDate.year - 5)..(currentDate.year + 5)).map { it.toString() }
                DropdownSelection(
                    "Year",
                    years,
                    currentDate.year.toString(),
                    modifier = Modifier.width(112.dp)
                ) {
                    val newYear = it.toInt()
                    viewModel.changeDate(
                        currentDate.plus(
                            newYear - currentDate.year,
                            DateTimeUnit.YEAR
                        )
                    )
                }
                val monthMap = mutableMapOf(
                    "January" to 1,
                    "February" to 2,
                    "March" to 3,
                    "April" to 4,
                    "May" to 5,
                    "June" to 6,
                    "July" to 7,
                    "August" to 8,
                    "September" to 9,
                    "October" to 10,
                    "November" to 11,
                    "December" to 12,
                )
                DropdownSelection("Month", monthMap, currentDate.monthNumber, modifier = Modifier.width(160.dp)) {
                    val newMonth = it.toInt()
                    viewModel.changeDate(
                        currentDate.plus(
                            newMonth - currentDate.monthNumber,
                            DateTimeUnit.MONTH
                        )
                    )
                }
                val yearMonth = YearMonth.of(currentDate.year, currentDate.monthNumber)
                val days = (1..yearMonth.lengthOfMonth()).map { it.toString() }
                DropdownSelection("Day", days, currentDate.dayOfMonth.toString(), modifier = Modifier.width(96.dp)) {
                    val newDay = it.toInt()
                    viewModel.changeDate(
                        currentDate.plus(
                            newDay - currentDate.dayOfMonth,
                            DateTimeUnit.DAY
                        )
                    )
                }
                IconButton(
                    onClick = {
                        pickerOpened = true
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.DateRange,
                        contentDescription = null,
                    )
                }
            }
        }
    }
}