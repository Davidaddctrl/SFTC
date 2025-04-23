package com.davidlukash.bankapp.legacy.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyHorizontalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.davidlukash.bankapp.legacy.categoryDao
import com.davidlukash.bankapp.legacy.ui.input.DropdownSelection
import com.davidlukash.bankapp.legacy.ui.item.ItemPair
import com.davidlukash.bankapp.migrated.database.RecurringType
import com.davidlukash.bankapp.legacy.ui.item.TransactionItem
import com.davidlukash.bankapp.legacy.ui.accountState
import com.davidlukash.bankapp.legacy.ui.category.RawCategoryDropdown
import com.davidlukash.bankapp.legacy.ui.category.getSpecificGreen
import com.davidlukash.bankapp.legacy.ui.category.getSpecificRed
import com.davidlukash.bankapp.migrated.database.entities.Category
import com.davidlukash.bankapp.migrated.database.entities.RecurringOverride
import com.davidlukash.bankapp.migrated.database.entities.RecurringTransaction
import com.davidlukash.bankapp.migrated.database.entities.SelectedCategory
import com.davidlukash.bankapp.migrated.database.entities.Transaction
import com.davidlukash.bankapp.migrated.database.TransactionType
import com.davidlukash.bankapp.legacy.dateFormat
import com.davidlukash.bankapp.legacy.dispatchIO
import com.davidlukash.bankapp.legacy.ui.input.datepicker.DatePickerField
import com.davidlukash.bankapp.format
import com.davidlukash.bankapp.formatMoney
import com.davidlukash.bankapp.isDarkTheme
import com.davidlukash.bankapp.legacy.recurringOverrideDao
import com.davidlukash.bankapp.legacy.selectedCategoryDao
import com.davidlukash.bankapp.legacy.transactionDao
import com.davidlukash.bankapp.legacy.ui.input.moneyField
import com.davidlukash.bankapp.legacy.ui.item.ListItem
import com.davidlukash.bankapp.legacy.viewmodel.CalendarScreenViewModel
import kotlinx.coroutines.launch
import java.util.UUID

object CalendarScreen : Screen("CalendarScreen") {
    @Composable
    fun FabButton() {
        val viewModel: CalendarScreenViewModel = viewModel()
        var coroutineScope = rememberCoroutineScope()
        ExtendedFloatingActionButton(
            onClick = {
                coroutineScope.launch {
                    openTransactionSheet(viewModel = viewModel)
                }
            },
            icon = { Icon(Icons.Default.Add, contentDescription = "Add Transaction") },
            text = { Text("Add Transaction") })
    }

    @Composable
    override fun MainContent() {
        var bankCard by remember { accountState }

        if (bankCard == null) {
            Column(
                modifier = Modifier.Companion.fillMaxSize(),
                horizontalAlignment = Alignment.Companion.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("No Account Opened")
            }
            return
        }

        Scaffold()
    }

    @Composable
    fun TopBar(isLargeScreen: Boolean) {
        var bankCard by remember { accountState }

        val viewModel: CalendarScreenViewModel = viewModel()

        val thisTotal by viewModel.thisTotal.collectAsState()
        val displayTotal by derivedStateOf { "Total\n${formatMoney(thisTotal)}" }

        val lastTotal by viewModel.lastTotal.collectAsState()
        val displayLastTotal by derivedStateOf { "Last Total\n${formatMoney(lastTotal)}" }

        var currentDate by viewModel.currentDate

        Column(
            modifier = Modifier.Companion.padding(16.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.Companion.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            Text(
                "Transactions of ${bankCard?.name}",
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Companion.Center
            )
            Column(
                modifier = Modifier.Companion.fillMaxWidth(),
                horizontalAlignment = Alignment.Companion.CenterHorizontally,
            ) {
                Spacer(modifier = Modifier.Companion.height(8.dp))
                DatePickerField(currentDate, "Current Date") { currentDate = it }
                if (!isLargeScreen) {
                    Spacer(modifier = Modifier.Companion.height(4.dp))
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Companion.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.Companion.CenterVertically
                        ) {
                            Text(
                                displayLastTotal, textAlign = TextAlign.Companion.Center, modifier = Modifier.Companion
                            )
                        }
                        Spacer(modifier = Modifier.Companion.fillMaxWidth().weight(1f))
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.Companion.CenterVertically
                        ) {
                            Text(
                                displayTotal, textAlign = TextAlign.Companion.Center, modifier = Modifier.Companion
                            )
                        }
                    }
                    Spacer(modifier = Modifier.Companion.height(4.dp))
                }
            }
        }
    }

    @Composable
    fun ScaffoldContent(isLargeScreen: Boolean, innerPadding: PaddingValues) {
        val viewModel: CalendarScreenViewModel = viewModel()
        val data by viewModel.transactionsState.collectAsState()

        val thisTotal by viewModel.thisTotal.collectAsState()
        val displayTotal by derivedStateOf { "Total\n${formatMoney(thisTotal)}" }

        val lastTotal by viewModel.lastTotal.collectAsState()
        val displayLastTotal by derivedStateOf { "Last Total\n${formatMoney(lastTotal)}" }

        val spentLazyState = rememberLazyListState()
        val earnedLazyState = rememberLazyListState()
        val commonLazyState = rememberLazyListState()

        val recurringTransactions by viewModel.recurringTransactionsState.collectAsState()
        if (isLargeScreen) {
            Row(modifier = Modifier.Companion.padding(innerPadding).padding(horizontal = 16.dp)) {
                Text(
                    displayLastTotal, textAlign = TextAlign.Companion.Center, modifier = Modifier.Companion
                )

                Column(
                    modifier = Modifier.Companion.weight(1f).fillMaxSize(),
                    horizontalAlignment = Alignment.Companion.CenterHorizontally
                ) {
                    Text(
                        "Spent",
                        textAlign = TextAlign.Companion.Center,
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.Companion.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.Companion.height(16.dp))
                    LazyColumn(
                        modifier = Modifier.Companion.fillMaxSize().padding(horizontal = 16.dp).weight(1f),
                        horizontalAlignment = Alignment.Companion.CenterHorizontally,
                        state = spentLazyState
                    ) {
                        items(data.size, key = { index ->
                            val transaction = data[index]
                            transaction.id.toString()
                        }) { index ->
                            var transaction: Transaction? = data[index]
                            if (transaction == null) {
                                return@items
                            }
                            if (transaction.type == TransactionType.SPENT) {
                                ListItem {
                                    FinanceListItem(transaction)
                                }
                                Spacer(modifier = Modifier.Companion.height(16.dp))
                            }
                        }
                        items(recurringTransactions, key = { it.id }) { transaction ->
                            if (transaction.type == TransactionType.SPENT) {
                                ListItem {
                                    RecurringTransactionItem(transaction)
                                }
                                Spacer(modifier = Modifier.Companion.height(16.dp))
                            }
                        }
                    }
                    Spacer(modifier = Modifier.Companion.height(16.dp))
                }

                Column(
                    modifier = Modifier.Companion.weight(1f).fillMaxSize(),
                    horizontalAlignment = Alignment.Companion.CenterHorizontally
                ) {
                    Text(
                        "Earned",
                        textAlign = TextAlign.Companion.Center,
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.Companion.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.Companion.height(16.dp))
                    LazyColumn(
                        modifier = Modifier.Companion.fillMaxSize().padding(horizontal = 16.dp).weight(1f),
                        horizontalAlignment = Alignment.Companion.CenterHorizontally,
                        state = earnedLazyState
                    ) {
                        items(data.size, key = { index ->
                            val transaction = data[index]
                            transaction.id.toString()
                        }) { index ->
                            var transaction: Transaction? = data[index]
                            if (transaction == null) {
                                return@items
                            }
                            if (transaction.type == TransactionType.EARNED) {
                                ListItem {
                                    FinanceListItem(transaction)
                                }
                                Spacer(modifier = Modifier.Companion.height(16.dp))
                            }
                        }
                        items(recurringTransactions, key = { it.id }) { transaction ->
                            if (transaction.type == TransactionType.EARNED) {
                                ListItem {
                                    RecurringTransactionItem(transaction)
                                }
                                Spacer(modifier = Modifier.Companion.height(16.dp))
                            }
                        }
                        if (earnedLazyState.canScrollBackward) item {
                            Box(modifier = Modifier.Companion.fillMaxWidth().height(90.dp))
                        }

                    }
                    Spacer(modifier = Modifier.Companion.height(16.dp))
                }

                Text(
                    displayTotal, textAlign = TextAlign.Companion.Center, modifier = Modifier.Companion
                )
            }
        } else {
            Row(modifier = Modifier.Companion.padding(horizontal = 16.dp).padding(innerPadding)) {
                LazyColumn(
                    modifier = Modifier.Companion.weight(1f), // Allow LazyColumn to take available space
                    horizontalAlignment = Alignment.Companion.CenterHorizontally, state = commonLazyState
                ) {
                    items(data, key = { it.id }) { transaction ->
                        ListItem {
                            FinanceListItem(transaction)
                        }
                        Spacer(modifier = Modifier.Companion.height(16.dp))
                    }
                    items(recurringTransactions, key = { it.id }) { transaction ->
                        ListItem {
                            RecurringTransactionItem(transaction)
                        }
                        Spacer(modifier = Modifier.Companion.height(16.dp))
                    }
                    if (commonLazyState.canScrollBackward) item {
                        Box(modifier = Modifier.Companion.fillMaxWidth().height(90.dp))
                    }
                }
            }
        }
    }

    @Composable
    fun Scaffold() {
        // Called by Display
        val viewModel: CalendarScreenViewModel = viewModel { CalendarScreenViewModel() }

        var currentDate by viewModel.currentDate


        LaunchedEffect(currentDate) {
            viewModel.fetchTransactions()
        }

        var isLargeScreen by remember { mutableStateOf(true) }

        BoxWithConstraints(modifier = Modifier.Companion.fillMaxSize()) {
            isLargeScreen = maxWidth > 950.dp && maxHeight > 700.dp
        }

        androidx.compose.material3.Scaffold(
            floatingActionButton = {
                FabButton()
            },
            topBar = {
                TopBar(isLargeScreen)
            },
        ) { innerPadding ->
            ScaffoldContent(isLargeScreen, innerPadding)
        }
    }

    @OptIn(ExperimentalLayoutApi::class)
    @Composable
    fun FinanceListItem(
        transaction: Transaction,
    ) {
        val viewModel: CalendarScreenViewModel = viewModel()
        val categories by remember { viewModel.getAllCategories() }.collectAsState(initial = emptyList())
        val selectedCategories by remember {
            viewModel.getSelectedCategoriesByTransactionUUID(transaction.id)
        }.collectAsState(
            initial = emptyList()
        )
        val coroutineScope = rememberCoroutineScope()
        val items: MutableList<ItemPair> = selectedCategories.map { category ->
            val pair: ItemPair = Pair({
                Surface(
                    modifier = Modifier.Companion.size(12.dp),
                    color = categories.find { it.name == category.name }?.color ?: Color.Companion.White,
                    shape = RoundedCornerShape(3.dp)
                ) {}
            }, {
                Text(
                    category.name,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Companion.Normal
                    ),
                    modifier = Modifier.Companion,
                )
            })
            pair
        }.toMutableList()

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
                            LocalAlertManager.close()
                            viewModel.deleteTransactions(transaction)
                        }) {
                        Text("Delete")
                    }
                }
            },
            onEdit = {
                coroutineScope.launch {
                    openTransactionSheet(
                        transaction, viewModel
                    )
                }
            },
        )
    }

    @OptIn(ExperimentalLayoutApi::class)
    @Composable
    fun RecurringTransactionItem(
        transaction: RecurringTransaction,
    ) {
        val viewModel: CalendarScreenViewModel = viewModel()
        val categories by remember { viewModel.getAllCategories() }.collectAsState(initial = emptyList())
        val selectedCategories by remember {
            viewModel.getSelectedRecurringCategoriesByTransactionUUID(transaction.id)
        }.collectAsState(
            initial = emptyList()
        )
        val coroutineScope = rememberCoroutineScope()
        Row(
            modifier = Modifier.Companion.height(90.dp).heightIn(max = 90.dp).padding(horizontal = 4.dp),
            verticalAlignment = Alignment.Companion.Top,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(transaction.description)
                Row(
                    verticalAlignment = Alignment.Companion.CenterVertically,
                ) {
                    Text(
                        formatMoney(transaction.money),
                        color = if (transaction.type == TransactionType.SPENT) getSpecificRed() else getSpecificGreen(),
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Companion.Normal,
                        )
                    )
                    Icon(
                        Icons.Filled.ArrowDropDown,
                        null,
                        Modifier.Companion.rotate(
                            if (transaction.type == TransactionType.EARNED) 180f else 0f
                        ).size(24.dp),
                        tint = if (transaction.type == TransactionType.SPENT) getSpecificRed() else getSpecificGreen()
                    )
                }
                Row(
                    verticalAlignment = Alignment.Companion.CenterVertically,
                ) {
                    IconButton(
                        onClick = {
                            coroutineScope.launch {
                                openOverrideSheet(
                                    transaction, viewModel
                                )
                            }
                        }, modifier = Modifier.Companion.size(28.dp).offset(x = (-4).dp)
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null)
                    }
                }
            }

            Spacer(modifier = Modifier.Companion.weight(1f))

            Column(
                horizontalAlignment = Alignment.Companion.End,
            ) {
                LazyHorizontalGrid(
                    rows = GridCells.Adaptive(18.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.Companion.height(90.dp)
                ) {
                    item {
                        Row(
                            verticalAlignment = Alignment.Companion.CenterVertically,
                            horizontalArrangement = Arrangement.End
                        ) {
                            Icon(
                                Icons.Default.Refresh,
                                contentDescription = null,
                                modifier = Modifier.Companion.size(12.dp),
                                tint = if (isDarkTheme) Color.Companion.LightGray else Color.Companion.DarkGray
                            )
                            Spacer(modifier = Modifier.Companion.width(4.dp))
                            Text(
                                RecurringType.Companion.toWords(transaction.recurring_type, transaction.date),
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Companion.Normal
                                ),

                                )
                        }
                    }
                    items(selectedCategories) { category ->
                        Row(
                            verticalAlignment = Alignment.Companion.CenterVertically,
                            horizontalArrangement = Arrangement.End
                        ) {
                            Surface(
                                modifier = Modifier.Companion.size(12.dp),
                                color = categories.find { it.name == category.name }?.color ?: Color.Companion.White,
                                shape = androidx.compose.foundation.shape.RoundedCornerShape(3.dp)
                            ) {}
                            Spacer(modifier = Modifier.Companion.width(4.dp))
                            Text(
                                category.name,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Companion.Normal
                                ),
                                modifier = Modifier.Companion,
                            )
                        }
                    }
                    item {
                        Row(
                            verticalAlignment = Alignment.Companion.CenterVertically,
                            horizontalArrangement = Arrangement.End
                        ) {
                            Text(
                                "Starts On ${dateFormat.format(transaction.date)}",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Companion.Normal
                                )
                            )
                        }
                    }
                    if (transaction.end_date_enabled) item {
                        Row(
                            verticalAlignment = Alignment.Companion.CenterVertically,
                            horizontalArrangement = Arrangement.End
                        ) {
                            Text(
                                "Ends On ${dateFormat.format(transaction.end_date)}",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Companion.Normal
                                )
                            )
                        }
                    }
                }
            }
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    suspend fun openOverrideSheet(
        transaction: RecurringTransaction,
        viewModel: CalendarScreenViewModel,
    ) {
        LocalSheetManager.show {
            val transaction by rememberUpdatedState(transaction)
            var currentDate by viewModel.currentDate
            val override by remember(transaction.id) {
                recurringOverrideDao.getByDateAndTransactionUUID(
                    transaction.id, currentDate
                )
            }.collectAsState(initial = null)
            val coroutineScope = rememberCoroutineScope()
            var currentBankCard by remember { accountState }
            val keyboardController = LocalSoftwareKeyboardController.current
            androidx.compose.material3.Scaffold(
                topBar = {
                    Text(
                        "Override Repeating Transaction",
                        textAlign = TextAlign.Companion.Center,
                        modifier = Modifier.Companion.fillMaxWidth().background(BottomSheetDefaults.ContainerColor)
                            .padding(16.dp),
                        style = MaterialTheme.typography.titleLarge,
                    )
                },
                bottomBar = {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.Companion.End),
                        modifier = Modifier.Companion.fillMaxWidth().background(BottomSheetDefaults.ContainerColor)
                    ) {
                        TextButton(
                            onClick = {
                                LocalSheetManager.hide(coroutineScope)
                            },
                        ) {
                            Text("Close")
                        }
                        Spacer(Modifier.Companion.weight(1f))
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
                                }) {
                                Text("Add Override")
                            }
                        } else {
                            Button(
                                onClick = {
                                    dispatchIO {
                                        recurringOverrideDao.delete(override!!)
                                        viewModel.fetchTransactions()
                                    }
                                }) {
                                Text("Remove Override")
                            }
                        }
                    }
                },
                modifier = Modifier.Companion.background(BottomSheetDefaults.ContainerColor).padding(16.dp)
                    .fillMaxSize()
            ) { innerPadding ->
                Column(
                    horizontalAlignment = Alignment.Companion.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.Companion.fillMaxSize().padding(innerPadding)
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
                    TextField(
                        value = moneyText, onValueChange = { oldInput ->
                            val (money, value) = moneyField(oldInput, moneyText)
                            moneyText = value
                            override?.money = money
                            dispatchIO {
                                recurringOverrideDao.update(override!!)
                                viewModel.fetchTransactions()
                            }
                        }, label = { Text("Money") }, keyboardOptions = KeyboardOptions.Companion.Default.copy(
                            keyboardType = KeyboardType.Companion.Decimal,
                            imeAction = ImeAction.Companion.Done,
                        ),
                        leadingIcon = { Text("£") },
                        trailingIcon = {
                            if (override == null) return@TextField
                            if (override?.money == null) IconButton(onClick = {
                                override?.money = transaction.money
                                dispatchIO {
                                    recurringOverrideDao.update(override!!)
                                    viewModel.fetchTransactions()
                                }
                            }) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Override Money",
                                    tint = Color.Companion.White
                                )
                            }
                            else IconButton(onClick = {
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
                                    tint = Color.Companion.White
                                )
                            }
                        },
                        singleLine = true,
                        enabled = override != null,
                        readOnly = override?.money == null,
                        keyboardActions = KeyboardActions(
                            onDone = {
                                keyboardController?.hide()
                            },
                        )
                    )
                    Row(verticalAlignment = Alignment.Companion.CenterVertically) {
                        Checkbox(
                            checked = enabled, onCheckedChange = { value ->
                                enabled = value
                                override?.enabled = value
                                dispatchIO {
                                    recurringOverrideDao.update(override!!)
                                    viewModel.fetchTransactions()
                                }
                            }, enabled = override?.enabled != null
                        )
                        Text(
                            "Transaction Enabled",
                            color = if (isDarkTheme) if (override != null) Color.Companion.White else Color.Companion.LightGray
                            else if (override != null) Color.Companion.Black else Color.Companion.Gray
                        )
                        if (override == null) return@Row
                        if (override?.enabled == null) IconButton(onClick = {
                            override?.enabled = true
                            dispatchIO {
                                recurringOverrideDao.update(override!!)
                                viewModel.fetchTransactions()
                            }
                        }) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Override Transaction Enabled",
                                tint = Color.Companion.White
                            )
                        }
                        else IconButton(onClick = {
                            override?.enabled = null
                            dispatchIO {
                                recurringOverrideDao.update(override!!)
                                viewModel.fetchTransactions()
                            }
                        }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Remove Transaction Enabled Override",
                                tint = Color.Companion.White
                            )
                        }
                    }
                }
            }
        }
    }

    @OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
    suspend fun openTransactionSheet(
        existingTransaction: Transaction? = null,
        viewModel: CalendarScreenViewModel,
    ) {
        LocalSheetManager.show {
            val transaction by rememberUpdatedState(existingTransaction)
            val coroutineScope = rememberCoroutineScope()
            var moneyText by remember { mutableStateOf(format(transaction?.money ?: 0.0)) }
            var descriptionText by remember { mutableStateOf(transaction?.description ?: "None") }
            var type by remember { mutableStateOf(transaction?.type ?: TransactionType.SPENT) }
            val selectedCategoriesState: MutableState<List<Category>> = remember { mutableStateOf(listOf()) }
            var selectedCategories: List<Category> by remember { selectedCategoriesState }
            var currentDate by viewModel.currentDate
            var currentBankCard by remember { accountState }
            val focusManager = LocalFocusManager.current
            androidx.compose.material3.Scaffold(
                topBar = {
                    Text(
                        "${if (transaction != null) "Modify" else "Add"} Transaction",
                        textAlign = TextAlign.Companion.Center,
                        modifier = Modifier.Companion.fillMaxWidth().background(BottomSheetDefaults.ContainerColor)
                            .padding(16.dp),
                        style = MaterialTheme.typography.titleLarge,
                    )
                },
                bottomBar = {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.Companion.End),
                        modifier = Modifier.Companion.fillMaxWidth().background(BottomSheetDefaults.ContainerColor)
                    ) {
                        TextButton(
                            onClick = {
                                LocalSheetManager.hide(coroutineScope)
                            },
                        ) {
                            Text("Close")
                        }
                        Spacer(Modifier.Companion.weight(1f))
                        Button(
                            onClick = {
                                LocalSheetManager.hide(coroutineScope)
                                dispatchIO {
                                    val transaction = Transaction(
                                        money = moneyText.toDouble(),
                                        description = descriptionText,
                                        type = type,
                                        date = currentDate,
                                        card_name = currentBankCard!!.name,
                                        id = transaction?.id ?: UUID.randomUUID()
                                    )
                                    if (existingTransaction == null) {
                                        transactionDao.insert(transaction)
                                        viewModel.fetchTransactions()
                                    } else {
                                        transactionDao.update(
                                            transaction
                                        )
                                        viewModel.fetchTransactions()
                                    }
                                    selectedCategoryDao.deleteByTransactionUUID(transaction.id)
                                    selectedCategoryDao.insertAll(
                                        selectedCategories.map {
                                            SelectedCategory(
                                                it.name, transaction.id
                                            )
                                        })
                                }
                            }) {
                            Text(if (transaction != null) "Modify" else "Add")
                        }
                    }
                },
                modifier = Modifier.Companion.background(BottomSheetDefaults.ContainerColor).padding(16.dp)
                    .fillMaxSize()
            ) { innerPadding ->
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.Companion.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.Companion.fillMaxSize().background(BottomSheetDefaults.ContainerColor)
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
                                    selectedCategoryDao.getByTransactionUUIDAsList(existingTransaction.id).mapNotNull {
                                        categories.find { category -> category.name == it.name }
                                    }
                            }
                        }
                    }

                    TextField(
                        value = moneyText, onValueChange = { oldInput ->
                            moneyText = moneyField(oldInput, moneyText).second
                        }, label = { Text("Money") }, keyboardOptions = KeyboardOptions.Companion.Default.copy(
                            keyboardType = KeyboardType.Companion.Decimal,
                            imeAction = ImeAction.Companion.Next
                        ), leadingIcon = { Text("£") }, singleLine = true, keyboardActions = KeyboardActions(
                            onNext = {
                                focusManager.moveFocus(FocusDirection.Companion.Next)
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
                        }, singleLine = true, keyboardOptions = KeyboardOptions.Companion.Default.copy(
                            imeAction = ImeAction.Companion.Next
                        ), keyboardActions = KeyboardActions(
                            onNext = {
                                focusManager.moveFocus(FocusDirection.Companion.Next)
                            }
                        )
                    )
                    RawCategoryDropdown(selectedCategoriesState) { categories ->
                        selectedCategories = categories
                    }
                }
            }
        }
    }
}