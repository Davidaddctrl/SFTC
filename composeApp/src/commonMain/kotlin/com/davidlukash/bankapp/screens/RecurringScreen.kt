package com.davidlukash.bankapp.screens

import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.davidlukash.bankapp.*
import com.davidlukash.bankapp.database.Category
import com.davidlukash.bankapp.database.RecurringTransaction
import com.davidlukash.bankapp.database.SelectedRecurringCategory
import com.davidlukash.bankapp.database.entry.EntryType
import com.davidlukash.bankapp.datepicker.DatePickerField
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

class RecurringScreen : Screen("RecurringScreen") {
    val recurringDialogState = mutableStateOf(false)

    @OptIn(ExperimentalLayoutApi::class)
    @Composable
    fun RecurringTransactionItem(transaction: RecurringTransaction) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            TextField(
                label = { Text("Money") },
                leadingIcon = {
                    Text("£")
                },
                value = format(transaction.money),
                onValueChange = {},
                readOnly = true,
            )
            TextField(
                label = { Text("Type") },
                value = transaction.type.name.lowercase().replaceFirstChar { it.uppercase() },
                onValueChange = {},
                readOnly = true,
            )
            if (transaction.description.isNotEmpty())
                TextField(
                    label = { Text("Description") },
                    value = transaction.description,
                    onValueChange = {},
                    readOnly = true,
                )
            StaticRecurringCategoryField(transaction)
            TextField(
                label = { Text("Recurring Type") },
                value = RecurringType.toWords(transaction.recurring_type, transaction.date),
                onValueChange = {},
                readOnly = true,
            )
            TextField(
                label = {
                    Text("Starts On")
                },
                value = dateFormat.format(transaction.date),
                onValueChange = {},
                readOnly = true,
            )
            if (transaction.end_date_enabled)
                TextField(
                    label = {
                        Text("Ends On")
                    },
                    value = dateFormat.format(transaction.end_date),
                    onValueChange = {},
                    readOnly = true,
                )
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(vertical = 16.dp)
        ) {
            Button(
                onClick = {
                    dispatchIO {
                        recurringTransactionDao.delete(transaction)
                    }
                }) {
                Text("Delete")
            }
        }
    }

    @OptIn(ExperimentalLayoutApi::class)
    @Composable
    fun RecurringDialog() {
        var recurringDialogOpen by remember { recurringDialogState }
        var bankCard by remember { bankCardState }
        if (recurringDialogOpen) {
            val stepState = remember { mutableStateOf(0) }
            var step by stepState
            var finishFunction: () -> RecurringOptions? by remember { mutableStateOf({ null }) }
            AlertDialog(
                onDismissRequest = { recurringDialogOpen = false },
                title = {
                    Text("Add Recurring Transaction", textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                },
                text = {
                    finishFunction = RecurringMenu(stepState)
                },
                confirmButton = {
                    if (step == 0) {
                        Button(
                            onClick = {
                                step = 1
                            }
                        ) {
                            Text("Next Step")
                        }
                    } else {
                        Row {
                            Button(
                                onClick = {
                                    step = 0
                                }
                            ) {
                                Text("Previous Step")
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    recurringDialogOpen = false
                                    val options = finishFunction.invoke()
                                    options?.apply {
                                        dispatchIO {
                                            val transaction = RecurringTransaction(
                                                money = money,
                                                description = description,
                                                type = type,
                                                date = date,
                                                recurring_type = recurringType,
                                                end_date_enabled = endDateEnabled,
                                                end_date = endDate,
                                                card_name = bankCard?.name!!
                                            )
                                            recurringTransactionDao.insert(transaction)
                                            selectedRecurringCategoryDao.insertAll(
                                                selectedCategories.map { SelectedRecurringCategory(
                                                    it.name, transaction.id
                                                ) }
                                            )
                                        }
                                    }
                                }
                            ) {
                                Text("Finish")
                            }
                        }
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            recurringDialogOpen = false
                        },
                    ) {
                        Text("Cancel")
                    }
                }
            )
        }
    }

    data class RecurringOptions(
        val money: Double,
        val description: String,
        val type: EntryType,
        val date: LocalDate,
        val selectedCategories: List<Category>,
        val recurringType: RecurringType,
        val endDateEnabled: Boolean,
        val endDate: LocalDate,
    )

    @OptIn(ExperimentalLayoutApi::class, ExperimentalAnimationApi::class)
    @Composable
    fun RecurringMenu(stepState: MutableState<Int>): () -> RecurringOptions {
        var step by stepState
        var moneyText by remember { mutableStateOf(format(0.0)) }
        var descriptionText by remember { mutableStateOf("") }
        var type by remember { mutableStateOf(EntryType.SPENT) }
        var date by remember {
            mutableStateOf(
                Clock.System.now().toLocalDateTime(
                    TimeZone.currentSystemDefault()
                ).date
            )
        }
        var recurringType by remember { mutableStateOf(RecurringType.WOW) }
        var endDateEnabled by remember { mutableStateOf(false) }
        var endDate by remember {
            mutableStateOf(
                Clock.System.now().toLocalDateTime(
                    TimeZone.currentSystemDefault()
                ).date
            )
        }
        val selectedCategoriesState: MutableState<List<Category>> = remember { mutableStateOf(listOf()) }
        var selectedCategories: List<Category> by remember { selectedCategoriesState }

        fun calculateMap(map: SnapshotStateMap<String, RecurringType>) {
            map.clear()
            map[RecurringType.toWords(RecurringType.WOW, date)] = RecurringType.WOW
            map[RecurringType.toWords(RecurringType.MONW, date)] = RecurringType.MONW
            map[RecurringType.toWords(RecurringType.MOND, date)] = RecurringType.MOND
            map[RecurringType.toWords(RecurringType.AOD, date)] = RecurringType.AOD
        }

        var dropdownMap = remember {
            val map = mutableStateMapOf<String, RecurringType>()
            calculateMap(map)
            map
        }

        LaunchedEffect(Unit) {
            step = 0
            moneyText = format(0.0)
            descriptionText = ""
            type = EntryType.SPENT
            date = Clock.System.now().toLocalDateTime(
                TimeZone.currentSystemDefault()
            ).date
            recurringType = RecurringType.WOW
            endDateEnabled = false
            endDate = Clock.System.now().toLocalDateTime(
                TimeZone.currentSystemDefault()
            ).date
            selectedCategories = listOf()
            calculateMap(dropdownMap)
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            if (step == 0) {
                TextField(
                    value = moneyText, onValueChange = { oldInput ->
                        // Allow only valid decimal input
                        val (money, _) = moneyField(oldInput, moneyText)
                        moneyText = format(money)
                    }, label = { Text("Money") }, keyboardOptions = KeyboardOptions.Default.copy(
                        keyboardType = KeyboardType.Decimal
                    ), leadingIcon = { Text("£") }, singleLine = true
                )
                DropdownSelection(
                    "Type", mapOf(
                        "Spent" to EntryType.SPENT,
                        "Earned" to EntryType.EARNED
                    ), type
                ) { option ->
                    type = option
                }
                TextField(value = descriptionText, label = { Text("Description") }, onValueChange = { value ->
                    descriptionText = value
                })
                RecurringCategoryDropdown(selectedCategoriesState) { categories ->
                    selectedCategories = categories
                }
            } else if (step == 1) {
                DatePickerField(date, "Start Date") {
                    date = it
                    calculateMap(dropdownMap)
                }
                DropdownSelection("Recurring Type", dropdownMap, recurringType) { option ->
                    recurringType = option
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = endDateEnabled,
                            onCheckedChange = { endDateEnabled = it }
                        )
                        Text("Has end date")
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    DatePickerField(endDate, "End Date", enabled = endDateEnabled) { date ->
                        endDate = date
                    }
                }
            }
        }
        return {
            RecurringOptions(
                moneyText.toDouble(),
                descriptionText,
                type,
                date,
                selectedCategories,
                recurringType,
                endDateEnabled,
                endDate
            )
        }
    }

    @Composable
    override fun buildUI() {
        var recurringDialogOpen by remember { recurringDialogState }
        val recurringTransactions by remember { recurringTransactionDao.getAll() }.collectAsState(emptyList())
        var bankCard by remember { bankCardState }

        if (bankCard == null) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("No Account Opened")
            }
            return
        }

        Scaffold(
            floatingActionButton = {
                ExtendedFloatingActionButton(
                    onClick = { recurringDialogOpen = true },
                    icon = {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "Add")
                    },
                    text = {
                        Text("Add Recurring Transaction")
                    }
                )
            },
            topBar = {
                Column(
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 4.dp, top = 16.dp).fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Top
                ) {
                    Text(
                        "Recurring Transactions",
                        style = MaterialTheme.typography.titleLarge,
                        textAlign = TextAlign.Center
                    )
                }
            }
        ) { innerPadding ->
            RecurringDialog()
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(innerPadding).padding(horizontal = 16.dp),
            ) {
                items(recurringTransactions, key = {
                    it.id.toString()
                }) { transaction ->
                    ListItem {
                        RecurringTransactionItem(transaction)
                    }
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }

    override fun initialize() {
    }

    override fun switchTo() {
    }
}