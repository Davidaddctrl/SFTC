package com.davidlukash.bankapp

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key.Companion.S
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import bankappcompose.composeapp.generated.resources.Res
import bankappcompose.composeapp.generated.resources.payments
import bankappcompose.composeapp.generated.resources.sync
import com.davidlukash.bankapp.screens.Screens.calendarScreen
import com.davidlukash.bankapp.screens.Screens.cardsScreen
import com.davidlukash.bankapp.screens.Screens.syncScreen
import com.davidlukash.bankapp.screens.Screens.transactionsScreen
import io.ktor.client.HttpClient
import kotlinx.datetime.LocalDate
import kotlinx.datetime.format.char
import org.jetbrains.compose.resources.imageResource


lateinit var navController: NavHostController
val db = getDatabase()
val bankCardState: MutableState<BankCard?> = mutableStateOf(null)
var currentBankCard: BankCard? by bankCardState

expect inline fun dispatchIO(crossinline code: suspend () -> Unit)

val dateFormat = LocalDate.Format {
    dayOfMonth()
    char('/')
    monthNumber()
    char('/')
    year()
}

fun init() {
    cardsScreen.initialize()
    calendarScreen.initialize()
    transactionsScreen.initialize()
    syncScreen.initialize()
}

expect val client: HttpClient
val currentScreen = mutableStateOf<Screen>(cardsScreen)

@Composable
fun NavBar() {
    var currentScreen by remember { currentScreen }
    NavigationBar(modifier = Modifier.scrollable(rememberScrollState(), Orientation.Horizontal)) {
        NavigationBarItem(

            icon = {
                Icon(
                    Icons.Default.Person,
                    contentDescription = "Accounts",
                    tint = Color.Black, modifier =
                        Modifier.size(24.dp)
                )
            },
            label = { Text(text = "Accounts", maxLines = 1, overflow = TextOverflow.Ellipsis) },
            selected = currentScreen == cardsScreen,
            onClick = { cardsScreen.navigateTo()
            }
        )
        NavigationBarItem(
            icon = {
                Icon(Icons.Default.DateRange, contentDescription = "Calendar", tint = Color.Black)
            },
            label = { Text(text = "Calendar", maxLines = 1, overflow = TextOverflow.Ellipsis) },
            onClick = { calendarScreen.navigateTo() },
            selected = currentScreen == calendarScreen,
        )
        NavigationBarItem(
            icon = {
                Icon(
                    imageResource(Res.drawable.payments),
                    contentDescription = "Transactions",
                    tint = Color.Black, modifier =
                        Modifier.size(24.dp)
                )
            },
            label = { Text(text = "Transactions", maxLines = 1, overflow = TextOverflow.Ellipsis) },
            selected = currentScreen == transactionsScreen,
            onClick = { transactionsScreen.navigateTo() },
        )
        NavigationBarItem(
            icon = {
                Icon(
                    imageResource(Res.drawable.sync),
                    contentDescription = "Sync",
                    tint = Color.Black, modifier =
                        Modifier.size(24.dp)
                )
            },
            label = { Text(text = "Sync", maxLines = 1, overflow = TextOverflow.Ellipsis) },
            selected = currentScreen == syncScreen,
            onClick = { syncScreen.navigateTo() },
        )
    }
}

@Composable
fun NavRail() {
    var currentScreen by remember { currentScreen }
    NavigationRail(modifier = Modifier.scrollable(rememberScrollState(), Orientation.Vertical)) {
        NavigationRailItem(
            icon = {
                Icon(
                    Icons.Default.Person,
                    contentDescription = "Accounts",
                    tint = Color.Black, modifier =
                        Modifier.size(24.dp)
                )
            },
            label = { Text(text = "Accounts", maxLines = 1, overflow = TextOverflow.Ellipsis) },
            selected = currentScreen == cardsScreen,
            onClick = { cardsScreen.navigateTo()
            }
        )
        NavigationRailItem(
            icon = {
                Icon(Icons.Default.DateRange, contentDescription = "Calendar", tint = Color.Black)
            },
            label = { Text(text = "Calendar", maxLines = 1, overflow = TextOverflow.Ellipsis) },
            onClick = { calendarScreen.navigateTo() },
            selected = currentScreen == calendarScreen,
        )
        NavigationRailItem(
            icon = {
                Icon(
                    imageResource(Res.drawable.payments),
                    contentDescription = "Transactions",
                    tint = Color.Black, modifier =
                        Modifier.size(24.dp)
                )
            },
            label = { Text(text = "Transactions", maxLines = 1, overflow = TextOverflow.Ellipsis) },
            selected = currentScreen == transactionsScreen,
            onClick = { transactionsScreen.navigateTo() },
        )
        NavigationRailItem(
            icon = {
                Icon(
                    imageResource(Res.drawable.sync),
                    contentDescription = "Sync",
                    tint = Color.Black, modifier =
                        Modifier.size(24.dp)
                )
            },
            label = { Text(text = "Sync", maxLines = 1, overflow = TextOverflow.Ellipsis) },
            selected = currentScreen == syncScreen,
            onClick = { syncScreen.navigateTo() },
        )
    }
}

@Composable
fun App() {
    navController = rememberNavController()
    var isLargeScreen by remember { mutableStateOf(false) }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        isLargeScreen = maxWidth > 800.dp
    }
    AlertManager()
    var currentScreen by remember { currentScreen }
    Scaffold(
        bottomBar = {
            AnimatedVisibility(visible = !isLargeScreen) {
                NavBar()
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            Row {
                AnimatedVisibility(visible = isLargeScreen) {
                    NavRail()
                }
                NavHost(navController = navController, 
                    startDestination = currentScreen.route) {
                    composable(cardsScreen.route) {
                        currentScreen = cardsScreen.check(currentScreen)
                    }
                    composable(calendarScreen.route) {
                        currentScreen = calendarScreen.check(currentScreen)
                    }
                    composable(transactionsScreen.route) {
                        currentScreen = transactionsScreen.check(currentScreen)
                    }
                    composable(syncScreen.route) {
                        currentScreen = syncScreen.check(currentScreen)
                    }
                }
            }
        }
    }
}

