package com.davidlukash.bankapp.legacy.ui.item

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyHorizontalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.davidlukash.bankapp.legacy.ui.category.getSpecificGreen
import com.davidlukash.bankapp.legacy.ui.category.getSpecificRed
import com.davidlukash.bankapp.migrated.database.TransactionType
import com.davidlukash.bankapp.formatMoney

typealias ItemPair = Pair<@Composable (() -> Unit)?, @Composable () -> Unit>

@Composable
fun TransactionItem(
    description: String, money: Double, type: TransactionType,
    itemsList: List<ItemPair>,
    hasDelete: Boolean = true,
    onDelete: () -> Unit = {},
    onEdit: () -> Unit
) {
    Row(
        modifier = Modifier
            .height(90.dp)
            .heightIn(max = 90.dp)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(description)
            Row(
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    formatMoney(money),
                    color = if (type == TransactionType.SPENT) getSpecificRed() else getSpecificGreen(),
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Normal,
                    )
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
            Row(
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (hasDelete)
                    IconButton(
                        onClick = {
                            onDelete()
                        },
                        modifier = Modifier.size(28.dp).offset(x = (-4).dp)
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null)
                    }

                IconButton(
                    onClick = {
                        onEdit()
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
                items(itemsList) { (icon, content) ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.End
                    ) {
                        icon?.let {
                            icon()
                            Spacer(modifier = Modifier.width(4.dp))
                        }
                        content()
                    }
                }
            }
        }
    }
}
