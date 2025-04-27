package com.davidlukash.bankapp.migrated.ui

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Scaffold
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowHeightSizeClass
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.*
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.createGraph
import bankappcompose.composeapp.generated.resources.Res
import bankappcompose.composeapp.generated.resources.payments
import bankappcompose.composeapp.generated.resources.payments_filled
import com.davidlukash.bankapp.migrated.ui.navigation.NavigationDrawer
import com.davidlukash.bankapp.migrated.ui.navigation.NavigationItemData
import com.davidlukash.bankapp.migrated.ui.screens.calendar.CalendarScreen
import com.davidlukash.bankapp.migrated.ui.screens.home.HomeScreen
import kotlinx.datetime.LocalDate
import kotlinx.datetime.format.char
import org.jetbrains.compose.resources.vectorResource
import java.math.BigDecimal

val dateFormat = LocalDate.Format {
    dayOfMonth()
    char('/')
    monthNumber()
    char('/')
    year()
}

infix fun Number.addRound(other: Number): Double = (
        BigDecimal(other.toDouble()) +
                BigDecimal(this.toDouble())
        ).toDouble()

@OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
val LocalWindowSizeClass = compositionLocalOf<WindowSizeClass> {
    WindowSizeClass.calculateFromSize(DpSize(1.dp, 1.dp))
}

@Composable
fun App() {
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
                HomeScreen(navController)
            }

            composable<Screen.TransactionsScreen> {

            }

            composable<Screen.CalendarScreen> {
                CalendarScreen()
            }
        }
    }

    val navigationData = listOf(
        NavigationItemData(
            screen = Screen.HomeScreen,
            filledIcon = Icons.Filled.Home,
            outlinedIcon = Icons.Outlined.Home,
            label = "Home"
        ),
        NavigationItemData(
            screen = Screen.CalendarScreen,
            filledIcon = Icons.Filled.DateRange,
            outlinedIcon = Icons.Outlined.DateRange,
            label = "Calendar"
        ),
        NavigationItemData(
            screen = Screen.TransactionsScreen,
            filledIcon = vectorResource(Res.drawable.payments_filled),
            outlinedIcon = vectorResource(Res.drawable.payments),
            label = "Transactions"
        )
    )

    Scaffold {
        NavigationDrawer(navController, drawerState, navigationData) {
            NavHost(
                navController, navGraph,
                enterTransition = { slideInVertically { it / 3 } + fadeIn() },
                exitTransition = { slideOutVertically { -it / 3 } + fadeOut() },
                popEnterTransition = { slideInVertically { -it / 3 } + fadeIn() },
                popExitTransition = { slideOutVertically { it / 3 } + fadeOut() },
            )
        }
    }
}