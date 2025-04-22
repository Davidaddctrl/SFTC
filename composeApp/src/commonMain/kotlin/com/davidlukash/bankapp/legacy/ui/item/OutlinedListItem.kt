package com.davidlukash.bankapp.legacy.ui.item

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedCard
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.dp

@Composable
fun OutlinedListItem(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    OutlinedCard(
        shape = RoundedCornerShape(10.dp),
        modifier = modifier.shadow(5.dp, RoundedCornerShape(10.dp)).fillMaxWidth(1f).clip(RoundedCornerShape(10.dp))
            .clipToBounds(),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(8.dp)
        ) {
            content()
        }
    }
}