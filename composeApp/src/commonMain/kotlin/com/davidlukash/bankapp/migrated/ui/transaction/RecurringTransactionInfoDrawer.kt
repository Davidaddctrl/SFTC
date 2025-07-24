package com.davidlukash.bankapp.migrated.ui.transaction

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import bankappcompose.composeapp.generated.resources.Res
import bankappcompose.composeapp.generated.resources.repeat
import bankappcompose.composeapp.generated.resources.stop_circle
import com.davidlukash.bankapp.formatMoney
import com.davidlukash.bankapp.migrated.database.RecurringType
import com.davidlukash.bankapp.migrated.database.TransactionType
import com.davidlukash.bankapp.migrated.database.entities.RecurringTransaction
import com.davidlukash.bankapp.migrated.ui.BottomSheetLayout
import com.davidlukash.bankapp.migrated.ui.input.getSpecificGreen
import com.davidlukash.bankapp.migrated.ui.input.getSpecificRed
import com.davidlukash.bankapp.migrated.viewmodels.AbstractTransactionHandlerViewModel
import org.jetbrains.compose.resources.vectorResource

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TransactionInfoDrawer(
    viewModel: AbstractTransactionHandlerViewModel,
    recurringTransaction: RecurringTransaction,
) {
    val selectedCategories by viewModel.fetchRecurringCategories(recurringTransaction).collectAsState(emptyList())
    BottomSheetLayout(
        contentSpacing = 8.dp,
        topBar = {
            Text(
                "Information", textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        },
        buttons = {
            IconButton(
                onClick = {
                    viewModel.setCurrentDrawer(
                        AbstractTransactionHandlerViewModel.CurrentDrawer.EDIT_TRANSACTION,
                        recurringTransaction,
                    )
                }
            ) {
                Icon(
                    Icons.Filled.Edit,
                    contentDescription = "Edit"
                )
            }
        }
    ) {
        val money = recurringTransaction.money
        val type = recurringTransaction.type
        val description = recurringTransaction.description
        val account by viewModel.getAccountFlowByName(recurringTransaction.card_name).collectAsState(null)
        account?.let { account ->
            HorizontalDivider()
            val backgroundColor: Color = Color.Transparent
            val contentColor: Color = account.color
            Surface(
                color = backgroundColor,
                shape = CircleShape,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 2.dp, horizontal = 8.dp)
                ) {
                    Text(
                        account.name, color = contentColor, style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            }
        }
        HorizontalDivider()
        Text(
            description, style = MaterialTheme.typography.headlineLarge.copy(
                fontWeight = FontWeight.Medium,
            ), modifier = Modifier.fillMaxWidth().padding(8.dp)
        )
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.weight(1f).widthIn(min = BottomSheetDefaults.SheetMaxWidth / 3).fillMaxRowHeight(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    formatMoney(money),
                    color = if (type == TransactionType.SPENT) getSpecificRed() else getSpecificGreen(),
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.Medium,
                    ),
                    modifier = Modifier.padding(8.dp).fillMaxWidth().weight(1f)
                )
                Icon(
                    Icons.Filled.ArrowDropDown,
                    null,
                    Modifier.rotate(
                        if (
                            type == TransactionType.EARNED
                        ) 180f else 0f
                    ).size(24.dp),
                    tint = if (type == TransactionType.SPENT) getSpecificRed() else getSpecificGreen()
                )
            }
            Surface(
                modifier = Modifier.weight(1f).fillMaxWidth().fillMaxRowHeight()
                    .height(MaterialTheme.typography.headlineLarge.fontSize.value.dp * 3)
                    .weight(1f).widthIn(min = BottomSheetDefaults.SheetMaxWidth / 3),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                shape = RoundedCornerShape(16.dp)
            ) {
                val notes =
                    if (recurringTransaction.notes.isNotBlank() == true) {
                        recurringTransaction.notes
                    } else "No Notes"
                Text(
                    notes,
                    modifier = Modifier.padding(8.dp),
                    color = LocalContentColor.current.copy(
                        alpha = if (recurringTransaction.notes.isNotBlank() == true) 1f else 0.25f
                    )
                )
            }
        }
        HorizontalDivider()
        LazyColumn(
            modifier = Modifier.fillMaxSize()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(selectedCategories, key = { Pair(it.color, it.name) }) { category ->
                Row {
                    Surface(
                        modifier = Modifier.size(28.dp),
                        color = category.color,
                        shape = CircleShape,
                    ) {}
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        category.name,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontWeight = FontWeight.SemiBold,
                        ),
                    )
                }
            }
            item {
                Row {
                    Icon(
                        imageVector = Icons.Default.DateRange,
                        contentDescription = null,
                        modifier = Modifier.size(28.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        _root_ide_package_.com.davidlukash.bankapp.migrated.ui.moreInfoDateFormat.format(
                            recurringTransaction.date
                        ),
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontWeight = FontWeight.SemiBold,
                        ),
                    )
                }
            }
            item {
                Row {
                    Icon(
                        imageVector = vectorResource(Res.drawable.repeat),
                        contentDescription = null,
                        modifier = Modifier.size(28.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "Repeats ${
                            RecurringType.toWords(
                                recurringTransaction.recurring_type,
                                recurringTransaction.date
                            )
                        }",
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontWeight = FontWeight.SemiBold,
                        ),
                    )
                }
            }
            if (recurringTransaction.end_date_enabled) {
                item {
                    Row {
                        Icon(
                            imageVector = vectorResource(Res.drawable.stop_circle),
                            contentDescription = null,
                            modifier = Modifier.size(28.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "Ends On ${
                                _root_ide_package_.com.davidlukash.bankapp.migrated.ui.moreInfoDateFormat.format(
                                    recurringTransaction.date
                                )
                            }",
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontWeight = FontWeight.SemiBold,
                            ),
                        )
                    }
                }
            }
        }
        HorizontalDivider()
    }
}