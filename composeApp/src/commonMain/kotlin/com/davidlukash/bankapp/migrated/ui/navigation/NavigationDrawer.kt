package com.davidlukash.bankapp.migrated.ui.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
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
            AnimatedVisibility(
                visible = windowSizeClass.widthSizeClass == WindowWidthSizeClass.Compact,
                enter = slideInHorizontally(initialOffsetX = { -it }),
                exit = slideOutHorizontally(targetOffsetX = { -it })
            ) {
                CompactNavigation(navController, drawerState, navigationData)
            }
        },
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface)
    ) {
        Row {
            AnimatedVisibility(
                visible = windowSizeClass.widthSizeClass == WindowWidthSizeClass.Medium,
                enter = slideInHorizontally(initialOffsetX = { -it }),
                exit = slideOutHorizontally(targetOffsetX = { -it })
            ) {
                NavigationRail(navController, navigationData)
            }
            AnimatedVisibility(
                visible = windowSizeClass.widthSizeClass == WindowWidthSizeClass.Expanded,
                enter = slideInHorizontally(initialOffsetX = { -it }),
                exit = slideOutHorizontally(targetOffsetX = { -it })
            ) {
                ExpandedNavigation(navController, drawerState, navigationData)
            }
            content()
        }
    }
}