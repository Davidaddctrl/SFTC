package com.davidlukash.bankapp.migrated.ui.screens.homescreen

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import bankappcompose.composeapp.generated.resources.Res
import bankappcompose.composeapp.generated.resources.open_in_browser
import com.davidlukash.bankapp.formatMoney
import com.davidlukash.bankapp.migrated.database.entities.Account
import com.davidlukash.bankapp.migrated.ui.input.getSpecificGreen
import com.davidlukash.bankapp.migrated.ui.input.getSpecificRed
import org.jetbrains.compose.resources.vectorResource

@Composable
fun AccountItem(account: Account, total: Double, openAccount: () -> Unit, onDelete: () -> Unit) {
    Row(
        modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp)
            .widthIn(min = 300.dp)
            .height(150.dp),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        AccountInfoDisplay(account, total)
        AccountActions(openAccount, onDelete)
    }
}

@Composable
fun AccountInfoDisplay(account: Account, total: Double) {
    Column {
        Text(
            text = account.name, style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.Normal,
            )
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Filled.ArrowDropDown,
                null,
                Modifier.rotate(
                    if (
                        total >= 0
                    ) 180f else 0f
                ).size(24.dp),
                tint = if (total < 0) getSpecificRed() else getSpecificGreen()
            )
            Text(
                text = formatMoney(total),
                color = getSpecificGreen(),
                style = MaterialTheme.typography.headlineLarge
            )
        }
    }
}

@Composable
fun AccountActions(openAccount: () -> Unit, onDelete: () -> Unit) {
    Column(
        verticalArrangement = Arrangement.SpaceAround,
    ) {
        var expanded by remember { mutableStateOf(false) }
        IconButton(onClick = {
            openAccount()
        }) { Icon(vectorResource(Res.drawable.open_in_browser), null) }


//                IconButton(onClick = {
//                    openDeleteDialog(
//                        account,
//                        viewModel
//                    )
//                }) { Icon(Icons.Default.Delete, null) }

        IconButton(onClick = {
            expanded = true
        }) {
            Icon(Icons.Default.MoreVert, null, modifier = Modifier.size(24.dp))
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false } // Close the menu when clicked outside
            ) {
                DropdownMenuItem(onClick = {
                    onDelete()
                }, text = { Text("Delete") }, leadingIcon = { Icon(Icons.Default.Delete, null) })
            }
        }
    }
}