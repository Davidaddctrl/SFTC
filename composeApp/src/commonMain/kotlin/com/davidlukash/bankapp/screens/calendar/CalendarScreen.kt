package com.davidlukash.bankapp.screens.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyHorizontalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.davidlukash.bankapp.*
import com.davidlukash.bankapp.category.getSpecificGreen
import com.davidlukash.bankapp.category.getSpecificRed
import com.davidlukash.bankapp.category.RawCategoryDropdown
import com.davidlukash.bankapp.database.Category
import com.davidlukash.bankapp.database.RecurringOverride
import com.davidlukash.bankapp.database.RecurringTransaction
import com.davidlukash.bankapp.database.SelectedCategory
import com.davidlukash.bankapp.database.entry.Entry
import com.davidlukash.bankapp.database.entry.EntryType
import com.davidlukash.bankapp.datepicker.DatePickerField
import kotlinx.coroutines.launch
import java.util.*

class CalendarScreen() : Screen("CalendarScreen") {
    object LocalSheetManager : SheetManager()

    @OptIn(ExperimentalLayoutApi::class)
    @Composable
    fun FinanceListItem(
        entry: Entry,
        viewModel: CalendarScreenViewModel
    ) {
        val categories by remember { categoryDao.getAll() }.collectAsState(initial = emptyList())
        val selectedCategories by remember {
            selectedCategoryDao
                .getByEntryUUID(entry.id)
        }
            .collectAsState(
                initial = emptyList()
            )
        val coroutineScope = rememberCoroutineScope()
        Row(
            modifier = Modifier
                .height(90.dp)
                .heightIn(max = 90.dp)
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(entry.description)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        formatMoney(entry.money),
                        color = if (entry.type == EntryType.SPENT) getSpecificRed() else getSpecificGreen(),
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Normal,
                        )
                    )
                    Icon(
                        Icons.Filled.ArrowDropDown, null, Modifier.rotate(
                            if (
                                entry.type == EntryType.EARNED
                            ) 180f else 0f
                        ).size(24.dp), tint = if (entry.type == EntryType.SPENT) getSpecificRed() else getSpecificGreen()
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = {
                            LocalAlertManager.openConfirmDismissDialog(
                                "Are you sure?",
                                "Are you sure you want to delete this transaction?",
                            ) {
                                Button(
                                    onClick = {
                                        close()
                                        dispatchIO {
                                            entryDao.delete(entry)
                                            viewModel.fetchTransactions()
                                        }
                                    }
                                ) {
                                    Text("Delete")
                                }
                            }
                        },
                        modifier = Modifier.size(28.dp).offset(x = (-4).dp)
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null)
                    }

                    IconButton(
                        onClick = {
                            coroutineScope.launch {
                                openEntrySheet(
                                    entry,
                                    viewModel
                                )
                            }
                        },
                        modifier = Modifier.size(28.dp).offset(x = (-4).dp)
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null)
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Column(
                horizontalAlignment = Alignment.End,
            ) {
                LazyHorizontalGrid(
                    rows = GridCells.Adaptive(18.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.height(90.dp)
                ) {
                    items(selectedCategories) { category ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.End
                        ) {
                            Surface(
                                modifier = Modifier.size(12.dp),
                                color = categories.find { it.name == category.name }?.color ?: Color.White,
                                shape = RoundedCornerShape(3.dp)
                            ) {}
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                category.name, style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Normal
                                ), modifier = Modifier, 
                            )
                        }
                    }
//                    item {
//                        Text(
//                            "Date ${dateFormat.format(entry.date)}", ,
//                            style = MaterialTheme.typography.labelLarge.copy(
//                                fontWeight = FontWeight.Normal
//                            )
//                        )
//                    }
                }
            }
        }
    }

    @OptIn(ExperimentalLayoutApi::class)
    @Composable
    fun RecurringTransactionItem(
        transaction: RecurringTransaction,
        viewModel: CalendarScreenViewModel
    ) {
        val categories by remember { categoryDao.getAll() }.collectAsState(initial = emptyList())
        val selectedCategories by remember {
            selectedRecurringCategoryDao
                .getByEntryUUID(transaction.id)
        }
            .collectAsState(
                initial = emptyList()
            )
        val coroutineScope = rememberCoroutineScope()
        Row(
            modifier = Modifier
                .height(90.dp)
                .heightIn(max = 90.dp)
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(transaction.description)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        formatMoney(transaction.money),
                        color = if (transaction.type == EntryType.SPENT) getSpecificRed() else getSpecificGreen(),
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Normal,
                        )
                    )
                    Icon(
                        Icons.Filled.ArrowDropDown, null, Modifier.rotate(
                            if (
                                transaction.type == EntryType.EARNED
                            ) 180f else 0f
                        ).size(24.dp), tint = if (transaction.type == EntryType.SPENT) getSpecificRed() else getSpecificGreen()
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = {
                            coroutineScope.launch {
                                openOverrideSheet(
                                    transaction,
                                    viewModel
                                )
                            }
                        },
                        modifier = Modifier.size(28.dp).offset(x = (-4).dp)
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null)
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Column(
                horizontalAlignment = Alignment.End,
            ) {
                LazyHorizontalGrid(
                    rows = GridCells.Adaptive(18.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.height(90.dp)
                ) {
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.End
                        ) {
                            Icon(
                                Icons.Default.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(12.dp),
                                tint = if (isDarkTheme) Color.LightGray else Color.DarkGray
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                RecurringType.toWords(transaction.recurring_type, transaction.date),
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Normal
                                ),
                                
                            )
                        }
                    }
                    items(selectedCategories) { category ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.End
                        ) {
                            Surface(
                                modifier = Modifier.size(12.dp),
                                color = categories.find { it.name == category.name }?.color ?: Color.White,
                                shape = androidx.compose.foundation.shape.RoundedCornerShape(3.dp)
                            ) {}
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                category.name, style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Normal
                                ), modifier = Modifier, 
                            )
                        }
                    }
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.End
                        ) {
                            Text(
                                "Starts On ${dateFormat.format(transaction.date)}",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Normal
                                )
                            )
                        }
                    }
                    if (transaction.end_date_enabled)
                        item {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.End
                            ) {
                                Text(
                                    "Ends On ${dateFormat.format(transaction.end_date)}",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.Normal
                                    )
                                )
                            }
                        }
                }
            }
        }
    }


    @OptIn(ExperimentalMaterial3Api::class)
    suspend fun openOverrideSheet(transaction: RecurringTransaction,
                                  viewModel: CalendarScreenViewModel) {
        LocalSheetManager.show {
            val transaction by rememberUpdatedState(transaction)
            var currentDate by viewModel.currentDate
            val override by remember(transaction.id) {
                recurringOverrideDao.getByDateAndTransactionUUID(
                    transaction.id,
                    currentDate
                )
            }
                .collectAsState(initial = null)
            val coroutineScope = rememberCoroutineScope()
            Scaffold(
                topBar = {
                    Text(
                        "Override Repeating Transaction",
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
                        if (override == null) {
                            Button(
                                onClick = {
                                    dispatchIO {
                                        recurringOverrideDao.insert(
                                            RecurringOverride(
                                                date = currentDate,
                                                transaction_uuid = transaction.id,
                                                bank_card = currentBankCard?.name!!
                                            )
                                        )
                                    }
                                }
                            ) {
                                Text("Add Override")
                            }
                        } else {
                            Button(
                                onClick = {
                                    dispatchIO {
                                        recurringOverrideDao.delete(override!!)
                                        viewModel.fetchTransactions()
                                    }
                                }
                            ) {
                                Text("Remove Override")
                            }
                        }
                    }
                },
                modifier = Modifier.background(BottomSheetDefaults.ContainerColor).padding(16.dp)
                    .fillMaxSize()
            ) { innerPadding ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxSize().padding(innerPadding)
                        .background(BottomSheetDefaults.ContainerColor)
                ) {
                    var moneyText by remember(override?.money, transaction.money) {
                        mutableStateOf(
                            format(
                                override?.money ?: transaction.money
                            )
                        )
                    }
                    var enabled by remember(override?.enabled) { mutableStateOf(override?.enabled != false) }
                    var date by remember(override?.date) { mutableStateOf(override?.date ?: transaction.date) }
                    TextField(
                        value = moneyText, onValueChange = { oldInput ->
                            val (money, value) = moneyField(oldInput, moneyText)
                            moneyText = value
                            override?.money = money
                            dispatchIO {
                                recurringOverrideDao.update(override!!)
                                viewModel.fetchTransactions()
                            }
                        }, label = { Text("Money") }, keyboardOptions =
                            KeyboardOptions.Default.copy(
                                keyboardType = KeyboardType.Decimal
                            ), leadingIcon = { Text("£") },
                        trailingIcon = {
                            if (override == null) return@TextField
                            if (override?.money == null)
                                IconButton(onClick = {
                                    override?.money = transaction.money
                                    dispatchIO {
                                        recurringOverrideDao.update(override!!)
                                        viewModel.fetchTransactions()
                                    }
                                }) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "Override Money",
                                        tint = Color.White
                                    )
                                }
                            else
                                IconButton(onClick = {
                                    override?.money = null
                                    moneyText = format(transaction.money)
                                    dispatchIO {
                                        recurringOverrideDao.update(override!!)
                                        viewModel.fetchTransactions()
                                    }
                                }) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Remove Money Override",
                                        tint = Color.White
                                    )
                                }
                        },
                        singleLine = true, enabled = override != null,
                        readOnly = override?.money == null
                    )
                    DatePickerField(
                        date,
                        "New Date",
                        iconEnabled = override?.new_date != null,
                        fieldEnabled = override != null,
                        trailingIcon = {
                            if (override == null) return@DatePickerField
                            if (override?.new_date == null)
                                IconButton(onClick = {
                                    override?.new_date = currentDate
                                    dispatchIO {
                                        recurringOverrideDao.update(override!!)
                                        viewModel.fetchTransactions()
                                    }
                                }) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "Override Date",
                                        tint = Color.White
                                    )
                                }
                            else
                                IconButton(onClick = {
                                    override?.new_date = null
                                    dispatchIO {
                                        recurringOverrideDao.update(override!!)
                                        viewModel.fetchTransactions()
                                    }
                                }) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Remove Date Override",
                                        tint = Color.White
                                    )
                                }
                        }
                    ) { newDate ->
                        date = newDate
                        override?.new_date = newDate
                        dispatchIO {
                            recurringOverrideDao.update(override!!)
                            viewModel.fetchTransactions()
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = enabled,
                            onCheckedChange = { value ->
                                enabled = value
                                override?.enabled = value
                                dispatchIO {
                                    recurringOverrideDao.update(override!!)
                                    viewModel.fetchTransactions()
                                }
                            },
                            enabled = override?.enabled != null
                        )
                        Text(
                            "Transaction Enabled", color =
                                if (isDarkTheme)
                                    if (override != null)
                                        Color.White else Color.LightGray
                                else
                                    if (override != null)
                                        Color.Black else Color.Gray
                        )
                        if (override == null) return@Row
                        if (override?.enabled == null)
                            IconButton(onClick = {
                                override?.enabled = true
                                dispatchIO {
                                    recurringOverrideDao.update(override!!)
                                    viewModel.fetchTransactions()
                                }
                            }) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Override Transaction Enabled",
                                    tint = Color.White
                                )
                            }
                        else
                            IconButton(onClick = {
                                override?.enabled = null
                                dispatchIO {
                                    recurringOverrideDao.update(override!!)
                                    viewModel.fetchTransactions()
                                }
                            }) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Remove Transaction Enabled Override",
                                    tint = Color.White
                                )
                            }
                    }
                }
            }
        }
    }

    @OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
    suspend fun openEntrySheet(existingTransaction: Entry? = null,
                               viewModel: CalendarScreenViewModel) {
        LocalSheetManager.show {
            val transaction by rememberUpdatedState(existingTransaction)
            val coroutineScope = rememberCoroutineScope()
            var moneyText by remember { mutableStateOf(format(transaction?.money ?: 0.0)) }
            var descriptionText by remember { mutableStateOf(transaction?.description ?: "None") }
            var type by remember { mutableStateOf(transaction?.type ?: EntryType.SPENT) }
            val selectedCategoriesState: MutableState<List<Category>> = remember { mutableStateOf(listOf()) }
            var selectedCategories: List<Category> by remember { selectedCategoriesState }
            var currentDate by viewModel.currentDate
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
                                    val entry = Entry(
                                        money = moneyText.toDouble(),
                                        description = descriptionText,
                                        type = type,
                                        date = currentDate,
                                        card_name = currentBankCard!!.name,
                                        id = transaction?.id ?: UUID.randomUUID()
                                    )
                                    if (existingTransaction == null) {
                                        entryDao.insert(entry)
                                        viewModel.fetchTransactions()
                                    } else {
                                        entryDao.update(
                                            entry
                                        )
                                        viewModel.fetchTransactions()
                                    }
                                    selectedCategoryDao.deleteByEntryUUID(entry.id)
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
                modifier = Modifier.background(BottomSheetDefaults.ContainerColor).padding(16.dp)
                    .fillMaxSize()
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
                        type = existingTransaction?.type ?: EntryType.SPENT
                        selectedCategories = listOf()
                        existingTransaction?.let {
                            dispatchIO {
                                val categories = categoryDao.getAllAsList()
                                selectedCategories =
                                    selectedCategoryDao.getByEntryUUIDAsList(existingTransaction.id)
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
                            keyboardType = KeyboardType.Decimal
                        ), leadingIcon = { Text("£") }, singleLine = true
                    )

                    DropdownSelection(
                        "Type", mapOf(
                            "Spent" to EntryType.SPENT, "Earned" to EntryType.EARNED
                        ), type
                    ) { option ->
                        type = option
                    }

                    TextField(
                        value = descriptionText, label = { Text("Description") }, onValueChange = { value ->
                            descriptionText = value
                        },
                        singleLine = true
                    )
                    RawCategoryDropdown(selectedCategoriesState) { categories ->
                        selectedCategories = categories
                    }
                }
            }
        }
    }

    @Composable
    fun MainContent(viewModel: CalendarScreenViewModel) {
        val data by viewModel.transactionsState.collectAsState()

        val thisTotal by viewModel.thisTotal.collectAsState()
        val displayTotal by derivedStateOf { "Total\n${formatMoney(thisTotal)}" }

        val lastTotal by viewModel.lastTotal.collectAsState()
        val displayLastTotal by derivedStateOf { "Last Total\n${formatMoney(lastTotal)}" }

        var currentDate by viewModel.currentDate

        val recurringTransactions by viewModel.recurringTransactionsState.collectAsState()

        LaunchedEffect(currentDate) {
            viewModel.fetchTransactions()
        }

        val spentLazyState = rememberLazyListState()
        val earnedLazyState = rememberLazyListState()
        val commonLazyState = rememberLazyListState()
        var isLargeScreen by remember { mutableStateOf(true) }
        var bankCard by remember { bankCardState }
        val coroutineScope = rememberCoroutineScope()

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            isLargeScreen = maxWidth > 950.dp && maxHeight > 700.dp
        }

        Scaffold(
            floatingActionButton = {
                ExtendedFloatingActionButton(
                    onClick = {
                        coroutineScope.launch {
                            openEntrySheet(viewModel = viewModel)
                        }
                    },
                    icon = { Icon(Icons.Default.Add, contentDescription = "Add Transaction") },
                    text = { Text("Add Transaction") })

            },
            topBar = {
                Column(
                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Top
                ) {
                    Text(
                        "Transactions of ${bankCard?.name}",
                        style = MaterialTheme.typography.titleLarge,
                        textAlign = TextAlign.Center
                    )
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Spacer(modifier = Modifier.height(8.dp))
                        DatePickerField(currentDate, "Current Date") { currentDate = it }
                        if (!isLargeScreen) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        displayLastTotal,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier
                                    )
                                }
                                Spacer(modifier = Modifier.fillMaxWidth().weight(1f))
                                Row(
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        displayTotal,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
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

                    Column(
                        modifier = Modifier.weight(1f).fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally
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
                                        FinanceListItem(entry, viewModel)
                                    }
                                    Spacer(modifier = Modifier.height(16.dp))
                                }
                            }
                            items(recurringTransactions, key = { it.id }) { transaction ->
                                if (transaction.type == EntryType.SPENT) {
                                    ListItem {
                                        RecurringTransactionItem(transaction, viewModel = viewModel)
                                    }
                                    Spacer(modifier = Modifier.height(16.dp))
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    Column(
                        modifier = Modifier.weight(1f).fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally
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
                                        FinanceListItem(entry, viewModel)
                                    }
                                    Spacer(modifier = Modifier.height(16.dp))
                                }
                            }
                            items(recurringTransactions, key = { it.id }) { transaction ->
                                if (transaction.type == EntryType.EARNED) {
                                    ListItem {
                                        RecurringTransactionItem(transaction, viewModel = viewModel)
                                    }
                                    Spacer(modifier = Modifier.height(16.dp))
                                }
                            }
                            if (earnedLazyState.canScrollBackward)
                                item {
                                    Box(modifier = Modifier.fillMaxWidth().height(90.dp))
                                }

                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    Text(
                        displayTotal, textAlign = TextAlign.Center, modifier = Modifier
                    )
                }
            } else {
                Row(modifier = Modifier.padding(horizontal = 16.dp).padding(innerPadding)) {
                    LazyColumn(
                        modifier = Modifier.weight(1f), // Allow LazyColumn to take available space
                        horizontalAlignment = Alignment.CenterHorizontally,
                        state = commonLazyState
                    ) {
                        items(data, key = { it.id }) { entry ->
                            ListItem {
                                FinanceListItem(entry, viewModel)
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                        items(recurringTransactions, key = { it.id }) { transaction ->
                            ListItem {
                                RecurringTransactionItem(transaction, viewModel)
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                        if (commonLazyState.canScrollBackward)
                            item {
                                Box(modifier = Modifier.fillMaxWidth().height(90.dp))
                            }
                    }
                }
            }
        }
    }

    @OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
    @Composable
    override fun buildUI() {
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

        Sheet()
    }

    @Composable
    fun Sheet(viewModel: CalendarScreenViewModel = viewModel { CalendarScreenViewModel() }) {
        LocalSheetManager {
            MainContent(viewModel)
        }
    }
}