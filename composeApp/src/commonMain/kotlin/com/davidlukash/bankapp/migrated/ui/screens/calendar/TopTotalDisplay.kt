package com.davidlukash.bankapp.migrated.ui.screens.calendar

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.davidlukash.bankapp.formatMoney
import com.davidlukash.bankapp.migrated.ViewModelFactory
import com.davidlukash.bankapp.migrated.ui.input.DropdownSelection
import com.davidlukash.bankapp.migrated.ui.input.getSpecificGreen
import com.davidlukash.bankapp.migrated.ui.input.getSpecificRed
import com.davidlukash.bankapp.migrated.viewmodels.CalendarScreenViewModel
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.plus
import java.time.YearMonth

@Composable
fun TopTotalDisplay() {
    val viewModel: CalendarScreenViewModel = viewModel(factory = ViewModelFactory)
    val thisTotal by remember { viewModel.thisTotalFlow }.collectAsState(0.0)
    val lastTotal by remember { viewModel.lastTotalFlow }.collectAsState(0.0)
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
    ) {
        val animatedLastTotal by animateFloatAsState(
            targetValue = lastTotal.toFloat(),
            animationSpec = tween(durationMillis = 500)
        )
        val lastTotalColor by animateColorAsState(
            targetValue = when {
                animatedLastTotal == 0f -> LocalContentColor.current
                animatedLastTotal > 0f -> getSpecificGreen()
                animatedLastTotal < 0f -> getSpecificRed()
                else -> LocalContentColor.current
            },
            animationSpec = tween(durationMillis = 50)
        )
        Text(
            "Last Total\n${formatMoney(animatedLastTotal.toDouble())}",
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 20.sp
            ),
            color = lastTotalColor
        )
        val animatedThisTotal by animateFloatAsState(
            targetValue = thisTotal.toFloat(),
            animationSpec = tween(durationMillis = 500)
        )

        val thisTotalColor by animateColorAsState(
            targetValue = when {
                animatedThisTotal == 0f -> LocalContentColor.current
                animatedThisTotal > 0f -> getSpecificGreen()
                animatedThisTotal < 0f -> getSpecificRed()
                else -> LocalContentColor.current
            },
            animationSpec = tween(durationMillis = 50)
        )
        Text(
            "This Total\n${formatMoney(animatedThisTotal.toDouble())}",
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 20.sp
            ),
            color = thisTotalColor
        )
    }
}