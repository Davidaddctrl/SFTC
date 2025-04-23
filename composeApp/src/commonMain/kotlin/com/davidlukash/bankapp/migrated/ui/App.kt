package com.davidlukash.bankapp.migrated.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.createGraph
import com.davidlukash.bankapp.migrated.ui.navigation.NavigationDrawer
import com.davidlukash.bankapp.migrated.ui.navigation.NavigationItemData
import com.davidlukash.bankapp.migrated.ui.screens.homescreen.HomeScreen

@Composable
fun App(windowSizeClass: WindowSizeClass) {
    val navController = rememberNavController()
    var drawerState by remember {
        mutableStateOf(
            DrawerState(
                initialValue = DrawerValue.Closed
            )
        )
    }
    val navGraph = remember(navController) {
        navController.createGraph(startDestination = Screen.HomeScreen) {
            composable<Screen.HomeScreen> {
                HomeScreen(drawerState)
            }
        }
    }

    val navigationData = listOf(
        NavigationItemData(
            screen = Screen.HomeScreen,
            filledIcon = Icons.Filled.Home,
            outlinedIcon = Icons.Outlined.Home,
            label = "Home"
        )
    )

    NavigationDrawer(navController, drawerState, windowSizeClass, navigationData) {
        NavHost(
            navController, navGraph
        )
    }
}