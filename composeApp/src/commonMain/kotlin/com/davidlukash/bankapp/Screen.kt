package com.davidlukash.bankapp

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable

abstract class Screen(val route: String) {
    object LocalAlertManager : AlertManager()
    object LocalSheetManager : SheetManager()

    @OptIn(ExperimentalMaterial3Api::class)
    suspend fun clearManagers() {
        LocalAlertManager.close()
        LocalSheetManager.hide()
    }

    @Composable
    fun Display() {
        LocalAlertManager.Display()
        LocalSheetManager { MainContent() }
    }

    @Composable
    open fun MainContent() {}

    open fun initialize() {}
    open fun switchTo() {}

    override fun toString(): String {
        return "${this::class.simpleName}($route)"
    }

    fun navigateTo() {
        navController.navigate(route)
        switchTo()
        println(this)
    }
}
