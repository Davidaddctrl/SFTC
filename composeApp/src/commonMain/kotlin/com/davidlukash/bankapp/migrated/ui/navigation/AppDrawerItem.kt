package com.davidlukash.bankapp.migrated.ui.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DrawerState
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import kotlinx.coroutines.launch

@Composable
fun AppDrawerItem(data: NavigationItemData, drawerState: DrawerState, navController: NavController) {
    AppDrawerItem(
        navController = navController,
        screen = data.screen,
        filledIcon = data.filledIcon,
        outlinedIcon = data.outlinedIcon,
        label = data.label,
        drawerState = drawerState,
    )
}

@Composable
fun NavigationItemData.DrawerItem(drawerState: DrawerState, navController: NavController) {
    AppDrawerItem(this, drawerState, navController)
}


@Composable
fun AppDrawerItem(navController: NavController, screen: Any, filledIcon: ImageVector, outlinedIcon: ImageVector, label: String, drawerState: DrawerState) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val selected = backStackEntry?.destination?.route == screen::class.qualifiedName
    val coroutineScope = rememberCoroutineScope()
    val iconTint by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary else LocalContentColor.current
    )
    NavigationDrawerItem(
        selected = selected,
        onClick = {
            navController.navigate(screen)
            coroutineScope.launch {
                drawerState.close()
            }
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
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = iconTint
                )
            )
        },
        modifier =  Modifier
            .padding(NavigationDrawerItemDefaults.ItemPadding).padding(bottom = 8.dp)
    )
}