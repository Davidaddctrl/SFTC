package com.davidlukash.bankapp.migrated.ui.screens.calendar.sheet

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Indication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.onClick
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import com.davidlukash.bankapp.migrated.database.TransactionType
import com.davidlukash.bankapp.migrated.database.entities.Category
import com.davidlukash.bankapp.migrated.database.entities.Transaction
import com.davidlukash.bankapp.migrated.ui.BottomSheetLayout
import com.davidlukash.bankapp.migrated.ui.input.CheckboxDropdown
import com.davidlukash.bankapp.migrated.ui.input.DatePickerField
import com.davidlukash.bankapp.migrated.ui.input.SeperatedDatePicker
import com.davidlukash.bankapp.migrated.viewmodels.CalendarScreenViewModel
import com.davidlukash.bankapp.migrated.viewmodels.GlobalViewModel
import kotlinx.coroutines.launch
import java.util.*

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
fun TransactionEditCreateDrawer(
    transaction: Transaction?,
    scaffoldState: BottomSheetScaffoldState,
    startingType: TransactionType = TransactionType.SPENT,
) {
    var currentKey by remember { mutableStateOf(0) }
    LaunchedEffect(Unit) {
        currentKey += 1
    }
    //TODO: Abstract the view model then globalise TransactionsEditCreateDrawer
    key(transaction, startingType) {
        val viewModel: CalendarScreenViewModel = viewModel(factory = ViewModelFactory)
        val globalViewModel: GlobalViewModel = viewModel(factory = ViewModelFactory)
        val initialSelectedCategories by
        if (transaction != null)
            viewModel.fetchCategories(transaction).collectAsState(emptyList())
        else mutableStateOf(emptyList<Category>())
        var selectedCategories by remember(initialSelectedCategories) { mutableStateOf(initialSelectedCategories) }
        val allCategories by viewModel.allCategoriesFlow.collectAsState(emptyList())
        var currentDate by mutableStateOf(
            transaction?.date ?: viewModel.currentDate.value
        )
        val allAccounts by viewModel.allAccountsFlow.collectAsState(emptyList())
        var currentAccountName by remember {
            mutableStateOf(
                transaction?.card_name ?: globalViewModel.currentAccountNameState.value ?: allAccounts.first().name
            )
        }
        val coroutineScope = rememberCoroutineScope()
        var moneyText by remember { mutableStateOf(format(transaction?.money ?: 0.0)) }
        var type by remember { mutableStateOf(transaction?.type ?: startingType) }
        var description by remember { mutableStateOf(transaction?.description ?: "") }
        var notes by remember { mutableStateOf(transaction?.notes ?: "") }
        val titleFocusRequester = remember { FocusRequester() }
        val moneyFocusRequester = remember { FocusRequester() }
        val notesFocusRequester = remember { FocusRequester() }
        val categoryFocusRequester = remember { FocusRequester() }
        BottomSheetLayout(
            topBar = {
                Text(
                    "Edit", textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            buttons = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.End
                ) {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    IconButton(
                        onClick = {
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
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            Column(
                modifier = Modifier.fillMaxSize().weight(1f).verticalScroll(rememberScrollState()).clickable(
                    indication = object : Indication {

                    },
                    interactionSource = remember { MutableInteractionSource() },
                ) {
                    notesFocusRequester.freeFocus()
                },
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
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
                DatePickerField(currentDate, "Transaction Date", modifier = Modifier.fillMaxWidth()) { currentDate = it }
            }
        }
    }
}
