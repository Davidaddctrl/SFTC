package com.davidlukash.bankapp.migrated.ui.screens.homescreen

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.EaseInOutCubic
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.DefaultShadowColor
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.davidlukash.bankapp.migrated.ViewModelFactory
import com.davidlukash.bankapp.migrated.database.entities.Account
import com.davidlukash.bankapp.migrated.viewmodels.GlobalViewModel

@Composable
fun AccountCard(account: Account, total: Double, openAccount: () -> Unit, onDelete: () -> Unit) {
    val viewModel: GlobalViewModel = viewModel(factory = ViewModelFactory)
    val currentAccount by remember { viewModel.currentAccountNameState }.collectAsState()
    val infiniteTransition = rememberInfiniteTransition()
    val animatedElevation by infiniteTransition.animateFloat(
        initialValue = -2f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = EaseInOutCubic),
            repeatMode = RepeatMode.Reverse
        )
    )
    val borderOpacity by animateFloatAsState(
        if (currentAccount == account.name) 1f else 0f,
        animationSpec = tween(durationMillis = 500)
    )
    val surfaceOpacity by animateFloatAsState(
        if (currentAccount == account.name) 0.05f else 0f,
        animationSpec = tween(durationMillis = 500)
    )
    val borderColor = account.color
    val shadowColor by animateColorAsState(
        if (currentAccount == account.name) account.color else DefaultShadowColor,
        animationSpec = tween(durationMillis = 500)
    )
    val borderWidth by animateDpAsState(
        if (currentAccount == account.name) 6.dp else 0.dp,
        animationSpec = tween(durationMillis = 500)
    )
    val shadowElevation by animateDpAsState(
        if (currentAccount == account.name) 16.dp else 8.dp,
        animationSpec = tween(durationMillis = 500)
    )
    Card(
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .shadow(
                elevation = shadowElevation + if (currentAccount == account.name) animatedElevation.dp else 0.dp, // Bigger shadow = more glow
                shape = RoundedCornerShape(16.dp),
                ambientColor = shadowColor,
                spotColor = shadowColor,
            )
            .height(150.dp)
            .widthIn(min = 300.dp)
            .border(
                width = borderWidth,
                color = borderColor.copy(alpha = borderOpacity),
                shape = RoundedCornerShape(16.dp)
            )
    ) {
        Surface(
            color = if (account.name == currentAccount) borderColor.copy(alpha = surfaceOpacity) else Color.Transparent,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(8.dp)
            ) {
                AccountItem(account, total, openAccount, onDelete)
            }
        }
    }
}