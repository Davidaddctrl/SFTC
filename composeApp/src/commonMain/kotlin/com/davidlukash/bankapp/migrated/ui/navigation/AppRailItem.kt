package com.davidlukash.bankapp.migrated.ui.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.DrawerState
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.davidlukash.bankapp.migrated.ui.Screen

@Composable
fun AppRailItem(data: NavigationItemData, navController: NavController) {
    AppRailItem(
        navController = navController,
        screen = data.screen,
        filledIcon = data.filledIcon,
        outlinedIcon = data.outlinedIcon,
        label = data.label
    )
}

@Composable
fun NavigationItemData.RailItem(navController: NavController) {
    AppRailItem(this, navController)
}

@Composable
fun AppRailItem(navController: NavController, screen: Any, filledIcon: ImageVector, outlinedIcon: ImageVector, label: String) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val selected = backStackEntry?.destination?.route == screen::class.qualifiedName
    val iconTint by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary else LocalContentColor.current
    )
    NavigationRailItem(
        selected = selected,
        onClick = {
            navController.navigate(screen)
        },
        icon = {
            Icon(
                if (selected)
                    filledIcon
                else
                    outlinedIcon,
                contentDescription = label,
                tint = iconTint
            )
        },
        label = {
            Text(
                text = label,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = LocalTextStyle.current.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                    color = iconTint
                )
            )
        },
    )
}