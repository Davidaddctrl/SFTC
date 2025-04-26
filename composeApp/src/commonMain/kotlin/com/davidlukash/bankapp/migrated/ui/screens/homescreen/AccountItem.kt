package com.davidlukash.bankapp.migrated.ui.screens.homescreen

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import bankappcompose.composeapp.generated.resources.Res
import bankappcompose.composeapp.generated.resources.open_in_browser
import bankappcompose.composeapp.generated.resources.open_in_new
import com.davidlukash.bankapp.formatMoney
import com.davidlukash.bankapp.migrated.ViewModelFactory
import com.davidlukash.bankapp.migrated.database.entities.Account
import com.davidlukash.bankapp.migrated.ui.input.ColorPickerPopup
import com.davidlukash.bankapp.migrated.ui.input.getSpecificGreen
import com.davidlukash.bankapp.migrated.ui.input.getSpecificRed
import com.davidlukash.bankapp.migrated.viewmodels.GlobalViewModel
import com.davidlukash.bankapp.migrated.viewmodels.HomeScreenViewModel
import org.jetbrains.compose.resources.vectorResource
import kotlin.math.abs

@Composable
fun AccountItem(account: Account, total: Double, openAccount: () -> Unit, onDelete: () -> Unit) {
    Row(
        modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp)
            .widthIn(min = 300.dp)
            .height(150.dp),
        verticalAlignment = Alignment.Top,
    ) {
        AccountInfoDisplay(account, total)
        AccountActions(account, openAccount, onDelete)
    }
}

@Composable
fun RowScope.AccountInfoDisplay(account: Account, total: Double) {
    val viewModel: HomeScreenViewModel = viewModel(factory = ViewModelFactory)
    var color by remember { mutableStateOf(account.color) }
    var popupOpen by remember { mutableStateOf(false) }
    if (popupOpen) {
        ColorPickerPopup(color, closePopup = { popupOpen = false }) {
            color = it
            viewModel.modifyAccount(account.name, color)
        }
    }
    Column(modifier = Modifier.fillMaxSize().weight(1f)) {
        Text(
            text = account.name, style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.Medium,
            )
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = formatMoney(abs(total)),
                color = if (total < 0) getSpecificRed() else getSpecificGreen(),
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.Medium,
                )
            )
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
        }
        Column(
            modifier = Modifier.padding(8.dp),
            verticalArrangement = Arrangement.Center,
        ) {
            Surface(
                modifier = Modifier.height(32.dp).fillMaxWidth(),
                color = account.color,
                shape = CircleShape,
                onClick = { popupOpen = true }
            ) {
                Box {}
            }
        }
    }
}

@Composable
fun AccountActions(account: Account, openAccount: () -> Unit, onDelete: () -> Unit) {
    val viewModel: GlobalViewModel = viewModel(factory = ViewModelFactory)
    val currentAccount by remember { viewModel.currentAccountNameState }.collectAsState()
    Column(
        verticalArrangement = Arrangement.SpaceAround
    ) {
        var expanded by remember { mutableStateOf(false) }

        if (currentAccount != account.name) {
            IconButton(onClick = {
                openAccount()
            }) { Icon(vectorResource(Res.drawable.open_in_new), null) }
        }
        else {
            IconButton(onClick = {
                viewModel.setAccount(null)
            }) { Icon(Icons.Default.Close, null) }
        }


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