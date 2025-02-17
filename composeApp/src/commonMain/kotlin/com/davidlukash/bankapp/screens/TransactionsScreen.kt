package com.davidlukash.bankapp.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.davidlukash.bankapp.*
import com.davidlukash.bankapp.datepicker.DatePicker
import com.davidlukash.bankapp.entry.Entry
import com.davidlukash.bankapp.entry.EntryType
import com.davidlukash.bankapp.order.OrderOption
import com.davidlukash.bankapp.order.SortOption
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.format
import kotlinx.datetime.toLocalDateTime
import kotlin.uuid.ExperimentalUuidApi

class TransactionsScreen() : Screen("TransactionsScreen") {
    val dataState = mutableStateOf(listOf<Entry>())
    var data by dataState
    val filteredDataState = mutableStateOf(listOf<Entry>())
    var filteredData by filteredDataState
    var sortOption = SortOption.NONE
    var orderOption = OrderOption.ASCENDING
    val queryState = mutableStateOf("")
    var query by queryState
    val searchOptionsState = mutableStateOf(mutableSetOf<SearchOption>())
    var searchOptions by searchOptionsState


    @OptIn(ExperimentalUuidApi::class)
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
    fun FinanceListItem(entry: Entry, lazyState: LazyListState) {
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
                        moneyText = value
                    }
                }, label = { Text("Money") }, keyboardOptions = KeyboardOptions.Default.copy(
                    keyboardType = KeyboardType.Decimal
                ), leadingIcon = { Text("£") }, singleLine = true
                )
            }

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
                DatePicker(
                    entry.date, "Date", { date ->
                        entry.date = date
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
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = {
                    dispatchIO {
                        dataScan(entries = data.filter { it != entry }.toMutableList())
                        db.entryDao().deleteEntry(entry)
                    }
                }) {
                Text("Delete")
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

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
                        SortOption.DATE to "Date"
                    )

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth().weight(1f)
                    ) {
                        DropdownSelection(
                            "Sort By", listOf("None", "Money", "Description", "Type", "Date"), sortMap[sortOption]!!
                        ) { option ->
                            this@TransactionsScreen.sortOption = SortOption.valueOf(option.uppercase())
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
                            "Order By", listOf("Ascending", "Descending"), orderMap[orderOption]!!
                        ) { option ->
                            this@TransactionsScreen.orderOption = OrderOption.valueOf(option.uppercase())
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
        var sortExpanded by remember { mutableStateOf(false) }
        var searchExpanded by remember { mutableStateOf(false) }
        var data by remember { dataState }
        var filteredData by remember { filteredDataState }
        var searchOptions by remember { searchOptionsState }
        val lazyState = rememberLazyListState()
        var isVisible by remember { mutableStateOf(true) }
        val calculatedLazyState = rememberLazyListState()
        var bankCard by remember { bankCardState }
        val coroutineScope = rememberCoroutineScope()

        LaunchedEffect(lazyState.canScrollBackward, calculatedLazyState.canScrollForward) {
            isVisible = !lazyState.canScrollBackward || !calculatedLazyState.canScrollForward

        }


        SubcomposeLayout(modifier = Modifier.fillMaxSize()) { constraints ->
            val measurables = subcompose("measurement") {
                Scaffold(topBar = {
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
                    }
                }) { innerPadding ->
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth().padding(innerPadding).padding(start = 16.dp, end = 16.dp)
                    ) {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            state = calculatedLazyState
                        ) {
                            items(filteredData.size, key = { index ->
                                val entry = filteredData[index]
                                entry.id.toString()
                            }) { index ->
                                var entry: Entry? = filteredData[index]
                                if (entry == null) {
                                    return@items
                                }
                                ListItem {
                                    FinanceListItem(entry, calculatedLazyState)
                                }
                                Spacer(modifier = Modifier.height(16.dp))
                            }
                        }
                    }
                }
            }

            val placeables = measurables.map { it.measure(constraints) }

            val width = placeables.maxOfOrNull { it.width } ?: 0
            val height = placeables.sumOf { it.height }

            layout(width, height) {
                // Do not place anything
            }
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
        Scaffold(floatingActionButton = {
            ExtendedFloatingActionButton(onClick = {
                val entry = Entry(
                    0.0,
                    "None",
                    EntryType.SPENT,
                    Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date,
                    bankCard!!.name
                )
                dispatchIO {
                    dataScan(entries = (data + entry).toMutableList())
                    db.entryDao().insertEntry(entry)
                }
            }, text = { Text("Add Entry") }, icon = { Icon(Icons.Default.Add, contentDescription = "Add Entry") })
        }, topBar = {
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
                    visible = isVisible,
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Spacer(modifier = Modifier.height(8.dp))

                        var query by remember { queryState }
                        TextField(
                            value = query,
                            onValueChange = {
                                query = it
                                dataScan(entries = data.toMutableList())
                            },
                            singleLine = true,
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Search, contentDescription = null
                                )

                            },
                            label = { Text("Query") },
                        )
                        Column(
                            modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.Start
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = {
                                    sortExpanded = !sortExpanded
                                }) {
                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = sortExpanded)
                                }
                                Text("Sort Menu")
                            }
                            if (sortExpanded) {
                                SortMenu()
                            }
                        }

                        Column(
                            modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.Start
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = {
                                    searchExpanded = !searchExpanded
                                }) {
                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = searchExpanded)
                                }
                                Text("Search Options Menu")
                            }
                            if (searchExpanded) {
                                FlowRow(
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f).fillMaxWidth()
                                    ) {
                                        var checked by remember { mutableStateOf(searchOptions.contains(SearchOption.DESCRIPTION)) }
                                        checked = searchOptions.contains(SearchOption.DESCRIPTION)
                                        Checkbox(checked = checked, onCheckedChange = {
                                            checked = it
                                            if (checked) {
                                                searchOptions.add(SearchOption.DESCRIPTION)
                                            } else {
                                                searchOptions.remove(SearchOption.DESCRIPTION)
                                            }
                                            dataScan(entries = data.toMutableList())
                                        })
                                        Text("Description", softWrap = false)
                                    }

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f).fillMaxWidth()
                                    ) {
                                        var checked by remember { mutableStateOf(searchOptions.contains(SearchOption.DATE)) }
                                        checked = searchOptions.contains(SearchOption.DATE)
                                        Checkbox(checked = checked, onCheckedChange = {
                                            checked = it
                                            if (checked) {
                                                searchOptions.add(SearchOption.DATE)
                                            } else {
                                                searchOptions.remove(SearchOption.DATE)
                                            }
                                            dataScan(entries = data.toMutableList())
                                        })
                                        Text("Date", softWrap = false)
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f).fillMaxWidth()
                                    ) {
                                        var checked by remember { mutableStateOf(searchOptions.contains(SearchOption.MONEY)) }
                                        checked = searchOptions.contains(SearchOption.MONEY)
                                        Checkbox(checked = checked, onCheckedChange = {
                                            checked = it
                                            if (checked) {
                                                searchOptions.add(SearchOption.MONEY)
                                            } else {
                                                searchOptions.remove(SearchOption.MONEY)
                                            }
                                            dataScan(entries = data.toMutableList())
                                        })
                                        Text("Money", softWrap = false)
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f).fillMaxWidth()
                                    ) {
                                        var checked by remember { mutableStateOf(searchOptions.contains(SearchOption.TYPE)) }
                                        checked = searchOptions.contains(SearchOption.TYPE)
                                        Checkbox(checked = checked, onCheckedChange = {
                                            checked = it
                                            if (checked) {
                                                searchOptions.add(SearchOption.TYPE)
                                            } else {
                                                searchOptions.remove(SearchOption.TYPE)
                                            }
                                            dataScan(entries = data.toMutableList())
                                        })
                                        Text("Type", softWrap = false)
                                    }
                                }
                            }
                        }
                    }
                }

            }
        }) { innerPadding ->
            Box(
                contentAlignment = Alignment.TopCenter,
                modifier = Modifier.fillMaxWidth().padding(innerPadding).padding(start = 16.dp, end = 16.dp)
            ) {
                LazyColumn(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    state = lazyState
                ) {
                    items(filteredData.size, key = { index ->
                        val entry = filteredData[index]
                        entry.id.toString()
                    }) { index ->
                        var entry: Entry? = filteredData[index]
                        if (entry == null) {
                            return@items
                        }
                        ListItem {
                            FinanceListItem(entry, lazyState)
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
                Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                    AnimatedVisibility(
                        visible = !isVisible,
                        enter = slideInVertically(),
                        exit = slideOutVertically()
                    ) {
                        FloatingActionButton(onClick = {
                            coroutineScope.launch {
                                lazyState.animateScrollToItem(0)
                            }
                        }, shape = CircleShape) {
                            Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Scroll Up")
                        }
                    }
                }
            }
        }

    }

    fun dataScan(
        entriesFunc: suspend () -> MutableList<Entry> = {
            db.entryDao().getEntriesByCard(currentBankCard!!.name).toMutableList()
        }, after: suspend () -> Unit = {}
    ) {
        if (currentBankCard == null) {
            return
        }
        dispatchIO {
            val queries = query.split(" ").filter { it.isNotEmpty() }

            val entries = entriesFunc.invoke()
            data = entries.toList()

            if (queries.isNotEmpty()) {
                val newEntries = entries.filter { entry ->

                    val description = entry.description
                    val date = entry.date.format(dateFormat)
                    val money = entry.money.toString()
                    val type = entry.type.toString()

                    val optionMap = mapOf<SearchOption, String>(
                        SearchOption.DESCRIPTION to description,
                        SearchOption.MONEY to money,
                        SearchOption.DATE to date,
                        SearchOption.TYPE to type
                    )

                    var match = false

                    queries.forEach { query ->
                        optionMap.forEach { (option, text) ->
                            if (searchOptions.contains(option)) {
                                match = match or text.contains(Regex("(?i)${Regex.escape(query)}"))
                            }
                        }
                    }

                    match
                }

                entries.clear()
                entries.addAll(newEntries)
            }

            when (orderOption) {
                OrderOption.ASCENDING -> {
                    when (sortOption) {
                        SortOption.NONE -> entries
                        SortOption.MONEY -> entries.sortBy { it.money }
                        SortOption.DESCRIPTION -> entries.sortBy { it.description }
                        SortOption.TYPE -> entries.sortBy { it.type }
                        SortOption.DATE -> entries.sortBy { it.date }
                    }
                }

                OrderOption.DESCENDING -> {
                    when (sortOption) {
                        SortOption.NONE -> entries
                        SortOption.MONEY -> entries.sortByDescending { it.money }
                        SortOption.DESCRIPTION -> entries.sortByDescending { it.description }
                        SortOption.TYPE -> entries.sortByDescending { it.type }
                        SortOption.DATE -> entries.sortByDescending { it.date }
                    }
                }
            }
            filteredData = entries.toList()
            after()
        }
    }

    fun dataScan(entries: MutableList<Entry>, after: suspend () -> Unit = {}) {
        dataScan(entriesFunc = { entries }, after = after)
    }

    override fun initialize() {
        dataScan()
    }

    override fun switchTo() = dataScan()

}