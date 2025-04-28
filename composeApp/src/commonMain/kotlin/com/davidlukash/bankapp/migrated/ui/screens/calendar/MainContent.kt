package com.davidlukash.bankapp.migrated.ui.screens.calendar

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.material3.windowsizeclass.WindowHeightSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.davidlukash.bankapp.migrated.ViewModelFactory
import com.davidlukash.bankapp.migrated.database.TransactionType
import com.davidlukash.bankapp.migrated.ui.LocalWindowSizeClass
import com.davidlukash.bankapp.migrated.ui.input.getSpecificGreen
import com.davidlukash.bankapp.migrated.ui.input.getSpecificRed
import com.davidlukash.bankapp.migrated.viewmodels.CalendarScreenViewModel


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainContent(innerPadding: PaddingValues, scaffoldState: BottomSheetScaffoldState) {
    val viewModel: CalendarScreenViewModel = viewModel(factory = ViewModelFactory)
    val windowSizeClass = LocalWindowSizeClass.current
    Column(
        modifier = Modifier.padding(innerPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
        TopTotalDisplay()
        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

        if (
            windowSizeClass.widthSizeClass != WindowWidthSizeClass.Expanded ||
            windowSizeClass.heightSizeClass != WindowHeightSizeClass.Expanded
        ) {
            TransactionsColumn(
                typeFilter = { true },
                onInfoTransaction = { },
                onEditTransaction = { },
                onDeleteTransaction = { },
                onInfoRecurringTransaction = { },
                onEditRecurringTransaction = { },
                onDeleteRecurringTransaction = { },
                onAddTransaction = { }
            )
        } else {
            Row(
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "Spent", modifier = Modifier.weight(1f), style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = getSpecificRed(),
                    textAlign = TextAlign.Center,
                )
                Text(
                    "Earned", modifier = Modifier.weight(1f), style = MaterialTheme.typography.headlineMedium.copy(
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
                    onInfoTransaction = { },
                    onEditTransaction = { },
                    onDeleteTransaction = { },
                    onInfoRecurringTransaction = { },
                    onEditRecurringTransaction = { },
                    onDeleteRecurringTransaction = { },
                    onAddTransaction = { },
                    modifier = Modifier.weight(1f).padding(horizontal = 16.dp)
                )
                VerticalDivider()
                TransactionsColumn(
                    typeFilter = { it == TransactionType.EARNED },
                    onInfoTransaction = { },
                    onEditTransaction = { },
                    onDeleteTransaction = { },
                    onInfoRecurringTransaction = { },
                    onEditRecurringTransaction = { },
                    onDeleteRecurringTransaction = { },
                    onAddTransaction = { },
                    modifier = Modifier.weight(1f).padding(horizontal = 16.dp)
                )
            }
        }
    }
}