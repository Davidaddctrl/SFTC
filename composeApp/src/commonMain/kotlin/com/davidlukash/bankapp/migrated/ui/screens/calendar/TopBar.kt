package com.davidlukash.bankapp.migrated.ui.screens.calendar

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.lifecycle.viewmodel.compose.viewModel
import com.davidlukash.bankapp.isLight
import com.davidlukash.bankapp.migrated.ViewModelFactory
import com.davidlukash.bankapp.migrated.ui.input.AccountMiniDisplay
import com.davidlukash.bankapp.migrated.viewmodels.CalendarScreenViewModel
import com.davidlukash.bankapp.migrated.viewmodels.GlobalViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopBar() {
    val globalViewModel: GlobalViewModel = viewModel(factory = ViewModelFactory)
    val viewModel: CalendarScreenViewModel = viewModel(factory = ViewModelFactory)
    val account by remember { globalViewModel.currentAccountFlow }.collectAsState(null)
    val accounts by remember { viewModel.allAccountsFlow }.collectAsState(emptyList())
    TopAppBar(
        title = {
            Box(modifier = Modifier.fillMaxWidth()) {
                Text(
                    "Calendar",
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                    style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold)
                )
                AccountMiniDisplay(
                    accounts
                )
            }
        },
        expandedHeight = TopAppBarDefaults.TopAppBarExpandedHeight / 3 * 2,
        modifier = Modifier.fillMaxWidth().padding(16.dp),
    )
}