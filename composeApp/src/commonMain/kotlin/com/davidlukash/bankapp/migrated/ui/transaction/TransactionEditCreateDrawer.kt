package com.davidlukash.bankapp.migrated.ui.transaction

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Done
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.davidlukash.bankapp.format
import com.davidlukash.bankapp.migrated.ViewModelFactory
import com.davidlukash.bankapp.migrated.database.RecurringType
import com.davidlukash.bankapp.migrated.database.TransactionType
import com.davidlukash.bankapp.migrated.database.entities.Category
import com.davidlukash.bankapp.migrated.database.entities.RecurringTransaction
import com.davidlukash.bankapp.migrated.database.entities.Transaction
import com.davidlukash.bankapp.migrated.ui.BottomSheetLayout
import com.davidlukash.bankapp.migrated.ui.input.CheckboxDropdown
import com.davidlukash.bankapp.migrated.viewmodels.AbstractTransactionHandlerViewModel
import com.davidlukash.bankapp.migrated.viewmodels.GlobalViewModel
import kotlinx.coroutines.launch
import java.util.*

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
fun TransactionEditCreateDrawer(
    viewModel: AbstractTransactionHandlerViewModel,
    transaction: Transaction?,
    recurringTransaction: RecurringTransaction?,
    scaffoldState: BottomSheetScaffoldState,
    startingType: TransactionType = TransactionType.SPENT,
) {
    var currentKey by remember { mutableStateOf(0) }
    LaunchedEffect(Unit) {
        currentKey += 1
    }
    key(transaction, recurringTransaction, startingType) {
        val globalViewModel: GlobalViewModel = viewModel(factory = ViewModelFactory)
        val initialSelectedCategories by
        if (transaction != null)
            viewModel.fetchCategories(transaction).collectAsState(emptyList())
        else if (recurringTransaction != null)
            viewModel.fetchRecurringCategories(recurringTransaction).collectAsState(emptyList())
        else mutableStateOf(emptyList<Category>())

        var selectedCategories by remember(initialSelectedCategories) { mutableStateOf(initialSelectedCategories) }
        val allCategories by viewModel.allCategoriesFlow.collectAsState(emptyList())
        var currentDate by mutableStateOf(
            transaction?.date ?: recurringTransaction?.date ?: viewModel.currentDate.value
        )
        val allAccounts by viewModel.allAccountsFlow.collectAsState(emptyList())
        var currentAccountName by remember {
            mutableStateOf(
                transaction?.card_name ?: recurringTransaction?.card_name
                ?: globalViewModel.currentAccountNameState.value ?: allAccounts.first().name
            )
        }
        val coroutineScope = rememberCoroutineScope()
        var moneyText by remember { mutableStateOf(format(transaction?.money ?: recurringTransaction?.money ?: 0.0)) }
        var type by remember { mutableStateOf(transaction?.type ?: recurringTransaction?.type ?: startingType) }
        var description by remember {
            mutableStateOf(
                transaction?.description ?: recurringTransaction?.description ?: ""
            )
        }
        var notes by remember { mutableStateOf(transaction?.notes ?: recurringTransaction?.notes ?: "") }
        val titleFocusRequester = remember { FocusRequester() }
        val moneyFocusRequester = remember { FocusRequester() }
        val notesFocusRequester = remember { FocusRequester() }
        val categoryFocusRequester = remember { FocusRequester() }
        var moreExpanded by remember { mutableStateOf(false) }
        var isRecurring by remember { mutableStateOf(recurringTransaction != null) }
        var endDateEnabled by remember { mutableStateOf(recurringTransaction?.end_date_enabled == true) }
        var endDate by remember { mutableStateOf(recurringTransaction?.end_date ?: currentDate) }
        var recurringType by remember { mutableStateOf(recurringTransaction?.recurring_type ?: RecurringType.WOW) }

        BottomSheetLayout(
            topBar = {
                Text(
                    if (transaction != null || recurringTransaction != null) "Edit" else "Create",
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            buttons = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.End
                ) {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    FilledIconButton(
                        onClick = {
                            if (!isRecurring) {
                                recurringTransaction?.let { viewModel.deleteTransaction(it) }
                                viewModel.updateCreateTransaction(
                                    uuid = transaction?.id ?: UUID.randomUUID(),
                                    money = moneyText.toDoubleOrNull() ?: 0.0,
                                    description = description,
                                    type = type,
                                    date = currentDate,
                                    accountName = currentAccountName,
                                    notes = notes,
                                    selectedCategories = selectedCategories,
                                )
                            } else {
                                transaction?.let { viewModel.deleteTransaction(it) }
                                viewModel.updateCreateTransaction(
                                    uuid = recurringTransaction?.id ?: UUID.randomUUID(),
                                    money = moneyText.toDoubleOrNull() ?: 0.0,
                                    description = description,
                                    type = type,
                                    date = currentDate,
                                    accountName = currentAccountName,
                                    notes = notes,
                                    selectedCategories = selectedCategories,
                                    recurringType = recurringType,
                                    endDate = endDate,
                                    endDateEnabled = endDateEnabled,
                                )
                            }
                            coroutineScope.launch {
                                scaffoldState.bottomSheetState.hide()
                            }
                        }
                    ) {
                        Icon(
                            Icons.Filled.Done,
                            contentDescription = "Done"
                        )
                    }
                }
            },
            contentSpacing = 0.dp
        ) {
            HorizontalDivider()
            AccountSelection(
                allAccounts = allAccounts,
                currentAccountName = currentAccountName,
            ) {
                currentAccountName = it
                titleFocusRequester.requestFocus()
            }
            HorizontalDivider()
            Spacer(modifier = Modifier.height(8.dp))
            AnimatedVisibility(
                moreExpanded,
                enter = slideInVertically() + fadeIn(),
                exit = slideOutVertically() + fadeOut()
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TitleField(
                        description,
                        setDescription = { description = it },
                        focusRequester = titleFocusRequester,
                        modifier = Modifier.weight(1f),
                        onNext = {
                            moneyFocusRequester.requestFocus()
                        })
                    MoneyField(
                        moneyText,
                        { moneyText = it },
                        type,
                        { type = it },
                        focusRequester = moneyFocusRequester,
                        modifier = Modifier.weight(1f),
                        onNext = {
                            notesFocusRequester.requestFocus()
                        }
                    )
                }
            }
            AnimatedVisibility(
                !moreExpanded,
                enter = slideInVertically() + fadeIn(),
                exit = slideOutVertically() + fadeOut()
            ) {
                Column {
                    TitleField(
                        description,
                        setDescription = { description = it },
                        focusRequester = titleFocusRequester,
                        onNext = {
                            moneyFocusRequester.requestFocus()
                        })
                    Spacer(modifier = Modifier.height(8.dp))
                    MoneyField(
                        moneyText,
                        { moneyText = it },
                        type,
                        { type = it },
                        focusRequester = moneyFocusRequester,
                        onNext = {
                            notesFocusRequester.requestFocus()
                        }
                    )
                }
            }
            AnimatedVisibility(
                !moreExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column {
                    Spacer(modifier = Modifier.height(8.dp))
                    NotesField(
                        notes,
                        focusRequester = notesFocusRequester,
                        setNotes = { notes = it },
                        onNext = {
                            notesFocusRequester.freeFocus()
                            categoryFocusRequester.requestFocus()
                        }
                    )
                }
            }
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            Column(
                modifier = Modifier.fillMaxSize().weight(1f).verticalScroll(rememberScrollState()).clickable(
                    indication = object : Indication {

                    },
                    interactionSource = remember { MutableInteractionSource() },
                ) {
                    if (!moreExpanded)
                        notesFocusRequester.freeFocus()
                },
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                AnimatedVisibility(
                    !moreExpanded,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    CheckboxDropdown(
                        selectedCategories,
                        allCategories,
                        setSelectedCategory = { category, selected ->
                            if (selected) {
                                if (!selectedCategories.contains(category))
                                    selectedCategories = selectedCategories + category
                            } else {
                                if (selectedCategories.contains(category))
                                    selectedCategories = selectedCategories - category
                            }
                        },
                        createCategory = {
                            viewModel.createUpdateCategory(it)
                        },
                        changeCategoryColor = { category, color ->
                            viewModel.createUpdateCategory(
                                category.copy(color = color)
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        focusRequester = categoryFocusRequester
                    )
                }
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    MoreEditContent(
                        moreExpanded = moreExpanded,
                        setExpanded = { moreExpanded = it },
                        currentDate = currentDate,
                        setCurrentDate = { currentDate = it },
                        isRecurring = isRecurring,
                        setIsRecurring = { isRecurring = it },
                        recurringType = recurringType,
                        setRecurringType = { recurringType = it },
                        endDateEnabled = endDateEnabled,
                        setEndDateEnabled = { endDateEnabled = it },
                        endDate = endDate,
                        setEndDate = { endDate = it },
                    )
                }
            }
        }
    }
}
