package com.davidlukash.bankapp.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.davidlukash.bankapp.*
import com.davidlukash.bankapp.database.Category
import com.davidlukash.bankapp.database.SelectedCategory
import com.davidlukash.bankapp.datepicker.DatePicker
import com.davidlukash.bankapp.entry.Entry
import com.davidlukash.bankapp.entry.EntryType
import com.davidlukash.bankapp.order.OrderOption
import com.davidlukash.bankapp.order.SortOption
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.math.pow
import kotlin.uuid.ExperimentalUuidApi


class CalendarScreen() : Screen("CalendarScreen") {
    val clock = Clock.System // Required for getting the current date
    val dataState = mutableStateOf(listOf<Entry>())
    var data by dataState // The data contains the entries
    var currentDate: LocalDate = clock.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
    var lastTotal = 0.0
    var thisTotal = 0.0
    var sortOption = SortOption.NONE
    var orderOption = OrderOption.ASCENDING

    enum class AfterPosition {
        AFTER_ORDER, AFTER_TOTAL_CALC;

        companion object {
            val DEFAULT = AFTER_ORDER
        }
    }

    fun calculateTotal() {
        thisTotal = lastTotal
        data.forEach { entry ->
            thisTotal = (thisTotal * 100 + (when (entry.type) {
                EntryType.SPENT -> -1
                EntryType.EARNED -> 1
            } * entry.money) * 100).toDouble() / 100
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
        entry: Entry, updateTotal: () -> Unit, lazyState: LazyListState, canChangeType: Boolean = true
    ) {
        var data by remember { dataState }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            var moneyText by remember { mutableStateOf(format(entry.money)) }
            var descriptionText by remember { mutableStateOf(entry.description) }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth().weight(1f)
            ) {
                TextField(
                    value = moneyText, onValueChange = { oldInput ->
                        // Allow only valid decimal input
                        val (money, value) = moneyField(oldInput, moneyText)
                        entry.money = money
                        dispatchIO {
                            dataScan(entries = data.toMutableList()) {
                                withContext(Dispatchers.Main) {
                                    try {
                                        lazyState.scrollToItem(data.indexOf(entry))
                                    } catch (e: IllegalArgumentException) {
                                        e.printStackTrace()
                                    }
                                }
                            }
                            db.entryDao().updateEntry(entry)
                            update(entry)
                            calculateTotal()
                            moneyText = value
                            updateTotal()
                        }
                    }, label = { Text("Money") }, keyboardOptions = KeyboardOptions.Default.copy(
                        keyboardType = KeyboardType.Decimal
                    ), leadingIcon = { Text("£") }, singleLine = true
                )
            }

            if (canChangeType) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth().weight(1f)
                ) {
                    DropdownSelection("Type", listOf("SPENT", "EARNED"), entry.type.toString()) { option ->
                        entry.type = EntryType.valueOf(option)
                        dispatchIO {
                            dataScan(entries = data.toMutableList()) {
                                withContext(Dispatchers.Main) {
                                    try {
                                        lazyState.scrollToItem(data.indexOf(entry))
                                    } catch (e: IllegalArgumentException) {
                                        e.printStackTrace()
                                    }
                                }

                            }
                            db.entryDao().updateEntry(entry)
                            update(entry)
                            calculateTotal()
                            updateTotal()
                        }
                    }
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth().weight(1f)
            ) {
                TextField(value = descriptionText, label = { Text("Description") }, onValueChange = { value ->
                    descriptionText = value
                    entry.description = value
                    update(entry)

                    dispatchIO {
                        dataScan(entries = data.toMutableList()) {
                            withContext(Dispatchers.Main) {
                                try {
                                    lazyState.scrollToItem(data.indexOf(entry))
                                } catch (e: IllegalArgumentException) {
                                    e.printStackTrace()
                                }
                            }
                        }
                        db.entryDao().updateEntry(entry)
                    }
                })
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth().weight(1f)
            ) {
                CheckboxDropdown(entry) {
                    dataScan(data.toMutableList())
                }
            }
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = {
                    dispatchIO {
                        dataScan(
                            entries = data.filter { it != entry }.toMutableList(),
                            afterPosition = AfterPosition.AFTER_TOTAL_CALC
                        ) {
                            calculateTotal()
                            updateTotal()
                        }
                        db.entryDao().deleteEntry(entry)
                    }
                }) {
                Text("Delete")
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    fun formatLastTotal(): String = "Last Total\n${formatMoney(lastTotal)}"
    fun formatTotal(): String = "Total\n${formatMoney(thisTotal)}"

    @OptIn(ExperimentalLayoutApi::class)
    @Composable
    fun SortMenu() {
        LazyColumn(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
            item {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    val sortMap = mapOf<SortOption, String>(
                        SortOption.NONE to "None",
                        SortOption.MONEY to "Money",
                        SortOption.DESCRIPTION to "Description",
                        SortOption.TYPE to "Type",
                        SortOption.CATEGORY to "Category"
                    )

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth().weight(1f)
                    ) {
                        DropdownSelection(
                            "Sort By", sortMap.values.toList(), sortMap[sortOption]!!
                        ) { option ->
                            this@CalendarScreen.sortOption = SortOption.valueOf(option.uppercase())
                            dataScan(entries = data.toMutableList())
                        }
                    }

                    val orderMap = mapOf<OrderOption, String>(
                        OrderOption.ASCENDING to "Ascending",
                        OrderOption.DESCENDING to "Descending",
                    )

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth().weight(1f)
                    ) {
                        DropdownSelection(
                            "Order By", orderMap.values.toList(), orderMap[orderOption]!!
                        ) { option ->
                            this@CalendarScreen.orderOption = OrderOption.valueOf(option.uppercase())
                            dataScan(entries = data.toMutableList())
                        }
                    }
                }
            }
        }
    }

    @OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class, ExperimentalUuidApi::class)
    @Composable
    override fun buildUI() {
        val data by remember { dataState }
        var displayTotal by remember { mutableStateOf("") }
        var displayLastTotal by remember { mutableStateOf("") }
        displayLastTotal = formatLastTotal()
        displayTotal = formatTotal()
        var expanded by remember { mutableStateOf(false) }
        val spentLazyState = rememberLazyListState()
        val earnedLazyState = rememberLazyListState()
        val commonLazyState = rememberLazyListState()
        val calculatedLazyState = rememberLazyListState()
        var isLargeScreen by remember { mutableStateOf(true) }
        var bankCard by remember { bankCardState }
        var isVisible by remember { mutableStateOf(true) }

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
                                style = MaterialTheme.typography.titleMedium,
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
                                FinanceListItem(entry, { displayTotal = formatTotal() }, calculatedLazyState)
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
                    } catch (e: IllegalArgumentException) {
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
                                db.entryDao().insertEntry(entry)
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
                        style = MaterialTheme.typography.titleMedium,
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
                            DatePicker(currentDate, "Current Date", onDateSelected = { date ->
                                currentDate = date
                                dataScan(afterPosition = AfterPosition.AFTER_TOTAL_CALC) {
                                    displayLastTotal = formatLastTotal()
                                    displayTotal = formatTotal()
                                }
                            })
                            Column(
                                modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.Start
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(onClick = {
                                        expanded = !expanded
                                    }) {
                                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                                    }
                                    Text("Sort Menu")
                                }
                                if (expanded) {
                                    SortMenu()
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
                                        FinanceListItem(entry, { displayTotal = formatTotal() }, spentLazyState, false)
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
                                db.entryDao().insertEntry(entry)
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
                                        FinanceListItem(entry, { displayTotal = formatTotal() }, earnedLazyState, false)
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
                                db.entryDao().insertEntry(entry)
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
                    items(data.size, key = { index ->
                        val entry = data[index]
                        entry.id.toString()
                    }) { index ->
                        var entry: Entry? = data[index]
                        if (entry == null) {
                            return@items
                        }
                        ListItem {
                            FinanceListItem(entry, { displayTotal = formatTotal() }, commonLazyState)
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
        }
    }

    fun dataScan(
        entriesFunc: suspend () -> MutableList<Entry> = {
            db.entryDao().getEntriesByCardAndDate(currentBankCard!!.name, currentDate).toMutableList()
        }, afterPosition: AfterPosition = AfterPosition.DEFAULT, after: suspend () -> Unit = {}
    ) {
        if (currentBankCard == null) {
            return
        }
        dispatchIO {
            val entries = entriesFunc.invoke()
            val allCategories = db.categoryDao().getAllCategoriesAsList()
            val allSelectedCategories = db.selectedCategoryDao().getSelectedCategories()

            val categoryNumberMap: MutableMap<String, Int> = mutableMapOf()

            allCategories.forEachIndexed { index, category ->
                categoryNumberMap[category.name] = 2f.pow(index.toFloat()).toInt()
            }

            fun findCategories(entry: Entry): List<Category> {
                val categories = allSelectedCategories
                    .filter { it.entryUuid == entry.id }
                    .mapNotNull { selectedCategory ->
                        allCategories.find { it.name == selectedCategory.name }
                    }
                return categories
            }

            when (orderOption) {
                OrderOption.ASCENDING -> {
                    when (sortOption) {
                        SortOption.NONE -> entries
                        SortOption.MONEY -> entries.sortBy { it.money }
                        SortOption.DESCRIPTION -> entries.sortBy { it.description }
                        SortOption.TYPE -> entries.sortBy { it.type }
                        SortOption.DATE -> entries.sortBy { it.date }
                        SortOption.CATEGORY -> entries.sortBy {
                            val categories = findCategories(it)
                            var number = 0

                            categories.forEach {
                                number += categoryNumberMap[it.name] ?: 0
                            }

                            number
                        }
                    }
                }

                OrderOption.DESCENDING -> {
                    when (sortOption) {
                        SortOption.NONE -> entries
                        SortOption.MONEY -> entries.sortByDescending { it.money }
                        SortOption.DESCRIPTION -> entries.sortByDescending { it.description }
                        SortOption.TYPE -> entries.sortByDescending { it.type }
                        SortOption.DATE -> entries.sortByDescending { it.date }
                        SortOption.CATEGORY -> entries.sortByDescending {
                            val categories = findCategories(it)
                            var number = 0

                            categories.forEach {
                                number += categoryNumberMap[it.name] ?: 0
                            }

                            number
                        }
                    }
                }
            }
            data = entries.toList()
            if (afterPosition == AfterPosition.AFTER_ORDER) after()
            lastTotal = 0.0
            db.entryDao().getEntriesBeforeDate(currentBankCard!!.name, currentDate).forEach { entry ->
                lastTotal = (lastTotal * 100 + (when (entry.type) {
                    EntryType.SPENT -> -1
                    EntryType.EARNED -> 1
                } * entry.money) * 100).toDouble() / 100
            }
            calculateTotal()
            if (afterPosition == AfterPosition.AFTER_TOTAL_CALC) after()
//            categories = db.categoryDao().getAllCategories()
//            selectedCategories = data.flatMap {
//                db.selectedCategoryDao().getByEntryUuid(it.id)
//            }
        }
    }

    fun dataScan(
        entries: MutableList<Entry>,
        afterPosition: AfterPosition = AfterPosition.DEFAULT,
        after: suspend () -> Unit = {}
    ) {
        dataScan(entriesFunc = { entries }, afterPosition = afterPosition, after = after)
    }

    override fun initialize() {
        dataScan()
    }

    override fun switchTo() = dataScan()

}