package com.davidlukash.bankapp.migrated.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@Composable
fun NavigationDrawer(
    navController: NavController,
    drawerState: DrawerState,
    windowSizeClass: WindowSizeClass,
    navigationData: List<NavigationItemData>,
    content: @Composable () -> Unit,
) {
    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            if (windowSizeClass.widthSizeClass == WindowWidthSizeClass.Compact) {
                CompactNavigation(navController, drawerState, navigationData)
            }
        },
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface)
    ) {
        Row {
            if (windowSizeClass.widthSizeClass == WindowWidthSizeClass.Medium) {
                NavigationRail(navController, navigationData)
            } else if (windowSizeClass.widthSizeClass == WindowWidthSizeClass.Expanded) {
                ExpandedNavigation(navController, drawerState, navigationData)
            }
            content()
        }
    }
}