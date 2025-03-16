package com.davidlukash.bankapp

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.zIndex
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.davidlukash.bankapp.database.Settings
import com.davidlukash.bankapp.experimental.CurrentExperiment
import com.davidlukash.bankapp.experimental.PieChartExperiment
import com.davidlukash.bankapp.experimental.pieChartInit
import com.davidlukash.bankapp.navigation.NavDrawer
import com.davidlukash.bankapp.screens.CardsScreen
import com.davidlukash.bankapp.screens.LicenseScreen
import com.davidlukash.bankapp.screens.RecurringScreen
import com.davidlukash.bankapp.screens.SettingsScreen
import com.davidlukash.bankapp.screens.SyncScreen
import com.davidlukash.bankapp.screens.TransactionsScreen
import com.davidlukash.bankapp.screens.calendar.CalendarScreen
import io.ktor.client.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.datetime.format.char
import kotlinx.serialization.json.Json
import java.math.BigDecimal


val db = getDatabase()
val bankCardState: MutableState<BankCard?> = mutableStateOf(null)

/**
 * Runs the given suspend function on the IO dispatcher.
 */
inline fun dispatchIO(crossinline code: suspend () -> Unit) {
    CoroutineScope(Dispatchers.IO).launch {
        code()
    }
}

infix fun Number.addRound(other: Number): Double = (
        BigDecimal(other.toDouble()) +
                BigDecimal(this.toDouble())
        ).toDouble()

//The date format is needed for the calendar and transaction screens
val dateFormat = LocalDate.Format {
    dayOfMonth()
    char('/')
    monthNumber()
    char('/')
    year()
}

lateinit var navController: NavHostController // This is global because all the screens need to access it

val cardDao = db.cardDao()
val categoryDao = db.categoryDao()
val entryDao = db.entryDao()
val selectedCategoryDao = db.selectedCategoryDao()
val settingsDao = db.settingsDao()
val recurringTransactionDao = db.recurringTransactionDao()
val selectedRecurringCategoryDao = db.selectedRecurringCategoryDao()
val recurringOverrideDao = db.recurringOverrideDao()
val screens = listOf(
    CalendarScreen,
    CardsScreen,
    LicenseScreen,
    RecurringScreen,
    SettingsScreen,
    SyncScreen,
    TransactionsScreen
)


fun init() {
    screens.forEach { screen ->
        screen.initialize()
    }
    pieChartInit()
}

val client = HttpClient(CIO) {
    install(ContentNegotiation) {
        json(Json {
            prettyPrint = false
            ignoreUnknownKeys = true
        })
    }
}
val currentScreenState = mutableStateOf<Screen>(CardsScreen)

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
        screen.Display()
    }
}


//val logger = LoggerFactory.getLogger("Logger")

@Composable
inline fun Theme(crossinline content: @Composable () -> Unit) {

    MaterialTheme(
        colorScheme = if (isDarkTheme) darkColorScheme() else lightColorScheme(),
        typography = MaterialTheme.typography
    ) {
        content()
    }
}

val currentExperiment = CurrentExperiment.NONE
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
        LaunchedEffect(Unit) {
            dispatchIO {
                if (settingsDao.getObject() == null)
                    settingsDao.insert(
                        Settings()
                    )
            }
        }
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
                if (currentExperiment == CurrentExperiment.NONE)
                    NavDrawer()
            }
        ) {
            Scaffold { innerPadding ->
                Box(modifier = Modifier.padding(innerPadding)) {
                    if (currentExperiment == CurrentExperiment.NONE)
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
                        when (currentExperiment) {
                            CurrentExperiment.PIE_CHART -> {
                                PieChartExperiment()
                                return@Row
                            }

                            CurrentExperiment.NONE -> {}
                        }
                        NavHost(
                            navController = navController,
                            startDestination = currentScreen.route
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


