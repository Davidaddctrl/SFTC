package com.davidlukash.bankapp.migrated.ui.screens.calendar.sheet

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.davidlukash.bankapp.horizontalLazyRowScroll
import com.davidlukash.bankapp.isLight
import com.davidlukash.bankapp.migrated.database.entities.Account
import androidx.compose.ui.Alignment

@Composable
fun AccountSelection(allAccounts: List<Account>, currentAccountName: String, setCurrentAccountName: (String) -> Unit) {
    val coroutineScope = rememberCoroutineScope()
    val lazyState = rememberLazyListState()
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.Start),
        state = lazyState,
        modifier = Modifier.horizontalLazyRowScroll(coroutineScope, lazyState).fillMaxWidth()
    ) {
        items(allAccounts, key = { it.name }) { account ->
            val backgroundColor: Color by animateColorAsState(
                targetValue = if (account.name == currentAccountName) {
                    Color.Transparent
                } else {
                    account.color
                },
                tween(durationMillis = 500)
            )
            val contentColor: Color by animateColorAsState(
                targetValue = if (account.name == currentAccountName) {
                    account.color
                } else {
                    if (account.color.isLight) Color.Black else Color.White
                },
                tween(durationMillis = 500)
            )
            Surface(
                color = backgroundColor,
                onClick = {
                    setCurrentAccountName(account.name)
                },
                shape = CircleShape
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
    }
}