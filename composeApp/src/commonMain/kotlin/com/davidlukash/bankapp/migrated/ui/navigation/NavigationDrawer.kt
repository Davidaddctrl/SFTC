package com.davidlukash.bankapp.migrated.ui.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.zIndex
import androidx.navigation.NavController
import com.davidlukash.bankapp.migrated.ui.LocalWindowSizeClass
import kotlinx.coroutines.launch

@Composable
fun NavigationDrawer(
    navController: NavController,
    drawerState: DrawerState,
    navigationData: List<NavigationItemData>,
    content: @Composable () -> Unit,
) {
    val windowSizeClass = LocalWindowSizeClass.current
    val coroutineScope = rememberCoroutineScope()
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
        Box {
            if (windowSizeClass.widthSizeClass == WindowWidthSizeClass.Compact) {
                IconButton(
                    onClick = {
                        coroutineScope.launch {
                            drawerState.open()
                        }
                    },
                    modifier = Modifier.zIndex(999f)
                ) {
                    Icon(
                        Icons.Filled.Menu,
                        contentDescription = "Menu",
                        tint = LocalContentColor.current
                    )
                }
            }
            Row(modifier = Modifier.fillMaxSize()) {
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
}