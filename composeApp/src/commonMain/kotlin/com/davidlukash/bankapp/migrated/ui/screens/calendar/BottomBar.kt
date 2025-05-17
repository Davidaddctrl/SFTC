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
import com.davidlukash.bankapp.migrated.ui.input.SeperatedDatePicker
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
        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
        DatePickerField(currentDate, label = "Current Date") { viewModel.changeDate(it) }
        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
    }
}