package com.davidlukash.bankapp.navigation

import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import bankappcompose.composeapp.generated.resources.*
import com.davidlukash.bankapp.Screen
import com.davidlukash.bankapp.currentScreen
import com.davidlukash.bankapp.drawerState
import com.davidlukash.bankapp.screens.Screens.calendarScreen
import com.davidlukash.bankapp.screens.Screens.cardsScreen
import com.davidlukash.bankapp.screens.Screens.licenseScreen
import com.davidlukash.bankapp.screens.Screens.recurringScreen
import com.davidlukash.bankapp.screens.Screens.settingsScreen
import com.davidlukash.bankapp.screens.Screens.syncScreen
import com.davidlukash.bankapp.screens.Screens.transactionsScreen
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.vectorResource

/**
 * A composable navigation item for the side navigation rail.
 *
 * @param icon A composable function that provides the icon.
 * @param label The label text for the navigation item.
 * @param screen The destination screen associated with this item.
 */
@Composable
fun ShortNavigationDrawerItem(icon: @Composable () -> Unit, label: String, screen: Screen) {
    var currentScreen by remember { currentScreen }
    val coroutineScope = rememberCoroutineScope()
    NavigationDrawerItem(
        icon = icon,
        label = { Text(text = label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        selected = currentScreen == screen,
        onClick = {
            screen.navigateTo()
            coroutineScope.launch { drawerState.value.close() }
        }
    )
}

@Composable
fun ShortNavigationDrawerItem(icon: ImageVector, label: String, screen: Screen) {
    ShortNavigationDrawerItem(
        icon = {
            Icon(
                icon,
                contentDescription = label,
                modifier = Modifier.size(24.dp)
            )
        },
        label = label,
        screen = screen
    )
}

@Composable
fun ShortNavigationDrawerItem(icon: DrawableResource, label: String, screen: Screen) {
    ShortNavigationDrawerItem(
        icon = {
            Icon(
                vectorResource(icon),
                contentDescription = label,
                modifier = Modifier.size(24.dp)
            )
        },
        label = label,
        screen = screen
    )
}

@Composable
fun NavDrawer() {
    ModalDrawerSheet(Modifier.fillMaxHeight().padding(4.dp)) {
        Text("Navigation", modifier = Modifier.padding(16.dp))
        ShortNavigationDrawerItem(
            icon = Icons.Default.Person,
            label = "Accounts",
            screen = cardsScreen
        )
        ShortNavigationDrawerItem(
            icon = Icons.Default.DateRange,
            label = "Calendar",
            screen = calendarScreen
        )
        ShortNavigationDrawerItem(
            icon = Res.drawable.payments,
            label = "Transactions",
            screen = transactionsScreen
        )
        ShortNavigationDrawerItem(
            icon = Res.drawable.repeat,
            label = "Repeating Transactions",
            screen = recurringScreen
        )
        ShortNavigationDrawerItem(
            icon = Res.drawable.sync,
            label = "Sync",
            screen = syncScreen
        )
        ShortNavigationDrawerItem(
            icon = Icons.Default.Settings,
            label = "Settings",
            screen = settingsScreen
        )
        ShortNavigationDrawerItem(
            icon = Res.drawable.description,
            label = "Licenses",
            screen = licenseScreen
        )
    }
}