package com.davidlukash.bankapp.migrated.ui

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyHorizontalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.davidlukash.bankapp.formatMoney
import com.davidlukash.bankapp.horizontalLazyGridScroll
import com.davidlukash.bankapp.migrated.database.TransactionType
import com.davidlukash.bankapp.migrated.ui.input.getSpecificGreen
import com.davidlukash.bankapp.migrated.ui.input.getSpecificRed

typealias ItemPair = Pair<@Composable (() -> Unit)?, @Composable () -> Unit>

@Composable
fun CategoryView(itemsList: List<ItemPair>, enabled: Boolean) {
    Column(
        horizontalAlignment = Alignment.End,
    ) {
        CompositionLocalProvider(
            LocalTextStyle provides LocalTextStyle.current.copy(
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = LocalContentColor.current.copy(alpha = if (enabled) 1f else 0.5f)
            )
        ) {
            CompositionLocalProvider(
                LocalContentColor provides LocalContentColor.current.copy(alpha = if (enabled) 1f else 0.5f)
            ) {
                val lazyState = rememberLazyGridState()
                val coroutineScope = rememberCoroutineScope()
                LazyHorizontalGrid(
                    rows = GridCells.Adaptive(22.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.height(100.dp).horizontalLazyGridScroll(coroutineScope, lazyState),
                    state = lazyState,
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
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.offset(y = (-2.5).dp)
                            ) {
                                content()
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MoneyText(
    enabled: Boolean = true, money: Double, type: TransactionType,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val color = (if (type == TransactionType.SPENT) getSpecificRed() else getSpecificGreen()).copy(
            alpha = if (enabled) 1f else 0.5f
        )
        Text(
            formatMoney(money),
            color = color,
            style = MaterialTheme.typography.headlineLarge.copy(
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
            tint = color
        )
    }
}

@Composable
fun Actions(
    enabled: Boolean = true,
    onDelete: () -> Unit,
    onEdit: () -> Unit,
    onInfo: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(
            onClick = {
                onDelete()
            },
            modifier = Modifier.size(32.dp).offset(x = (-4).dp)
        ) {
            Icon(
                Icons.Default.Delete,
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                tint = LocalContentColor.current.copy(alpha = if (enabled) 1f else 0.5f)
            )
        }

        IconButton(
            onClick = {
                onEdit()
            },
            modifier = Modifier.size(32.dp).offset(x = (-4).dp)
        ) {
            Icon(
                Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(24.dp),
                tint = LocalContentColor.current.copy(alpha = if (enabled) 1f else 0.5f)
            )
        }

        IconButton(
            onClick = {
                onInfo()
            },
            modifier = Modifier.size(32.dp).offset(x = (-4).dp)
        ) {
            Icon(
                Icons.Default.Info, contentDescription = null, modifier = Modifier.size(24.dp),
                tint = LocalContentColor.current.copy(alpha = if (enabled) 1f else 0.5f)
            )
        }
    }
}

@Composable
fun TransactionItem(
    description: String, money: Double, type: TransactionType,
    itemsList: List<ItemPair>,
    enabled: Boolean = true,
    onDelete: () -> Unit,
    onEdit: () -> Unit,
    onInfo: () -> Unit,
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
            Text(
                description, style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Medium,
                ),
                color = LocalContentColor.current.copy(alpha = if (enabled) 1f else 0.5f)
            )
            MoneyText(enabled, money, type)
            Actions(enabled, onDelete, onEdit, onInfo)
        }

        Spacer(modifier = Modifier.width(8.dp))

        CategoryView(itemsList, enabled)
    }
}
