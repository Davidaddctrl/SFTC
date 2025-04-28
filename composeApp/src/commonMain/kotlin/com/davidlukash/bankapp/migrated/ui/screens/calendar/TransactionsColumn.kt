package com.davidlukash.bankapp.migrated.ui.screens.calendar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.lifecycle.viewmodel.compose.viewModel
import bankappcompose.composeapp.generated.resources.Res
import bankappcompose.composeapp.generated.resources.repeat
import com.davidlukash.bankapp.migrated.ViewModelFactory
import com.davidlukash.bankapp.migrated.database.RecurringType
import com.davidlukash.bankapp.migrated.database.TransactionType
import com.davidlukash.bankapp.migrated.database.entities.RecurringTransaction
import com.davidlukash.bankapp.migrated.database.entities.Transaction
import com.davidlukash.bankapp.migrated.ui.AddTransactionItem
import com.davidlukash.bankapp.migrated.ui.ItemPair
import com.davidlukash.bankapp.migrated.ui.TransactionItem
import com.davidlukash.bankapp.migrated.viewmodels.CalendarScreenViewModel
import org.jetbrains.compose.resources.vectorResource

@Composable
fun TransactionsColumn(
    typeFilter: (TransactionType) -> Boolean = { true },
    onInfoTransaction: (Transaction) -> Unit,
    onEditTransaction: (Transaction) -> Unit,
    onDeleteTransaction: (Transaction) -> Unit,
    onInfoRecurringTransaction: (RecurringTransaction) -> Unit,
    onEditRecurringTransaction: (RecurringTransaction) -> Unit,
    onDeleteRecurringTransaction: (RecurringTransaction) -> Unit,
    onAddTransaction: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel: CalendarScreenViewModel = viewModel(factory = ViewModelFactory)
    val transactions by remember { viewModel.transactionsFlow }.collectAsState(emptyList())
    val recurringTransactions by remember { viewModel.recurringTransactionsFlow }.collectAsState(emptyList())
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier
    ) {
        items(transactions.filter { typeFilter(it.type) }, key = { it.id }) { transaction ->
            TransactionCard(
                onClick = { onInfoTransaction(transaction) },
            ) {
                TransactionContent(
                    transaction,
                    onEditTransaction,
                    onDeleteTransaction,
                )
            }
        }

        items(recurringTransactions.filter { typeFilter(it.type) }, key = { it.id }) { transaction ->
            TransactionCard(
                onClick = { onInfoRecurringTransaction(transaction) },
            ) {
                RecurringTransactionContent(
                    transaction,
                    onEditRecurringTransaction,
                    onDeleteRecurringTransaction,
                )
            }
        }

        item {
            AddTransactionItem {
                onAddTransaction()
            }
        }
    }
}