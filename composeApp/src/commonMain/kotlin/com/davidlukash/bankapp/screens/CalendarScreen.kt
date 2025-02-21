package com.davidlukash.bankapp.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.davidlukash.bankapp.*
import com.davidlukash.bankapp.database.RecurringTransaction
import com.davidlukash.bankapp.database.entry.Entry
import com.davidlukash.bankapp.database.entry.EntryType
import com.davidlukash.bankapp.datepicker.DatePickerField
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime


class CalendarScreen() : Screen("CalendarScreen") {
    val clock = Clock.System // Required for getting the current date
    val dataState = mutableStateOf(listOf<Entry>())
    var data by dataState // The data contains the entries
    val currentDateState = mutableStateOf(clock.now().toLocalDateTime(TimeZone.currentSystemDefault()).date)
    var currentDate by currentDateState
    var lastTotal = 0.0
    var thisTotal = 0.0
    val recurringTransactionsState = mutableStateOf(listOf<RecurringTransaction>())
    var recurringTransactions by recurringTransactionsState
    val overrideDialogOpenState = mutableStateOf(false)

    fun calculateTotal() {
        thisTotal = lastTotal
        data.forEach { entry ->
            thisTotal = thisTotal addRound (when (entry.type) {
                EntryType.SPENT -> -1
                EntryType.EARNED -> 1
            } * entry.money)
        }
    }

    fun update(entry: Entry) {
        for (inEntry in data) {
            if (entry.id == inEntry.id) {
                inEntry.money = entry.money
                inEntry.type = entry.type
                inEntry.date = entry.date
                inEntry.description = entry.description
            }
        }
    }

    @OptIn(ExperimentalLayoutApi::class)
    @Composable
    fun FinanceListItem(
        entry: Entry, updateTotal: () -> Unit, canChangeType: Boolean = true,
    ) {
        var data by remember { dataState }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            var moneyText by remember { mutableStateOf(format(entry.money)) }
            var descriptionText by remember { mutableStateOf(entry.description) }
            TextField(
                value = moneyText, onValueChange = { oldInput ->
                    // Allow only valid decimal input
                    val (money, value) = moneyField(oldInput, moneyText)
                    entry.money = money
                    dispatchIO {
                        entryDao.update(entry)
                        update(entry)
                        calculateTotal()
                        moneyText = value
                        updateTotal()
                    }
                }, label = { Text("Money") }, keyboardOptions = KeyboardOptions.Default.copy(
                    keyboardType = KeyboardType.Decimal
                ), leadingIcon = { Text("£") }, singleLine = true
            )

            if (canChangeType) {
                DropdownSelection(
                    "Type", mapOf(
                        "Spent" to EntryType.SPENT, "Earned" to EntryType.EARNED
                    ), entry.type
                ) { option ->
                    entry.type = option
                    dispatchIO {
                        entryDao.update(entry)
                        update(entry)
                        calculateTotal()
                        updateTotal()
                    }
                }

            }
            TextField(value = descriptionText, label = { Text("Description") }, onValueChange = { value ->
                descriptionText = value
                entry.description = value
                update(entry)

                dispatchIO {
                    entryDao.update(entry)
                }
            })

            CategoryDropdown(entry)
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(vertical = 16.dp)
        ) {
            Button(
                onClick = {
                    dispatchIO {
                        dataScan(
                            entries = data.filter { it != entry }.toMutableList()
                        ) {
                            calculateTotal()
                            updateTotal()
                        }
                        entryDao.delete(entry)
                    }
                }) {
                Text("Delete")
            }
        }
    }

    @OptIn(ExperimentalLayoutApi::class)
    @Composable
    fun RecurringTransactionItem(
        transaction: RecurringTransaction,
        hasType: Boolean = true,
    ) {
        var overrideDialogOpen by remember { overrideDialogOpenState }
        Text("Recurring Transaction", textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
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
            if (hasType)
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
                    overrideDialogOpen = true
                }) {
                Text("Override")
            }
        }
    }

    fun formatLastTotal(): String = "Last Total\n${formatMoney(lastTotal)}"
    fun formatTotal(): String = "Total\n${formatMoney(thisTotal)}"

    @OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
    @Composable
    override fun buildUI() {
        val data by remember { dataState }
        var displayTotal by remember { mutableStateOf("") }
        var displayLastTotal by remember { mutableStateOf("") }
        displayLastTotal = formatLastTotal()
        displayTotal = formatTotal()
        val spentLazyState = rememberLazyListState()
        val earnedLazyState = rememberLazyListState()
        val commonLazyState = rememberLazyListState()
        val calculatedLazyState = rememberLazyListState()
        var isLargeScreen by remember { mutableStateOf(true) }
        var bankCard by remember { bankCardState }
        var isVisible by remember { mutableStateOf(true) }
        var recurringTransactions by remember { recurringTransactionsState }
        var currentDate by remember { currentDateState }

        LaunchedEffect(commonLazyState.canScrollBackward, calculatedLazyState.canScrollForward) {
            if (data.isNotEmpty()) calculatedLazyState.scrollToItem(0)
            isVisible = !commonLazyState.canScrollBackward || !calculatedLazyState.canScrollForward
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            isLargeScreen = maxWidth > 850.dp && maxHeight > 700.dp
        }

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


        SubcomposeLayout(modifier = Modifier.fillMaxSize()) { constraints ->
            val measurables = subcompose("measurement") {
                Scaffold(
                    topBar = {
                        Column(
                            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 4.dp, top = 16.dp)
                                .fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Top
                        ) {
                            Text(
                                "Transactions of ${bankCard?.name}",
                                style = MaterialTheme.typography.titleLarge,
                                textAlign = TextAlign.Center
                            )
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        displayLastTotal, textAlign = TextAlign.Center, modifier = Modifier
                                    )
                                }
                                Spacer(modifier = Modifier.fillMaxWidth().weight(1f))
                                Row(
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        displayTotal, textAlign = TextAlign.Center, modifier = Modifier
                                    )
                                }
                            }

                        }
                    }) { innerPadding ->
                    LazyColumn(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp).padding(innerPadding),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        state = calculatedLazyState
                    ) {
                        items(data.size, key = { index ->
                            val entry = data[index]
                            entry.id.toString()
                        }) { index ->
                            var entry: Entry? = data[index]
                            if (entry == null) {
                                return@items
                            }
                            ListItem {
                                FinanceListItem(entry, { displayTotal = formatTotal() })
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }
                }
            }

            if (measurables.isNotEmpty()) {
                val placeables = measurables.mapNotNull {
                    try {
                        it.measure(constraints)
                    } catch (_: IllegalArgumentException) {
                        null
                    }
                }

                val width = placeables.maxOfOrNull { it.width } ?: 0
                val height = placeables.sumOf { it.height }

                layout(width, height) {
                    placeables.forEach { placeable ->
                        placeable.place(0, 0)
                    }
                }
            } else {
                layout(0, 0) {}
            }
        }

        Scaffold(
            floatingActionButton = {
                if (!isLargeScreen) {
                    ExtendedFloatingActionButton(
                        onClick = {
                            val entry = Entry(0.0, "None", EntryType.SPENT, currentDate, bankCard!!.name)
                            dispatchIO {
                                dataScan(entries = (data + entry).toMutableList())
                                entryDao.insert(entry)
                            }
                        },
                        icon = { Icon(Icons.Default.Add, contentDescription = "Add Entry") },
                        text = { Text("Add Entry") })
                }
            },
            topBar = {
                Column(
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 4.dp, top = 16.dp).fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Top
                ) {
                    Text(
                        "Transactions of ${bankCard?.name}",
                        style = MaterialTheme.typography.titleLarge,
                        textAlign = TextAlign.Center
                    )
                    AnimatedVisibility(
                        visible = isVisible or isLargeScreen,
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Spacer(modifier = Modifier.height(8.dp))
                            DatePickerField(currentDate, "Current Date") { date ->
                                currentDate = date
                                dataScan {
                                    displayLastTotal = formatLastTotal()
                                    displayTotal = formatTotal()
                                }
                            }
                        }
                    }
                    if (!isLargeScreen) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    displayLastTotal, textAlign = TextAlign.Center, modifier = Modifier
                                )
                            }
                            Spacer(modifier = Modifier.fillMaxWidth().weight(1f))
                            Row(
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    displayTotal, textAlign = TextAlign.Center, modifier = Modifier
                                )
                            }
                        }
                    }
                }
            },
        ) { innerPadding ->
            if (isLargeScreen) {
                Row(modifier = Modifier.padding(innerPadding).padding(horizontal = 16.dp)) {
                    Text(
                        displayLastTotal, textAlign = TextAlign.Center, modifier = Modifier
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Column(
                        modifier = Modifier.weight(1f).fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            "Spent",
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.headlineSmall,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        LazyColumn(
                            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp).weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            state = spentLazyState
                        ) {
                            items(data.size, key = { index ->
                                val entry = data[index]
                                entry.id.toString()
                            }) { index ->
                                var entry: Entry? = data[index]
                                if (entry == null) {
                                    return@items
                                }
                                if (entry.type == EntryType.SPENT) {
                                    ListItem {
                                        FinanceListItem(entry, { displayTotal = formatTotal() }, false)
                                    }
                                    Spacer(modifier = Modifier.height(16.dp))
                                }
                            }
                            items(recurringTransactions, key = { it.id }) { transaction ->
                                if (transaction.type == EntryType.SPENT) {
                                    ListItem {
                                        RecurringTransactionItem(transaction, hasType = false)
                                    }
                                    Spacer(modifier = Modifier.height(16.dp))
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = {
                            val entry = Entry(0.0, "None", EntryType.SPENT, currentDate, bankCard!!.name)
                            dispatchIO {
                                dataScan(entries = (data + entry).toMutableList())
                                entryDao.insert(entry)
                            }
                        }) {
                            Text("Add Entry")
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    Column(
                        modifier = Modifier.weight(1f).fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            "Earned",
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.headlineSmall,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        LazyColumn(
                            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp).weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            state = earnedLazyState
                        ) {
                            items(data.size, key = { index ->
                                val entry = data[index]
                                entry.id.toString()
                            }) { index ->
                                var entry: Entry? = data[index]
                                if (entry == null) {
                                    return@items
                                }
                                if (entry.type == EntryType.EARNED) {
                                    ListItem {
                                        FinanceListItem(entry, { displayTotal = formatTotal() }, false)
                                    }
                                    Spacer(modifier = Modifier.height(16.dp))
                                }
                            }
                            items(recurringTransactions, key = { it.id }) { transaction ->
                                if (transaction.type == EntryType.EARNED) {
                                    ListItem {
                                        RecurringTransactionItem(transaction, hasType = false)
                                    }
                                    Spacer(modifier = Modifier.height(16.dp))
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = {
                            val entry = Entry(0.0, "None", EntryType.EARNED, currentDate, bankCard!!.name)
                            dispatchIO {
                                dataScan(entries = (data + entry).toMutableList())
                                entryDao.insert(entry)
                            }
                        }) {
                            Text("Add Entry")
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        displayTotal, textAlign = TextAlign.Center, modifier = Modifier
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp).padding(innerPadding),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    state = commonLazyState
                ) {
                    items(data, key = { it.id }) { entry ->
                        ListItem {
                            FinanceListItem(entry, { displayTotal = formatTotal() })
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                    items(recurringTransactions, key = { it.id }) { transaction ->
                        ListItem {
                            RecurringTransactionItem(transaction)
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
        }
    }

    fun dataScan(
        entriesFunc: suspend () -> List<Entry> = {
            entryDao.getByCardNameAndDate(currentBankCard!!.name, currentDate)
        },
        after: suspend () -> Unit = {},
    ) {
        if (currentBankCard == null) {
            return
        }
        dispatchIO {
            val entries = entriesFunc.invoke()
            data = entries.toList()
            recurringTransactions = listOf()
            val allRecurringTransactions = recurringTransactionDao.getByCardName(currentBankCard!!.name)
            val overridesMap = recurringOverrideDao.getByCard(currentBankCard!!.name).groupBy { it.transaction_uuid }
            lastTotal = 0.0
            entryDao.getBeforeDateByCardName(currentBankCard!!.name, currentDate).forEach { entry ->
                lastTotal = lastTotal addRound (when (entry.type) {
                    EntryType.SPENT -> -1
                    EntryType.EARNED -> 1
                } * entry.money)
            }
            allRecurringTransactions.forEach { transaction ->
                if (currentDate >= transaction.date) {
                    val endDate = if (transaction.end_date_enabled) transaction.end_date else currentDate
                    val dates = RecurringType.generateRecurringDates(
                        transaction.recurring_type, transaction.date,
                        minOf(endDate, currentDate)
                    )
                    val overrides = (overridesMap[transaction.id] ?: emptyList()).filter {
                        it.date <= currentDate
                    }
                    val mappedOverrides = overrides.map {
                        it.date
                    }
                    val filteredDates = dates.filter { !mappedOverrides.contains(it) }
                    lastTotal = lastTotal addRound (when (transaction.type) {
                        EntryType.SPENT -> -1
                        EntryType.EARNED -> 1
                    } * transaction.money * filteredDates.size)
                    var currentDateHasOverride = false
                    overrides.forEach { override ->
                        if (override.date == currentDate) currentDateHasOverride = true
                        override.new_date?.takeIf { it > currentDate }?.let {
                            return@forEach
                        }
                        if (override.enabled == false) return@forEach

                        val money = override.money ?: transaction.money

                        lastTotal = lastTotal addRound (when (transaction.type) {
                            EntryType.SPENT -> -1
                            EntryType.EARNED -> 1
                        } * money)

                        if (override.new_date == currentDate) {
                            recurringTransactions += transaction.copy(
                                money = money,
                            )
                            currentDateHasOverride = true
                        }
                    }
                    if (!currentDateHasOverride) {
                        if (transaction.end_date_enabled && transaction.end_date < currentDate) {
                            return@forEach
                        }
                        if (RecurringType.isMatchingRecurringType(
                                transaction.recurring_type,
                                transaction.date,
                                currentDate
                            )
                        ) {
                            recurringTransactions += transaction
                        }
                    }
                }
            }
            calculateTotal()
            recurringTransactions.forEach { transaction ->
                lastTotal = lastTotal addRound (when (transaction.type) {
                    EntryType.SPENT -> 1
                    EntryType.EARNED -> -1
                } * transaction.money)
            }
            after()
        }
    }

    fun dataScan(
        entries: List<Entry>,
        after: suspend () -> Unit = {},
    ) {
        dataScan(entriesFunc = { entries }, after = after)
    }

    override fun initialize() {
        dataScan()
    }

    override fun switchTo() = dataScan()

}