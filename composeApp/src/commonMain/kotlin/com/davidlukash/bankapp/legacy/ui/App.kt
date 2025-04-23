package com.davidlukash.bankapp.legacy.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.zIndex
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.davidlukash.bankapp.migrated.database.entities.Account
import com.davidlukash.bankapp.isDarkTheme
import com.davidlukash.bankapp.legacy.navController
import com.davidlukash.bankapp.legacy.ui.manager.GlobalAlertManager
import com.davidlukash.bankapp.legacy.ui.navigation.NavDrawer
import com.davidlukash.bankapp.legacy.ui.screen.CalendarScreen
import com.davidlukash.bankapp.legacy.ui.screen.HomeScreen
import com.davidlukash.bankapp.legacy.ui.screen.LicenseScreen
import com.davidlukash.bankapp.legacy.ui.screen.RecurringScreen
import com.davidlukash.bankapp.legacy.ui.screen.Screen
import com.davidlukash.bankapp.legacy.ui.screen.SettingsScreen
import com.davidlukash.bankapp.legacy.ui.screen.SyncScreen
import com.davidlukash.bankapp.legacy.ui.screen.TransactionsScreen
import kotlinx.coroutines.launch
import org.slf4j.LoggerFactory


val screens = listOf(
    CalendarScreen,
    HomeScreen,
    LicenseScreen,
    RecurringScreen,
    SettingsScreen,
    SyncScreen,
    TransactionsScreen
)

val currentScreenState = mutableStateOf<Screen>(HomeScreen)
val LocalScreen = staticCompositionLocalOf<Screen?> { null }
val accountState: MutableState<Account?> = mutableStateOf(null)

//val Color.light: Boolean
//    get() {
//        val intColor = toArgb() // Convert Compose Color to ARGB Int
//        val red = (intColor shr 16) and 0xFF
//        val green = (intColor shr 8) and 0xFF
//        val blue = intColor and 0xFF
//
//        // Compute luminance
//        val luminance = (0.299 * red + 0.587 * green + 0.114 * blue)
//
//        return luminance > 128 // Threshold for light/dark distinction
//    }

fun NavGraphBuilder.registerScreen(screen: Screen) {
    composable(screen.route) {
        currentScreenState.value = screen
        CompositionLocalProvider(LocalScreen provides screen) {
            screen.Display()
        }
    }
}


val logger = LoggerFactory.getLogger("Logger")
val GLOBAL_VERSION = "0.3.0"


@Composable
inline fun Theme(crossinline content: @Composable () -> Unit) {

    MaterialTheme(
        colorScheme = if (isDarkTheme) darkColorScheme() else lightColorScheme(),
        typography = MaterialTheme.typography
    ) {
        content()
    }
}

val drawerState = mutableStateOf(
    DrawerState(
        initialValue = DrawerValue.Closed
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun App() {
    Theme {
        GlobalAlertManager.Display()
        navController = rememberNavController()
        var drawerState by remember { drawerState }
        val coroutineScope = rememberCoroutineScope()
        var currentScreen by remember { currentScreenState }
        LaunchedEffect(currentScreen) {
            coroutineScope.launch {
                currentScreen.clearManagers()
            }
        }
        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                NavDrawer()
            }
        ) {
            Scaffold { innerPadding ->
                Box(modifier = Modifier.padding(innerPadding)) {
                    Box(
                        contentAlignment = Alignment.TopStart,
                        modifier = Modifier.fillMaxSize().zIndex(999f)
                    ) {
                        IconButton(onClick = {
                            coroutineScope.launch {
                                drawerState.open()
                            }
                        }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu")
                        }
                    }
                    Row {
                        NavHost(
                            navController = navController,
                            startDestination = currentScreen.route,
                        ) {
                            screens.forEach { screen ->
                                registerScreen(screen)
                            }
                        }
                    }
                }
            }
        }

    }
}


