package com.davidlukash.bankapp.migrated.ui.transaction

import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.davidlukash.bankapp.migrated.database.RecurringType
import com.davidlukash.bankapp.migrated.ui.input.DatePickerField
import com.davidlukash.bankapp.migrated.ui.input.DropdownSelection
import kotlinx.datetime.LocalDate

@Composable
fun MoreEditContent(
    moreExpanded: Boolean,
    setExpanded: (Boolean) -> Unit,
    currentDate: LocalDate,
    setCurrentDate: (LocalDate) -> Unit,
    isRecurring: Boolean,
    setIsRecurring: (Boolean) -> Unit,
    recurringType: RecurringType,
    setRecurringType: (RecurringType) -> Unit,
    endDateEnabled: Boolean,
    setEndDateEnabled: (Boolean) -> Unit,
    endDate: LocalDate,
    setEndDate: (LocalDate) -> Unit,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxSize().padding(
            start = 16.dp, end = 16.dp,
            top = 4.dp, bottom = if (moreExpanded) 16.dp else 4.dp
        )
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                if (!moreExpanded) "More" else "Less",
                style = LocalTextStyle.current.copy(fontWeight = FontWeight.Medium)
            )
            val rotation by animateFloatAsState(
                if (moreExpanded) 0f else 180f,
                animationSpec = tween(durationMillis = 500)
            )
            val contentColor = LocalContentColor.current
            IconToggleButton(
                checked = moreExpanded,
                onCheckedChange = { setExpanded(it) },
            ) {
                Icon(
                    Icons.Filled.ArrowDropDown,
                    null,
                    Modifier.rotate(
                        rotation
                    ).size(24.dp),
                    tint = contentColor
                )
            }
        }
        AnimatedVisibility(
            moreExpanded,
            enter = slideInVertically() + fadeIn(),
            exit = slideOutVertically() + fadeOut()
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                DatePickerField(
                    currentDate,
                    "Transaction Date",
                    modifier = Modifier.fillMaxWidth()
                ) {
                    setCurrentDate(it)
                }
                HorizontalDivider()
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Is Recurring", fontWeight = FontWeight.Medium)
                    Checkbox(
                        checked = isRecurring,
                        onCheckedChange = { setIsRecurring(it) },
                    )
                }
                HorizontalDivider()
                AnimatedVisibility(
                    isRecurring,
                    enter = slideInVertically() + fadeIn(),
                    exit = slideOutVertically() + fadeOut()
                ) {
                    fun calculateMap(map: SnapshotStateMap<String, RecurringType>) {
                        map.clear()
                        map[RecurringType.Companion.toWords(RecurringType.WOW, currentDate)] =
                            RecurringType.WOW
                        map[RecurringType.Companion.toWords(RecurringType.MONW, currentDate)] =
                            RecurringType.MONW
                        map[RecurringType.Companion.toWords(RecurringType.MOND, currentDate)] =
                            RecurringType.MOND
                        map[RecurringType.Companion.toWords(RecurringType.AOD, currentDate)] =
                            RecurringType.AOD
                    }

                    val dropdownMap = remember {
                        val map = mutableStateMapOf<String, RecurringType>()
                        calculateMap(map)
                        map
                    }

                    LaunchedEffect(currentDate) {
                        calculateMap(dropdownMap)
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        DropdownSelection(
                            "Recurring Type", dropdownMap, recurringType,
                            modifier = Modifier.fillMaxWidth()
                        ) { option ->
                            setRecurringType(option)
                        }
                        HorizontalDivider()
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Ends", fontWeight = FontWeight.Medium)
                            Checkbox(
                                checked = endDateEnabled,
                                onCheckedChange = { setEndDateEnabled(it) }
                            )
                        }
                        HorizontalDivider()
                        AnimatedVisibility(
                            endDateEnabled,
                            enter = slideInVertically() + fadeIn(),
                            exit = slideOutVertically() + fadeOut()
                        ) {
                            DatePickerField(
                                endDate, "End Date",
                                modifier = Modifier.fillMaxWidth()
                            ) { date ->
                                setEndDate(date)
                            }
                        }
                    }
                }
            }
        }
    }
}