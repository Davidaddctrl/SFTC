package com.davidlukash.bankapp

import androidx.compose.runtime.Composable

abstract class Screen(val route: String) {
    object LocalAlertManager : AlertManager()

    @Composable
    fun DisplayAlertManager() = LocalAlertManager.Display()

    @Composable
    abstract fun buildUI()
    open fun initialize() {}
    open fun switchTo() {}

    override fun toString(): String {
        return "${this::class.simpleName}($route)"
    }

    fun navigateTo() {
        navController.navigate(route)
        switchTo()
    }
}
