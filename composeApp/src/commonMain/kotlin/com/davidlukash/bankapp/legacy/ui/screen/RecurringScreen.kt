package com.davidlukash.bankapp.legacy.ui.screen

import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.davidlukash.bankapp.legacy.ui.category.RawCategoryDropdown
import com.davidlukash.bankapp.legacy.ui.category.getSpecificGreen
import com.davidlukash.bankapp.legacy.ui.category.getSpecificRed
import com.davidlukash.bankapp.migrated.database.entities.Category
import com.davidlukash.bankapp.migrated.database.entities.RecurringOverride
import com.davidlukash.bankapp.migrated.database.entities.RecurringTransaction
import com.davidlukash.bankapp.migrated.database.RecurringType
import com.davidlukash.bankapp.migrated.database.entities.SelectedRecurringCategory
import com.davidlukash.bankapp.migrated.database.TransactionType
import com.davidlukash.bankapp.legacy.categoryDao
import com.davidlukash.bankapp.legacy.dateFormat
import com.davidlukash.bankapp.legacy.dispatchIO
import com.davidlukash.bankapp.format
import com.davidlukash.bankapp.formatMoney
import com.davidlukash.bankapp.isDarkTheme
import com.davidlukash.bankapp.legacy.recurringOverrideDao
import com.davidlukash.bankapp.legacy.recurringTransactionDao
import com.davidlukash.bankapp.legacy.selectedRecurringCategoryDao
import com.davidlukash.bankapp.legacy.ui.accountState
import com.davidlukash.bankapp.legacy.ui.input.DropdownSelection
import com.davidlukash.bankapp.legacy.ui.input.datepicker.DatePickerField
import com.davidlukash.bankapp.legacy.ui.input.moneyField
import com.davidlukash.bankapp.legacy.ui.item.ListItem
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import java.util.*
import kotlin.collections.find
import kotlin.collections.forEach

object RecurringScreen : Screen("RecurringScreen") {
    @OptIn(ExperimentalLayoutApi::class)
    @Composable
    fun RecurringTransactionItem(transaction: RecurringTransaction) {
        val categories by remember { categoryDao.getAll() }.collectAsState(initial = emptyList())
        val selectedCategories by remember {
            selectedRecurringCategoryDao
                .getByTransactionUUID(transaction.id)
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
                        color = if (transaction.type == TransactionType.SPENT) getSpecificRed() else getSpecificGreen(),
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Normal,
                        )
                    )
                    Icon(
                        Icons.Filled.ArrowDropDown,
                        null,
                        Modifier.rotate(
                            if (
                                transaction.type == TransactionType.EARNED
                            ) 180f else 0f
                        ).size(24.dp),
                        tint = if (transaction.type == TransactionType.SPENT) getSpecificRed() else getSpecificGreen()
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
                                        LocalAlertManager.close()
                                        dispatchIO {
                                            recurringTransactionDao.delete(transaction)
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
                                openRecurringSheet(
                                    transaction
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
                                RecurringType.Companion.toWords(transaction.recurring_type, transaction.date),
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Normal
                                )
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
                                shape = RoundedCornerShape(3.dp)
                            ) {}
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                category.name,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Normal
                                ),
                                modifier = Modifier,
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
    suspend fun openRecurringSheet(existingTransaction: RecurringTransaction? = null) {
        LocalSheetManager.show {
            val stepState = remember { mutableStateOf(0) }
            var step by stepState
            var finishFunction: () -> RecurringOptions? by remember { mutableStateOf({ null }) }
            var bankCard by remember { accountState }
            val coroutineScope = rememberCoroutineScope()
            Scaffold(
                topBar = {
                    Text(
                        "${if (existingTransaction != null) "Modify" else "Add"} Repeating Transaction",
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
                            Text("Cancel")
                        }
                        Spacer(Modifier.weight(1f))
                        if (step == 0) {
                            Button(
                                onClick = {
                                    step = 1
                                }
                            ) {
                                Text("Next Step")
                            }
                        } else {
                            Button(
                                onClick = {
                                    step = 0
                                }
                            ) {
                                Text("Previous Step")
                            }
                            Button(
                                onClick = {
                                    LocalSheetManager.hide(coroutineScope)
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
                                                card_name = bankCard?.name!!,
                                                id = existingTransaction?.id ?: UUID.randomUUID(),
                                            )
                                            recurringTransactionDao.insert(transaction)
                                            val overrides = recurringOverrideDao.getByTransactionUUID(transaction.id)
                                            val waitingToBeDeleted = mutableSetOf<RecurringOverride>()
                                            overrides.forEach { override ->
                                                if (transaction.end_date_enabled) {
                                                    if (override.date > transaction.end_date) {
                                                        waitingToBeDeleted.add(override)
                                                        return@forEach
                                                    }
                                                }
                                                if (override.date < transaction.date) {
                                                    waitingToBeDeleted.add(override)
                                                    return@forEach
                                                }
                                                if (!RecurringType.Companion.isMatchingRecurringType(
                                                        transaction.recurring_type,
                                                        transaction.date,
                                                        override.date
                                                    )
                                                ) {
                                                    waitingToBeDeleted.add(override)
                                                }
                                            }
                                            recurringOverrideDao.delete(
                                                waitingToBeDeleted.toList()
                                            )
                                            selectedRecurringCategoryDao.deleteByTransactionUUID(transaction.id)
                                            selectedRecurringCategoryDao.insertAll(
                                                selectedCategories.map {
                                                    SelectedRecurringCategory(
                                                        it.name, transaction.id
                                                    )
                                                }
                                            )
                                        }
                                    }
                                }
                            ) {
                                Text(if (existingTransaction != null) "Modify" else "Add")
                            }
                        }
                    }
                },
                modifier = Modifier.background(BottomSheetDefaults.ContainerColor).padding(16.dp)
            ) { innerPadding ->
                Column(
                    modifier = Modifier.padding(innerPadding).fillMaxSize()
                        .background(BottomSheetDefaults.ContainerColor)
                ) {
                    finishFunction = RecurringMenu(stepState, existingTransaction)
                }
            }
        }
    }

    data class RecurringOptions(
        val money: Double,
        val description: String,
        val type: TransactionType,
        val date: LocalDate,
        val selectedCategories: List<Category>,
        val recurringType: RecurringType,
        val endDateEnabled: Boolean,
        val endDate: LocalDate,
    )

    @OptIn(ExperimentalLayoutApi::class, ExperimentalAnimationApi::class, ExperimentalMaterial3Api::class)
    @Composable
    fun RecurringMenu(
        stepState: MutableState<Int>,
        existingTransaction: RecurringTransaction? = null,
    ): () -> RecurringOptions {
        var step by stepState
        var moneyText by remember { mutableStateOf(format(0.0)) }
        var descriptionText by remember { mutableStateOf("") }
        var type by remember { mutableStateOf(TransactionType.SPENT) }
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
        val focusManager = LocalFocusManager.current

        fun calculateMap(map: SnapshotStateMap<String, RecurringType>) {
            map.clear()
            map[RecurringType.Companion.toWords(RecurringType.WOW, date)] = RecurringType.WOW
            map[RecurringType.Companion.toWords(RecurringType.MONW, date)] = RecurringType.MONW
            map[RecurringType.Companion.toWords(RecurringType.MOND, date)] = RecurringType.MOND
            map[RecurringType.Companion.toWords(RecurringType.AOD, date)] = RecurringType.AOD
        }

        var dropdownMap = remember {
            val map = mutableStateMapOf<String, RecurringType>()
            calculateMap(map)
            map
        }

        LaunchedEffect(Unit) {
            step = 0
            moneyText = format(existingTransaction?.money ?: 0.0)
            descriptionText = existingTransaction?.description ?: "None"
            type = existingTransaction?.type ?: TransactionType.SPENT
            date = existingTransaction?.date ?: Clock.System.now().toLocalDateTime(
                TimeZone.currentSystemDefault()
            ).date
            recurringType = existingTransaction?.recurring_type ?: RecurringType.WOW
            endDateEnabled = existingTransaction?.end_date_enabled == true
            endDate = existingTransaction?.end_date ?: Clock.System.now().toLocalDateTime(
                TimeZone.currentSystemDefault()
            ).date
            selectedCategories = listOf()
            existingTransaction?.let {
                dispatchIO {
                    val categories = categoryDao.getAllAsList()
                    selectedCategories =
                        selectedRecurringCategoryDao.getByTransactionUUIDAsList(existingTransaction.id).mapNotNull {
                            categories.find { category -> category.name == it.name }
                        }
                }
            }
            calculateMap(dropdownMap)
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxWidth().background(BottomSheetDefaults.ContainerColor)
        ) {
            if (step == 0) {
                TextField(
                    value = moneyText, onValueChange = { oldInput ->
                        // Allow only valid decimal input
                        val (money, _) = moneyField(oldInput, moneyText)
                        moneyText = format(money)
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
                        "Spent" to TransactionType.SPENT,
                        "Earned" to TransactionType.EARNED
                    ), type
                ) { option ->
                    type = option
                }
                TextField(
                    value = descriptionText, label = { Text("Description") }, onValueChange = { value ->
                        descriptionText = value
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions.Default.copy(
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = {
                            focusManager.moveFocus(FocusDirection.Next)
                        }
                    )
                )
                RawCategoryDropdown(selectedCategoriesState) { categories ->
                    selectedCategories = categories
                }
            } else if (step == 1) {
                DatePickerField(date, "Start Date") {
                    date = it
                    calculateMap(dropdownMap)
                }
                DropdownSelection("Repeating Type", dropdownMap, recurringType) { option ->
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
                    DatePickerField(
                        endDate, "End Date", iconEnabled = endDateEnabled,
                        fieldEnabled = endDateEnabled
                    ) { date ->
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

    @OptIn(ExperimentalMaterial3Api::class)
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

        val recurringTransactions by remember { recurringTransactionDao.getByCardName(bankCard!!.name) }.collectAsState(
            emptyList()
        )
        val scrollState = rememberLazyListState()
        val coroutineScope = rememberCoroutineScope()
        Scaffold(
            floatingActionButton = {
                ExtendedFloatingActionButton(
                    onClick = {
                        coroutineScope.launch {
                            openRecurringSheet()
                        }
                    },
                    icon = {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "Add")
                    },
                    text = {
                        Text("Add Repeating Transaction")
                    }
                )
            },
            topBar = {
                Column(
                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Top
                ) {
                    Text(
                        "Repeating Transactions of ${bankCard!!.name}",
                        style = MaterialTheme.typography.titleLarge,
                        textAlign = TextAlign.Center
                    )
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier.padding(innerPadding),
                horizontalAlignment = Alignment.End
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp).weight(1f),
                    state = scrollState
                ) {
                    items(recurringTransactions, key = {
                        it.id.toString()
                    }) { transaction ->
                        ListItem {
                            RecurringTransactionItem(transaction)
                        }
                        Spacer(Modifier.height(16.dp))
                    }
                    if (scrollState.canScrollBackward)
                        item {
                            Box(modifier = Modifier.fillMaxWidth().height(90.dp))
                        }
                }
            }
        }
    }
}