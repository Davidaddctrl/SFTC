package com.davidlukash.bankapp.migrated.ui.input

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.lifecycle.viewmodel.compose.viewModel
import com.davidlukash.bankapp.isLight
import com.davidlukash.bankapp.migrated.ViewModelFactory
import com.davidlukash.bankapp.migrated.database.entities.Account
import com.davidlukash.bankapp.migrated.viewmodels.GlobalViewModel

@Composable
fun BoxScope.AccountMiniDisplay(accounts: List<Account>) {
    val globalViewModel: GlobalViewModel = viewModel(factory = ViewModelFactory)
    val account by remember { globalViewModel.currentAccountFlow }.collectAsState(null)
    var menuOpen by remember { mutableStateOf(false) }
    account?.let { account ->
        Box(modifier = Modifier.align(Alignment.TopEnd)) {
            Surface(
                onClick = {
                    menuOpen = true
                },
                color = account.color,
                shape = CircleShape,
                modifier = Modifier
                    .shadow(
                        16.dp,
                        shape = CircleShape,
                        ambientColor = account.color,
                        spotColor = account.color
                    )
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 2.dp, horizontal = 8.dp)
                ) {
                    Text(
                        account.name,
                        color = if (account.color.isLight) Color.Black else Color.White,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            }

            if (menuOpen)
                AccountSelectorPopup(accounts, account) {
                    menuOpen = false
                }
        }
    }
}

@Composable
fun AccountSelectorPopup(accounts: List<Account>, account: Account, close: () -> Unit) {
    Popup(
        onDismissRequest = { close() },
        offset = IntOffset(
            0,
            (48.0 * LocalDensity.current.density).toInt()
        ),
    ) {
        Box(
            modifier = Modifier.offset(x = (-24).dp)
        ) {
            Column(
                modifier = Modifier.background(
                    MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = RoundedCornerShape(16.dp)
                ).padding(16.dp),
            ) {
                accounts.forEach { thisAccount ->
                    AccountItem(thisAccount, account)
                }
            }
        }
    }
}

@Composable
fun AccountItem(thisAccount: Account, account: Account) {
    val globalViewModel: GlobalViewModel = viewModel(factory = ViewModelFactory)
    key(thisAccount.name) {
        val backgroundColor: Color by animateColorAsState(
            targetValue = if (thisAccount == account) {
                Color.Transparent
            } else {
                thisAccount.color
            },
            tween(durationMillis = 500)
        )
        val contentColor: Color by animateColorAsState(
            targetValue = if (thisAccount == account) {
                thisAccount.color
            } else {
                if (thisAccount.color.isLight) Color.Black else Color.White
            },
            tween(durationMillis = 500)
        )
        Surface(
            onClick = {
                globalViewModel.setAccount(thisAccount.name)
            },
            color = backgroundColor,
            shape = CircleShape,
            modifier = Modifier
                .shadow(
                    12.dp,
                    shape = CircleShape,
                    ambientColor = thisAccount.color,
                    spotColor = thisAccount.color
                )
        ) {
            Column(
                modifier = Modifier.padding(vertical = 2.dp, horizontal = 8.dp)
            ) {
                Text(
                    thisAccount.name,
                    color = contentColor,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold
                    )
                )
            }
        }
    }
}