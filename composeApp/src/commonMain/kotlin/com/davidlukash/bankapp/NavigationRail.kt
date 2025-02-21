package com.davidlukash.bankapp

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import bankappcompose.composeapp.generated.resources.Res
import bankappcompose.composeapp.generated.resources.payments
import bankappcompose.composeapp.generated.resources.repeat
import bankappcompose.composeapp.generated.resources.sync
import com.davidlukash.bankapp.screens.Screens.calendarScreen
import com.davidlukash.bankapp.screens.Screens.cardsScreen
import com.davidlukash.bankapp.screens.Screens.recurringScreen
import com.davidlukash.bankapp.screens.Screens.settingsScreen
import com.davidlukash.bankapp.screens.Screens.syncScreen
import com.davidlukash.bankapp.screens.Screens.transactionsScreen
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
                tint = Color.Black,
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
                tint = Color.Black,
                modifier = Modifier.size(24.dp)
            )
        },
        label = label,
        screen = screen
    )
}

@Composable
fun NavRail() {
    NavigationRail(modifier = Modifier.scrollable(rememberScrollState(), Orientation.Vertical).width(128.dp)) {
        ShortNavigationRailItem(
            icon = Icons.Default.Person,
            label = "Accounts",
            screen = cardsScreen
        )
        ShortNavigationRailItem(
            icon = Icons.Default.DateRange,
            label = "Calendar",
            screen = calendarScreen
        )
        ShortNavigationRailItem(
            icon = Res.drawable.payments,
            label = "Payments",
            screen = transactionsScreen
        )
        ShortNavigationRailItem(
            icon = Res.drawable.repeat,
            label = "Auto Payments",
            screen = recurringScreen
        )
        ShortNavigationRailItem(
            icon = Res.drawable.sync,
            label = "Sync",
            screen = syncScreen
        )
        ShortNavigationRailItem(
            icon = Icons.Default.Settings,
            label = "Settings",
            screen = settingsScreen
        )
    }
}