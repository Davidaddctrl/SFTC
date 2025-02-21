package com.davidlukash.bankapp.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import bankappcompose.composeapp.generated.resources.Res
import bankappcompose.composeapp.generated.resources.repeat
import bankappcompose.composeapp.generated.resources.sync
import com.davidlukash.bankapp.Screen
import com.davidlukash.bankapp.ShortNavigationRailItem
import com.davidlukash.bankapp.screens.Screens.recurringScreen
import com.davidlukash.bankapp.screens.Screens.settingsScreen
import com.davidlukash.bankapp.screens.Screens.syncScreen

class MoreScreen : Screen("MoreScreen") {
    @OptIn(ExperimentalLayoutApi::class)
    @Composable
    override fun buildUI() {
        Scaffold(
            topBar = {
                Column(
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 4.dp, top = 16.dp).fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Top
                ) {
                    Text(
                        "More Navigation",
                        style = MaterialTheme.typography.titleLarge,
                        textAlign = TextAlign.Center
                    )
                }
            }
        ) { innerPadding ->
            FlowRow(
                modifier = Modifier.padding(innerPadding).padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                val minWidth = remember { 96.dp }    
                Row(
                    modifier = Modifier.fillMaxWidth().weight(1f).defaultMinSize(minWidth = minWidth),
                    horizontalArrangement = Arrangement.Center
                ) {
                    ShortNavigationRailItem(
                        icon = Res.drawable.repeat,
                        label = "Auto Payments",
                        screen = recurringScreen,
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth().weight(1f).defaultMinSize(minWidth = minWidth),
                    horizontalArrangement = Arrangement.Center
                ) {
                    ShortNavigationRailItem(
                        icon = Res.drawable.sync,
                        label = "Sync",
                        screen = syncScreen,
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth().weight(1f).defaultMinSize(minWidth = minWidth),
                    horizontalArrangement = Arrangement.Center
                ) {
                    ShortNavigationRailItem(
                        icon = Icons.Default.Settings,
                        label = "Settings",
                        screen = settingsScreen
                    )
                }

            }
        }
    }

    override fun initialize() {
    }

    override fun switchTo() {
    }
}