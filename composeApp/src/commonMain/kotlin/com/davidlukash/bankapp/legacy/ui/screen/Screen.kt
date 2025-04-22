package com.davidlukash.bankapp.legacy.ui.screen

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import com.davidlukash.bankapp.legacy.navController
import com.davidlukash.bankapp.legacy.ui.manager.AlertManager
import com.davidlukash.bankapp.legacy.ui.manager.SheetManager

abstract class Screen(val route: String) {
    fun navigateTo() {
        navController.navigate(route)
        switchTo()
    }

    object LocalAlertManager : AlertManager()
    object LocalSheetManager : SheetManager()

    val snackbarHostState = SnackbarHostState()

    @OptIn(ExperimentalMaterial3Api::class)
    suspend fun clearManagers() {
        LocalAlertManager.close()
        LocalSheetManager.hide()
    }

    @Composable
    fun Display() {
        LocalAlertManager.Display()
        LocalSheetManager {
            MainContent()
        }
    }

    @Composable
    fun Snackbar() {
        SnackbarHost(hostState = snackbarHostState)
    }

    @Composable
    open fun MainContent() {}

    open fun initialize() {}
    open fun switchTo() {}

    override fun toString(): String {
        return "${this::class.simpleName}($route)"
    }
}