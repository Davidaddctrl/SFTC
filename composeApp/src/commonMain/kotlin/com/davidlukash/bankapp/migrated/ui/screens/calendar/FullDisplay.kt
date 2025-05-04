package com.davidlukash.bankapp.migrated.ui.screens.calendar

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.windowsizeclass.WindowHeightSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.davidlukash.bankapp.migrated.database.TransactionType
import com.davidlukash.bankapp.migrated.database.entities.RecurringTransaction
import com.davidlukash.bankapp.migrated.database.entities.Transaction
import com.davidlukash.bankapp.migrated.ui.LocalWindowSizeClass
import com.davidlukash.bankapp.migrated.ui.input.getSpecificGreen
import com.davidlukash.bankapp.migrated.ui.input.getSpecificRed

@Composable
fun FullDisplay(
    onInfoTransaction: (Transaction) -> Unit,
    onEditTransaction: (Transaction) -> Unit,
    onDeleteTransaction: (Transaction) -> Unit,
    onInfoRecurringTransaction: (RecurringTransaction) -> Unit,
    onEditRecurringTransaction: (RecurringTransaction) -> Unit,
    onDeleteRecurringTransaction: (RecurringTransaction) -> Unit,
    onAddTransaction: (TransactionType?) -> Unit,
) {
    val windowSizeClass = LocalWindowSizeClass.current

    if (
        windowSizeClass.widthSizeClass != WindowWidthSizeClass.Expanded ||
        windowSizeClass.heightSizeClass != WindowHeightSizeClass.Expanded
    ) {
        TransactionsColumn(
            typeFilter = { true },
            onInfoTransaction =            onInfoTransaction,
            onEditTransaction =            onEditTransaction,
            onDeleteTransaction =          onDeleteTransaction,
            onInfoRecurringTransaction =   onInfoRecurringTransaction,
            onEditRecurringTransaction =   onEditRecurringTransaction,
            onDeleteRecurringTransaction = onDeleteRecurringTransaction,
            onAddTransaction = { onAddTransaction(null) },
        )
    } else {
        Row(
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                "Spent", modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.SemiBold
                ),
                color = getSpecificRed(),
                textAlign = TextAlign.Center,
            )
            Text(
                "Earned", modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.SemiBold
                ),
                color = getSpecificGreen(),
                textAlign = TextAlign.Center,
            )
        }
        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
        Row(
            modifier = Modifier.fillMaxWidth()
        ) {
            TransactionsColumn(
                typeFilter = { it == TransactionType.SPENT },
                onInfoTransaction =            onInfoTransaction,
                onEditTransaction =            onEditTransaction,
                onDeleteTransaction =          onDeleteTransaction,
                onInfoRecurringTransaction =   onInfoRecurringTransaction,
                onEditRecurringTransaction =   onEditRecurringTransaction,
                onDeleteRecurringTransaction = onDeleteRecurringTransaction,
                onAddTransaction =             { onAddTransaction(TransactionType.SPENT) },
                modifier = Modifier.weight(1f).padding(horizontal = 16.dp)
            )
            VerticalDivider()
            TransactionsColumn(
                typeFilter = { it == TransactionType.EARNED },
                onInfoTransaction =            onInfoTransaction,
                onEditTransaction =            onEditTransaction,
                onDeleteTransaction =          onDeleteTransaction,
                onInfoRecurringTransaction =   onInfoRecurringTransaction,
                onEditRecurringTransaction =   onEditRecurringTransaction,
                onDeleteRecurringTransaction = onDeleteRecurringTransaction,
                onAddTransaction =             { onAddTransaction(TransactionType.EARNED) },
                modifier = Modifier.weight(1f).padding(horizontal = 16.dp)
            )
        }
    }
}