package com.davidlukash.bankapp

import androidx.compose.runtime.Composable

abstract class Screen(val route: String) {
    @Composable
    abstract fun buildUI()
    abstract fun initialize()
    abstract fun switchTo()


    override fun toString(): String {
        return "${this::class.simpleName}($route)"
    }

    fun navigateTo() {
        navController.navigate(route)
        switchTo()
    }

    @Composable
    @Deprecated("Dont Use")
    fun check(currentScreen: Screen): Screen {
        this.buildUI()
        return this
    }
}
