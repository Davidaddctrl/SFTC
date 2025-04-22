package com.davidlukash.bankapp.migrated.ui

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.createGraph
import com.davidlukash.bankapp.migrated.ui.Screen.*

@Composable
fun App() {
    val navController = rememberNavController()
    val navGraph = remember(navController) {
        navController.createGraph(startDestination = AccountsScreen) {
            composable<AccountsScreen> {
            }
        }
    }
    NavHost(
        navController, navGraph
    )
}