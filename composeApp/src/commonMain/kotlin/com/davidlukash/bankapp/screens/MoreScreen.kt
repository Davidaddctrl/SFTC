package com.davidlukash.bankapp.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import bankappcompose.composeapp.generated.resources.Res
import bankappcompose.composeapp.generated.resources.description
import bankappcompose.composeapp.generated.resources.repeat
import bankappcompose.composeapp.generated.resources.sync
import com.davidlukash.bankapp.Screen
import com.davidlukash.bankapp.currentScreen
import com.davidlukash.bankapp.screens.Screens.licenseScreen
import com.davidlukash.bankapp.screens.Screens.recurringScreen
import com.davidlukash.bankapp.screens.Screens.settingsScreen
import com.davidlukash.bankapp.screens.Screens.syncScreen
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.vectorResource

class MoreScreen : Screen("MoreScreen") {
    /**
     * A composable navigation item for the side navigation rail.
     *
     * @param icon A composable function that provides the icon.
     * @param label The label text for the navigation item.
     * @param screen The destination screen associated with this item.
     */
    @Composable
    fun ShortNavigationRailItem(icon: @Composable () -> Unit, label: String, screen: Screen) {
        var currentScreen by remember { currentScreen }
        NavigationRailItem(
            icon = icon,
            label = { Text(text = label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            selected = currentScreen == screen,
            onClick = { screen.navigateTo() }
        )
    }

    @Composable
    fun ShortNavigationRailItem(icon: ImageVector, label: String, screen: Screen) {
        ShortNavigationRailItem(
            icon = {
                Icon(
                    icon,
                    contentDescription = label,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            },
            label = label,
            screen = screen
        )
    }

    @Composable
    fun ShortNavigationRailItem(icon: DrawableResource, label: String, screen: Screen) {
        ShortNavigationRailItem(
            icon = {
                Icon(
                    vectorResource(icon),
                    contentDescription = label,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            },
            label = label,
            screen = screen
        )
    }
    @OptIn(ExperimentalLayoutApi::class)
    @Composable
    override fun buildUI() {
        Scaffold(
            topBar = {
                Column(
                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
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


                Row(
                    modifier = Modifier.fillMaxWidth().weight(1f).defaultMinSize(minWidth = minWidth),
                    horizontalArrangement = Arrangement.Center
                ) {
                    ShortNavigationRailItem(
                        icon = Res.drawable.description,
                        label = "Licenses",
                        screen = licenseScreen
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