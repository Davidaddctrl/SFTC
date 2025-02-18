package com.davidlukash.bankapp.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.davidlukash.bankapp.*
import com.davidlukash.bankapp.database.Category
import com.davidlukash.bankapp.datepicker.DatePicker
import com.davidlukash.bankapp.entry.Entry
import com.davidlukash.bankapp.entry.EntryType
import com.davidlukash.bankapp.order.OrderOption
import com.davidlukash.bankapp.order.SortOption
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.format
import kotlinx.datetime.toLocalDateTime
import kotlin.math.pow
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
    val categoryOptionsState = mutableStateOf(mutableSetOf<Category>())
    var categoryOptions by categoryOptionsState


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
                CheckboxDropdown(entry) {
                    dataScan(data.toMutableList())
                }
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
                        SortOption.CATEGORY to "Category",
                        SortOption.DATE to "Date"
                    )

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth().weight(1f)
                    ) {
                        DropdownSelection(
                            "Sort By", sortMap.values.toList(), sortMap[sortOption]!!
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
                            "Order By", orderMap.values.toList(), orderMap[orderOption]!!
                        ) { option ->
                            this@TransactionsScreen.orderOption = OrderOption.valueOf(option.uppercase())
                            dataScan(entries = data.toMutableList())
                        }
                    }
                }
            }
        }
    }

    @OptIn(ExperimentalLayoutApi::class)
    @Composable
    fun SearchMenu() {
        var searchOptions by remember { searchOptionsState }
        var categoryOptions by remember { categoryOptionsState }
        val options = listOf(
            SearchOption.DESCRIPTION to "Description",
            SearchOption.DATE to "Date",
            SearchOption.MONEY to "Money",
            SearchOption.TYPE to "Type",
        )

        FlowRow(
            verticalArrangement = Arrangement.spacedBy(8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            options.forEach { (option, label) ->
                var selected by remember { mutableStateOf(searchOptions.contains(option)) }

                FilterChip(selected = selected, leadingIcon = {
                    if (selected) Icon(
                        Icons.Default.Check, contentDescription = null
                    )
                }, onClick = {
                    selected = !selected
                    if (selected) {
                        searchOptions.add(option)
                    } else {
                        searchOptions.remove(option)
                    }
                    dataScan(data.toMutableList())
                }, label = { Text(label) })
            }
            Spacer(modifier = Modifier.weight(1f))
            val categories by db.categoryDao().getAllCategories().collectAsState(initial = emptyList())
            categories.forEach { category ->
                var selected by remember { mutableStateOf(categoryOptions.contains(category)) }

                FilterChip(selected = selected, onClick = {
                    selected = !selected
                    if (selected) {
                        categoryOptions.add(category)
                    } else {
                        categoryOptions.remove(category)
                    }
                    dataScan(data.toMutableList())
                }, label = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(category.name)
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            modifier = Modifier.size(16.dp),
                            color = category.color,
                            shape = RoundedCornerShape(4.dp)
                        ) {}
                    }
                })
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
        val lazyState = rememberLazyListState()
        var isVisible by remember { mutableStateOf(true) }
        val calculatedLazyState = rememberLazyListState()
        var bankCard by remember { bankCardState }
        val coroutineScope = rememberCoroutineScope()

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

        LaunchedEffect(lazyState.canScrollBackward, calculatedLazyState.canScrollForward) {
            if (filteredData.isNotEmpty()) calculatedLazyState.scrollToItem(0)
            isVisible = !lazyState.canScrollBackward || !calculatedLazyState.canScrollForward
        }

        SubcomposeLayout(modifier = Modifier.fillMaxSize()) { constraints ->
            val measurables = subcompose("measurement") {
                var topBarHeight by remember { mutableStateOf(0) }

                Scaffold(topBar = {
                    Column(
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 4.dp, top = 16.dp)
                            .fillMaxWidth().onSizeChanged { size ->
                                topBarHeight = size.height
                            }, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Top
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
                                filteredData[index].id.toString()
                            }) { index ->
                                val entry = filteredData[index]
                                ListItem {
                                    FinanceListItem(entry, calculatedLazyState)
                                }
                                Spacer(modifier = Modifier.height(16.dp))
                            }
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
                            label = { Text("Search") },
                            shape = CircleShape,
                            colors = TextFieldDefaults.colors().copy(
                                errorIndicatorColor = Color.Transparent,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                                disabledIndicatorColor = Color.Transparent,
                            ),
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
                                Text("Filter Menu")
                            }
                            if (searchExpanded) {
                                SearchMenu()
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
                    horizontalAlignment = Alignment.CenterHorizontally, state = lazyState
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
                        visible = !isVisible, enter = slideInVertically(), exit = slideOutVertically()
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
        },
        after: suspend () -> Unit = {},
    ) {
        if (currentBankCard == null) {
            return
        }
        dispatchIO {
            val queries = query.split(" ").filter { it.isNotEmpty() }

            var entries = entriesFunc.invoke()
            data = entries.toList()

            if (queries.isNotEmpty()) {
                entries = entries.filter { entry ->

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

                    queries.forEach { query ->
                        optionMap.forEach { (option, text) ->
                            if (searchOptions.contains(option)) {
                                val match = text.contains(Regex("(?i)${Regex.escape(query)}"))
                                if (match) return@filter true
                            }
                        }
                    }

                    false
                }.toMutableList()
            }

            if (categoryOptions.isNotEmpty()) {
                entries = entries.filter { entry ->
                    val selectedCategories = db.selectedCategoryDao().getByEntryUuidAsList(entry.id).map { it.name }
                    val categories =
                        db.categoryDao().getAllCategoriesAsList().filter { selectedCategories.contains(it.name) }
                            .toSet()


                    val intersection = categories.intersect(categoryOptions)

                    intersection == categoryOptions
                }.toMutableList()
            }

            val allCategories = db.categoryDao().getAllCategoriesAsList()
            val allSelectedCategories = db.selectedCategoryDao().getSelectedCategories()

            val categoryNumberMap: MutableMap<String, Int> = mutableMapOf()

            allCategories.forEachIndexed { index, category ->
                categoryNumberMap[category.name] = 2f.pow(index.toFloat()).toInt()
            }

            fun findCategories(entry: Entry): List<Category> {
                val categories = allSelectedCategories.filter { it.entryUuid == entry.id }.mapNotNull { selectedCategory ->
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