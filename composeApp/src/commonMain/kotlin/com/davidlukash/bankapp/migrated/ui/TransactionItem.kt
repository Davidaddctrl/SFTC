package com.davidlukash.bankapp.migrated.ui

import androidx.compose.animation.animateContentSize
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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.davidlukash.bankapp.migrated.ui.input.getSpecificGreen
import com.davidlukash.bankapp.migrated.ui.input.getSpecificRed
import com.davidlukash.bankapp.migrated.database.TransactionType
import com.davidlukash.bankapp.formatMoney

typealias ItemPair = Pair<@Composable (() -> Unit)?, @Composable () -> Unit>

@Composable
fun CategoryView(itemsList: List<ItemPair>) {
    Column(
        horizontalAlignment = Alignment.End,
    ) {
        CompositionLocalProvider(
            LocalTextStyle provides LocalTextStyle.current.copy(
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
            )
        ) {
            LazyHorizontalGrid(
                rows = GridCells.Adaptive(18.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.height(100.dp)
            ) {
                items(itemsList) { (icon, content) ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.End
                    ) {
                        icon?.let {
                            icon()
                            Spacer(modifier = Modifier.width(6.dp))
                        }
                        Row(modifier = Modifier.offset(y = (-4).dp).zIndex(99f)) {
                            content()
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MoneyText(money: Double, type: TransactionType) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            formatMoney(money),
            color = if (type == TransactionType.SPENT) getSpecificRed() else getSpecificGreen(),
            style =  MaterialTheme.typography.headlineLarge.copy(
                fontWeight = FontWeight.Medium,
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
}

@Composable
fun Actions(hasDelete: Boolean = true,
            onDelete: () -> Unit = {},
            onEdit: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (hasDelete)
            IconButton(
                onClick = {
                    onDelete()
                },
                modifier = Modifier.size(32.dp).offset(x = (-4).dp)
            ) {
                Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(24.dp))
            }

        IconButton(
            onClick = {
                onEdit()
            },
            modifier = Modifier.size(32.dp).offset(x = (-4).dp)
        ) {
            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(24.dp))
        }
    }
}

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
            .height(100.dp)
            .padding(horizontal = 4.dp)
            .animateContentSize()
            .fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(description, style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.Medium,
            ))
            MoneyText(money, type)
            Actions(hasDelete, onDelete, onEdit)
        }

        CategoryView(itemsList)
    }
}
