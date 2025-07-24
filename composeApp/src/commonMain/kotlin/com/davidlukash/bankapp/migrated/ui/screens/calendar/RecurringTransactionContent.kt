package com.davidlukash.bankapp.migrated.ui.screens.calendar

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import bankappcompose.composeapp.generated.resources.Res
import bankappcompose.composeapp.generated.resources.repeat
import bankappcompose.composeapp.generated.resources.stop_circle
import com.davidlukash.bankapp.migrated.ViewModelFactory
import com.davidlukash.bankapp.migrated.database.RecurringType
import com.davidlukash.bankapp.migrated.database.entities.RecurringTransaction
import com.davidlukash.bankapp.migrated.ui.ItemPair
import com.davidlukash.bankapp.migrated.ui.TransactionItem
import com.davidlukash.bankapp.migrated.ui.moreInfoDateFormat
import com.davidlukash.bankapp.migrated.viewmodels.CalendarScreenViewModel
import org.jetbrains.compose.resources.vectorResource

@Composable
fun RecurringTransactionContent(
    transaction: RecurringTransaction,
    onEditRecurringTransaction: (RecurringTransaction) -> Unit,
    onDeleteRecurringTransaction: (RecurringTransaction) -> Unit,
    onInfoRecurringTransaction: (RecurringTransaction) -> Unit,
) {
    val viewModel: CalendarScreenViewModel = viewModel(factory = ViewModelFactory)
    val categories by viewModel.fetchRecurringCategories(transaction).collectAsState(emptyList())
    val currentDate by viewModel.currentDate.collectAsState()
    val override by viewModel.getOverrideFlowByUUIDAndDate(transaction.id, currentDate).collectAsState(initial = null)
    val enabled = override?.enabled != false
    val extraView: MutableList<ItemPair> = mutableListOf()

    categories.forEach { category ->
        extraView.add(
            ItemPair(
                {
                    Surface(
                        modifier = Modifier.size(16.dp),
                        shape = CircleShape,
                        color = category.color.copy(alpha = if (enabled) 1f else 0.5f)
                    ) {}
                },
                {
                    Text(category.name)
                }
            )
        )
    }

    extraView.add(
        ItemPair(
            {
                Icon(
                    imageVector = vectorResource(Res.drawable.repeat),
                    contentDescription = "repeat",
                    modifier = Modifier.size(16.dp),
                )
            },
            {
                Text(
                    RecurringType.toWords(
                        transaction.recurring_type,
                        transaction.date
                    )
                )
            }
        )
    )

    if (transaction.end_date_enabled) {
        extraView.add(
            ItemPair(
                {
                    Icon(
                        imageVector = vectorResource(Res.drawable.stop_circle),
                        contentDescription = "stop",
                        modifier = Modifier.size(16.dp),
                    )
                },
                {
                    Text(moreInfoDateFormat.format(transaction.date))
                }
            )
        )
    }

    if (!enabled) {
        extraView.add(
            ItemPair(
                {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "disabled",
                        modifier = Modifier.size(16.dp),
                    )
                },
                {
                    Text("Disabled")
                }
            )
        )
    }

    TransactionItem(
        transaction.description,
        transaction.money,
        transaction.type,
        extraView,
        enabled = enabled,
        onDelete = {
            onDeleteRecurringTransaction(transaction)
        },
        onEdit = {
            onEditRecurringTransaction(transaction)
        },
        onInfo = {
            onInfoRecurringTransaction(transaction)
        }
    )
}