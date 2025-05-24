package com.davidlukash.bankapp.migrated.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowHeightSizeClass
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.createGraph
import bankappcompose.composeapp.generated.resources.Res
import bankappcompose.composeapp.generated.resources.category
import bankappcompose.composeapp.generated.resources.category_filled
import bankappcompose.composeapp.generated.resources.payments
import bankappcompose.composeapp.generated.resources.payments_filled
import com.davidlukash.bankapp.migrated.ViewModelFactory
import com.davidlukash.bankapp.migrated.ui.navigation.NavigationDrawer
import com.davidlukash.bankapp.migrated.ui.navigation.NavigationItemData
import com.davidlukash.bankapp.migrated.ui.screens.calendar.CalendarScreen
import com.davidlukash.bankapp.migrated.ui.screens.categories.CategoriesScreen
import com.davidlukash.bankapp.migrated.ui.screens.home.HomeScreen
import com.davidlukash.bankapp.migrated.viewmodels.GlobalViewModel
import com.davidlukash.bankapp.mixColors
import kotlinx.datetime.LocalDate
import kotlinx.datetime.format.DayOfWeekNames
import kotlinx.datetime.format.MonthNames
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

val moreInfoDateFormat = LocalDate.Format {
    dayOfWeek(DayOfWeekNames.ENGLISH_ABBREVIATED)
    char(' ')
    dayOfMonth()
    char(' ')
    monthName(MonthNames.ENGLISH_ABBREVIATED)
    char(' ')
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

@OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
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

            composable<Screen.CategoriesScreen> {
                CategoriesScreen()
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
        ),
        NavigationItemData(
            screen = Screen.CategoriesScreen,
            filledIcon = vectorResource(Res.drawable.category_filled),
            outlinedIcon = vectorResource(Res.drawable.category),
            label = "Categories"
        )
    )

    val globalViewModel: GlobalViewModel = viewModel(factory = ViewModelFactory)
    val account by globalViewModel.currentAccountFlow.collectAsState(null)
    val surfaceColor by animateColorAsState(
        account?.color?.let { color ->
            mixColors(MaterialTheme.colorScheme.surface, color, 0.025f)
        } ?: MaterialTheme.colorScheme.surface,
        animationSpec = tween(durationMillis = 500)
    )

    Scaffold(
        containerColor = Color.Transparent
    ) {
        MaterialTheme(
            colorScheme = MaterialTheme.colorScheme.copy(
                surface = surfaceColor,
            )
        ) {
            CompositionLocalProvider(
                LocalContentColor provides MaterialTheme.colorScheme.onSurface,
            ) {
                NavigationDrawer(navController, drawerState, navigationData) {
                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                        val windowSizeClass = WindowSizeClass.calculateFromSize(DpSize(maxWidth, maxHeight))
                        CompositionLocalProvider(
                            LocalWindowSizeClass provides windowSizeClass,
                        ) {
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
            }
        }
    }
}