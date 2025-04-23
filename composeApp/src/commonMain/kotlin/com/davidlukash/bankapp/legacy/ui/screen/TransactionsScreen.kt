package com.davidlukash.bankapp.legacy.ui.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import bankappcompose.composeapp.generated.resources.Res
import bankappcompose.composeapp.generated.resources.tune
import com.davidlukash.bankapp.legacy.ui.category.RawCategoryDropdown
import com.davidlukash.bankapp.migrated.database.entities.Category
import com.davidlukash.bankapp.migrated.database.entities.SelectedCategory
import com.davidlukash.bankapp.migrated.database.TransactionType
import com.davidlukash.bankapp.migrated.database.entities.Transaction
import com.davidlukash.bankapp.legacy.ui.input.datepicker.DatePickerField
import com.davidlukash.bankapp.legacy.ui.item.ListItem
import com.davidlukash.bankapp.legacy.ui.order.OrderOption
import com.davidlukash.bankapp.legacy.ui.order.SortOption
import com.davidlukash.bankapp.legacy.ui.input.DropdownSelection
import com.davidlukash.bankapp.legacy.ui.item.ItemPair
import com.davidlukash.bankapp.legacy.ui.item.TransactionItem
import com.davidlukash.bankapp.legacy.ui.accountState
import com.davidlukash.bankapp.legacy.categoryDao
import com.davidlukash.bankapp.legacy.dateFormat
import com.davidlukash.bankapp.legacy.dispatchIO
import com.davidlukash.bankapp.format
import com.davidlukash.bankapp.legacy.selectedCategoryDao
import com.davidlukash.bankapp.legacy.transactionDao
import com.davidlukash.bankapp.legacy.ui.input.moneyField
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.vectorResource
import java.util.*
import kotlin.collections.find
import kotlin.collections.forEach
import kotlin.collections.plus
import kotlin.collections.plusAssign
import kotlin.math.pow

object TransactionsScreen : Screen("TransactionsScreen") {
    val dataState = mutableStateOf(listOf<Transaction>())
    var data by dataState
    val filteredDataState = mutableStateOf(listOf<Transaction>())
    var filteredData by filteredDataState
    val sortOptionState = mutableStateOf(SortOption.NONE)
    var sortOption by sortOptionState
    val orderOptionState = mutableStateOf(OrderOption.ASCENDING)
    var orderOption by orderOptionState
    val queryState = mutableStateOf("")
    var query by queryState
    val categoryOptionsState = mutableStateOf(setOf<Category>())
    var categoryOptions by categoryOptionsState


    @OptIn(ExperimentalLayoutApi::class)
    @Composable
    fun FinanceListItem(transaction: Transaction) {
        val categories by remember { categoryDao.getAll() }.collectAsState(initial = emptyList())
        val selectedCategories by remember {
            selectedCategoryDao
                .getByTransactionUUID(transaction.id)
        }
            .collectAsState(
                initial = emptyList()
            )
        val coroutineScope = rememberCoroutineScope()
        val items: MutableList<ItemPair> = selectedCategories.map { category ->
            val pair: ItemPair = Pair(
                {
                    Surface(
                        modifier = Modifier.size(12.dp),
                        color = categories.find { it.name == category.name }?.color ?: Color.White,
                        shape = RoundedCornerShape(3.dp)
                    ) {}
                },
                {
                    Text(
                        category.name,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Normal
                        ),
                        modifier = Modifier,
                    )
                }
            )
            pair
        }.toMutableList()

        items += Pair(
            null,
            {
                Text(
                    "Date ${dateFormat.format(transaction.date)}",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Normal
                    )
                )
            }
        )

        TransactionItem(
            transaction.description,
            transaction.money,
            transaction.type,
            itemsList = items,
            hasDelete = true,
            onDelete = {
                LocalAlertManager.openConfirmDismissDialog(
                    "Are you sure?",
                    "Are you sure you want to delete this transaction?",
                ) {
                    Button(
                        onClick = {
                            close()
                            dispatchIO {
                                dataScan(
                                    entries = data.filter { it != transaction }.toMutableList()
                                )
                                transactionDao.delete(transaction)
                            }
                        }
                    ) {
                        Text("Delete")
                    }
                }
            },
            onEdit = {
                coroutineScope.launch {
                    openEntrySheet(
                        transaction,
                    )
                }
            },
        )
    }

    @OptIn(ExperimentalLayoutApi::class)
    @Composable
    fun SortMenu(sortOptionState: MutableState<SortOption>, orderOptionState: MutableState<OrderOption>) {
        var sortOption by remember { sortOptionState }
        var orderOption by remember { orderOptionState }
        DropdownSelection(
            "Sort By", mapOf(
                "None" to SortOption.NONE,
                "Money" to SortOption.MONEY,
                "Description" to SortOption.DESCRIPTION,
                "Date" to SortOption.DATE,
                "Type" to SortOption.TYPE,
                "Category" to SortOption.CATEGORY
            ), sortOption
        ) { option ->
            sortOption = option
        }


        DropdownSelection(
            "Order By", mapOf(
                "Ascending" to OrderOption.ASCENDING,
                "Descending" to OrderOption.DESCENDING,
            ), orderOption
        ) { option ->
            orderOption = option
        }

    }

    @OptIn(ExperimentalLayoutApi::class)
    @Composable
    fun FilterMenu(categoryOptionsState: MutableState<Set<Category>>) {
        var categoryOptions by remember { categoryOptionsState }

        val categories by categoryDao.getAll().collectAsState(initial = emptyList())
        categories.forEach { category ->
            var selected by remember { mutableStateOf(categoryOptions.contains(category)) }

            FilterChip(selected = selected, onClick = {
                selected = !selected
                if (selected) {
                    categoryOptions + category
                } else {
                    categoryOptions = categoryOptions.filter { it != category }.toSet()
                }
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

    @OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
    suspend fun openFilterSheet() {
        LocalSheetManager.show {
            var thisQuery by remember { mutableStateOf(query) }
            val sortOptionState = remember { mutableStateOf(sortOption) }
            val orderOptionState = remember { mutableStateOf(orderOption) }
            val categoryOptionsState = remember { mutableStateOf(categoryOptions) }
            val coroutineScope = rememberCoroutineScope()
            val keyboardController = LocalSoftwareKeyboardController.current

            Scaffold(
                topBar = {
                    Text(
                        "Filter and Sort",
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().background(BottomSheetDefaults.ContainerColor)
                            .padding(16.dp),
                        style = MaterialTheme.typography.titleLarge,
                    )
                },
                bottomBar = {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                        modifier = Modifier.fillMaxWidth().background(BottomSheetDefaults.ContainerColor)
                    ) {
                        TextButton(
                            onClick = {
                                LocalSheetManager.hide(coroutineScope)
                            },
                        ) {
                            Text("Close")
                        }
                        Spacer(Modifier.weight(1f))
                        Button(
                            onClick = {
                                LocalSheetManager.hide(coroutineScope)
                                query = thisQuery
                                sortOption = sortOptionState.value
                                orderOption = orderOptionState.value
                                this@TransactionsScreen.categoryOptionsState.value = categoryOptionsState.value
                                dataScan(data.toMutableList())
                            }
                        ) {
                            Text("Filter and Sort")
                        }
                    }
                },
                modifier = Modifier.background(BottomSheetDefaults.ContainerColor).padding(16.dp).fillMaxSize()
            ) { innerPadding ->
                Column(
                    modifier = Modifier.background(BottomSheetDefaults.ContainerColor).padding(innerPadding)
                        .fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    TextField(
                        value = thisQuery,
                        onValueChange = {
                            thisQuery = it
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
                        keyboardOptions = KeyboardOptions.Default.copy(
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                keyboardController?.hide() // Hide keyboard
                            }
                        )
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            SortMenu(sortOptionState, orderOptionState)
                        }
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            FilterMenu(categoryOptionsState)
                        }
                    }
                }
            }
        }
    }

    @OptIn(ExperimentalLayoutApi::class)
    @Composable
    override fun MainContent() {
        var bankCard by remember { accountState }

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
        var filteredData by remember { filteredDataState }
        val lazyState = rememberLazyListState()
        val coroutineScope = rememberCoroutineScope()
        var categoryOptions by remember { categoryOptionsState }
        var sortOption by remember { sortOptionState }
        var orderOption by remember { orderOptionState }
        Scaffold(
            floatingActionButton = {
                ExtendedFloatingActionButton(
                    onClick = {
                        coroutineScope.launch {
                            openEntrySheet()
                        }
                    },
                    text = { Text("Add Transaction") },
                    icon = { Icon(Icons.Default.Add, contentDescription = "Add Transaction") })
            },
            topBar = {
                Column(
                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Top
                ) {
                    Text(
                        "All Transactions of ${bankCard?.name}",
                        style = MaterialTheme.typography.titleLarge,
                        textAlign = TextAlign.Center
                    )
                    Row(
                        horizontalArrangement = Arrangement.Start,
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = {
                            coroutineScope.launch {
                                openFilterSheet()
                            }
                        }) {
                            Icon(
                                imageVector = vectorResource(Res.drawable.tune),
                                contentDescription = "Filter and Sort"
                            )
                        }
                        Text("Filter and Sort Menu")
                    }
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.Start),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        if (query.isNotEmpty()) {
                            FilterChip(
                                selected = true,
                                onClick = {},
                                label = { Text("Description contains ${query.split(' ').joinToString(" or ")}") },
                            )
                        }
                        if (sortOption != SortOption.NONE) {
                            FilterChip(
                                selected = true,
                                onClick = {},
                                label = {
                                    Text(
                                        "Sort by ${
                                            sortOption.name.lowercase().replaceFirstChar { it.uppercase() }
                                        }"
                                    )
                                },
                            )
                            FilterChip(
                                selected = true,
                                onClick = {},
                                label = {
                                    Text(
                                        "Order by ${
                                            orderOption.name.lowercase().replaceFirstChar { it.uppercase() }
                                        }"
                                    )
                                },
                            )
                        }
                        categoryOptions.forEach { category ->
                            FilterChip(
                                selected = true, onClick = {},
                                label = {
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
            }) { innerPadding ->
            Box(
                contentAlignment = Alignment.TopCenter,
                modifier = Modifier.fillMaxWidth().padding(innerPadding).padding(horizontal = 16.dp)
            ) {
                LazyColumn(
                    horizontalAlignment = Alignment.CenterHorizontally, state = lazyState
                ) {
                    items(filteredData.size, key = { index ->
                        val entry = filteredData[index]
                        entry.id.toString()
                    }) { index ->
                        var transaction: Transaction? = filteredData[index]
                        if (transaction == null) {
                            return@items
                        }
                        ListItem {
                            FinanceListItem(transaction)
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                    if (lazyState.canScrollBackward)
                        item {
                            Box(modifier = Modifier.fillMaxWidth().height(90.dp))
                        }
                }
                Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                    AnimatedVisibility(
                        visible = lazyState.canScrollBackward, enter = slideInVertically(), exit = slideOutVertically()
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

    @OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
    suspend fun openEntrySheet(existingTransaction: Transaction? = null) {
        LocalSheetManager.show {
            val transaction by rememberUpdatedState(existingTransaction)
            val coroutineScope = rememberCoroutineScope()
            var moneyText by remember { mutableStateOf(format(transaction?.money ?: 0.0)) }
            var descriptionText by remember { mutableStateOf(transaction?.description ?: "None") }
            var type by remember { mutableStateOf(transaction?.type ?: TransactionType.SPENT) }
            var date by remember {
                mutableStateOf(
                    transaction?.date ?: Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
                )
            }
            val selectedCategoriesState: MutableState<List<Category>> = remember { mutableStateOf(listOf()) }
            var selectedCategories: List<Category> by remember { selectedCategoriesState }
            var currentBankCard by remember { accountState }
            val focusManager = LocalFocusManager.current
            Scaffold(
                topBar = {
                    Text(
                        "${if (transaction != null) "Modify" else "Add"} Transaction",
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().background(BottomSheetDefaults.ContainerColor)
                            .padding(16.dp),
                        style = MaterialTheme.typography.titleLarge,
                    )
                },
                bottomBar = {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                        modifier = Modifier.fillMaxWidth().background(BottomSheetDefaults.ContainerColor)
                    ) {
                        TextButton(
                            onClick = {
                                LocalSheetManager.hide(coroutineScope)
                            },
                        ) {
                            Text("Close")
                        }
                        Spacer(Modifier.weight(1f))
                        Button(
                            onClick = {
                                LocalSheetManager.hide(coroutineScope)
                                dispatchIO {
                                    val entry = Transaction(
                                        money = moneyText.toDouble(),
                                        description = descriptionText,
                                        type = type,
                                        date = date,
                                        card_name = currentBankCard!!.name,
                                        id = transaction?.id ?: UUID.randomUUID()
                                    )
                                    if (existingTransaction == null) {
                                        transactionDao.insert(entry)
                                        dataScan((data + entry).toMutableList())
                                    } else {
                                        transactionDao.update(
                                            entry
                                        )
                                        dataScan()
                                    }
                                    selectedCategoryDao.deleteByTransactionUUID(entry.id)
                                    selectedCategoryDao.insertAll(
                                        selectedCategories.map {
                                            SelectedCategory(
                                                it.name, entry.id
                                            )
                                        }
                                    )
                                }
                            }
                        ) {
                            Text(if (transaction != null) "Modify" else "Add")
                        }
                    }
                },
                modifier = Modifier.background(BottomSheetDefaults.ContainerColor).padding(16.dp).fillMaxSize()
            ) { innerPadding ->
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxSize().background(BottomSheetDefaults.ContainerColor)
                        .padding(innerPadding)
                ) {
                    LaunchedEffect(Unit) {
                        moneyText = format(existingTransaction?.money ?: 0.0)
                        descriptionText = existingTransaction?.description ?: "None"
                        type = existingTransaction?.type ?: TransactionType.SPENT
                        selectedCategories = listOf()
                        existingTransaction?.let {
                            dispatchIO {
                                val categories = categoryDao.getAllAsList()
                                selectedCategories =
                                    selectedCategoryDao.getByTransactionUUIDAsList(existingTransaction.id)
                                        .mapNotNull {
                                            categories.find { category -> category.name == it.name }
                                        }
                            }
                        }
                    }

                    TextField(
                        value = moneyText, onValueChange = { oldInput ->
                            moneyText = moneyField(oldInput, moneyText).second
                        }, label = { Text("Money") }, keyboardOptions = KeyboardOptions.Default.copy(
                            keyboardType = KeyboardType.Decimal,
                            imeAction = ImeAction.Next
                        ), leadingIcon = { Text("£") }, singleLine = true,
                        keyboardActions = KeyboardActions(
                            onNext = {
                                focusManager.moveFocus(FocusDirection.Next)
                            }
                        )
                    )

                    DropdownSelection(
                        "Type", mapOf(
                            "Spent" to TransactionType.SPENT, "Earned" to TransactionType.EARNED
                        ), type
                    ) { option ->
                        type = option
                    }

                    TextField(
                        value = descriptionText, label = { Text("Description") }, onValueChange = { value ->
                            descriptionText = value
                        },
                        singleLine = true, keyboardOptions = KeyboardOptions.Default.copy(
                            imeAction = ImeAction.Next
                        ),
                        keyboardActions = KeyboardActions(
                            onNext = {
                                focusManager.moveFocus(FocusDirection.Next)
                            }
                        )
                    )

                    DatePickerField(
                        initialDate = date,
                        label = "Date"
                    ) { date = it }

                    RawCategoryDropdown(selectedCategoriesState) { categories ->
                        selectedCategories = categories
                    }
                }
            }
        }
    }

    fun dataScan(
        entriesFunc: suspend () -> MutableList<Transaction> = {
            transactionDao.getByCardName(accountState.value!!.name).toMutableList()
        },
        after: suspend () -> Unit = {},
    ) {
        if (accountState.value == null) {
            return
        }
        dispatchIO {
            val queries = query.split(" ").filter { it.isNotEmpty() }

            var entries = entriesFunc.invoke()
            data = entries.toList()

            if (queries.isNotEmpty()) {
                entries = entries.filter { entry ->

                    val description = entry.description
                    queries.forEach { query ->
                        val match = description.contains(Regex("(?i)${Regex.escape(query)}"))
                        if (match) return@filter true
                    }

                    false
                }.toMutableList()
            }

            if (categoryOptions.isNotEmpty()) {
                entries = entries.filter { entry ->
                    val selectedCategories = selectedCategoryDao.getByTransactionUUIDAsList(entry.id).map { it.name }
                    val categories =
                        categoryDao.getAllAsList().filter { selectedCategories.contains(it.name) }
                            .toSet()


                    val intersection = categories.intersect(categoryOptions)

                    intersection == categoryOptions
                }.toMutableList()
            }

            val allCategories = categoryDao.getAllAsList()
            val allSelectedCategories = selectedCategoryDao.getAll()

            val categoryNumberMap: MutableMap<String, Int> = mutableMapOf()

            allCategories.forEachIndexed { index, category ->
                categoryNumberMap[category.name] = 2f.pow(index.toFloat()).toInt()
            }

            fun findCategories(transaction: Transaction): List<Category> {
                val categories =
                    allSelectedCategories.filter { it.entry_uuid == transaction.id }.mapNotNull { selectedCategory ->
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

    fun dataScan(entries: MutableList<Transaction>, after: suspend () -> Unit = {}) {
        dataScan(entriesFunc = { entries }, after = after)
    }

    override fun initialize() = dataScan()
    override fun switchTo() = dataScan()

}