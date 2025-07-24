package com.davidlukash.bankapp.migrated.ui.screens.calendar

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.lifecycle.viewmodel.compose.viewModel
import com.davidlukash.bankapp.migrated.ViewModelFactory
import com.davidlukash.bankapp.migrated.database.entities.Transaction
import com.davidlukash.bankapp.migrated.ui.ItemPair
import com.davidlukash.bankapp.migrated.ui.TransactionItem
import com.davidlukash.bankapp.migrated.viewmodels.CalendarScreenViewModel

@Composable
fun TransactionContent(
    transaction: Transaction,
    onEditTransaction: (Transaction) -> Unit,
    onDeleteTransaction: (Transaction) -> Unit,
    onInfoTransaction: (Transaction) -> Unit,
) {
    val viewModel: CalendarScreenViewModel = viewModel(factory = ViewModelFactory)
    val categories by viewModel.fetchCategories(transaction).collectAsState(emptyList())
    val extraView: MutableList<ItemPair> = mutableListOf()

    categories.forEach { category ->
        extraView.add(
            ItemPair(
                {
                    Surface(
                        modifier = Modifier.size(16.dp),
                        shape = CircleShape,
                        color = category.color
                    ) {}
                },
                {
                    Text(category.name)
                }
            )
        )
    }

    TransactionItem(
        transaction.description,
        transaction.money,
        transaction.type,
        extraView,
        onDelete = {
            onDeleteTransaction(transaction)
        },
        onEdit = {
            onEditTransaction(transaction)
        },
        onInfo = {
            onInfoTransaction(transaction)
        }
    )
}