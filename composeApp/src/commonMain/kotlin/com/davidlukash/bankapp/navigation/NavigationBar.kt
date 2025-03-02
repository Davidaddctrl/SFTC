package com.davidlukash.bankapp.navigation

import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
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
import bankappcompose.composeapp.generated.resources.more_horiz
import bankappcompose.composeapp.generated.resources.payments
import com.davidlukash.bankapp.Screen
import com.davidlukash.bankapp.currentScreen
import com.davidlukash.bankapp.screens.Screens.calendarScreen
import com.davidlukash.bankapp.screens.Screens.cardsScreen
import com.davidlukash.bankapp.screens.Screens.licenseScreen
import com.davidlukash.bankapp.screens.Screens.moreScreen
import com.davidlukash.bankapp.screens.Screens.recurringScreen
import com.davidlukash.bankapp.screens.Screens.settingsScreen
import com.davidlukash.bankapp.screens.Screens.syncScreen
import com.davidlukash.bankapp.screens.Screens.transactionsScreen
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.vectorResource

/**
 * A composable navigation item for the bottom navigation bar.
 *
 * @param icon A composable function that provides the icon.
 * @param label The label text for the navigation item.
 * @param screen The destination screen associated with this item.
 */
@Composable
fun RowScope.ShortNavigationBarItem(icon: @Composable () -> Unit, label: String, screen: Screen) {
    var currentScreen by remember { currentScreen }
    NavigationBarItem(
        icon = icon,
        label = { Text(text = label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        selected = currentScreen == screen,
        onClick = { screen.navigateTo() },
    )
}

@Composable
fun RowScope.ShortNavigationBarItem(icon: ImageVector, label: String, screen: Screen) {
    ShortNavigationBarItem(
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
fun RowScope.ShortNavigationBarItem(icon: DrawableResource, label: String, screen: Screen) {
    ShortNavigationBarItem(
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

@Composable
fun NavBar() {
    NavigationBar {
        ShortNavigationBarItem(
            icon = Icons.Default.Person,
            label = "Accounts",
            screen = cardsScreen
        )
        ShortNavigationBarItem(
            icon = Icons.Default.DateRange,
            label = "Calendar",
            screen = calendarScreen
        )
        ShortNavigationBarItem(
            icon = Res.drawable.payments,
            label = "Transactions",
            screen = transactionsScreen
        )
        NavigationBarItem(
            icon = {
                Icon(
                    vectorResource(Res.drawable.more_horiz),
                    contentDescription = "More",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            },
            label = { Text("More") },
            onClick = {
                moreScreen.navigateTo()
            },
            selected = listOf<Screen>(
                moreScreen,
                syncScreen,
                settingsScreen,
                recurringScreen,
                licenseScreen,
            ).contains(currentScreen.value)
        )
    }
}
