package com.davidlukash.bankapp

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.runtime.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.davidlukash.bankapp.legacy.init
import com.davidlukash.bankapp.migrated.ui.LocalWindowSizeClass

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3WindowSizeClassApi::class)
fun main() {
    init()


    application {
        val state = rememberWindowState(width = 1600.dp, height = 900.dp)
        Window(
            onCloseRequest = ::exitApplication,
            title = "Simple Finance - Take Control",
            state = state
        ) {
            MaterialTheme(
                colorScheme = if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme()
            ) {
                CompositionLocalProvider(
                    LocalWindowSizeClass provides WindowSizeClass.calculateFromSize(state.size)
                ) {
                    com.davidlukash.bankapp.migrated.ui.App()
                }
            }
        }
    }
}