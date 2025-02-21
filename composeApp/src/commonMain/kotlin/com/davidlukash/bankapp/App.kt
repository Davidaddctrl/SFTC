package com.davidlukash.bankapp

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.davidlukash.bankapp.database.Settings
import com.davidlukash.bankapp.screens.Screens.cardsScreen
import com.davidlukash.bankapp.screens.Screens.screens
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
import org.slf4j.LoggerFactory
import java.math.BigDecimal


val db = getDatabase()
val bankCardState: MutableState<BankCard?> = mutableStateOf(null)
var currentBankCard: BankCard? by bankCardState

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


fun init() {
    screens.forEach { screen ->
        screen.initialize()
    }
}

val client = HttpClient(CIO) {
    install(ContentNegotiation) {
        json(Json {
            prettyPrint = false
            ignoreUnknownKeys = true
        })
    }
}
val currentScreen = mutableStateOf<Screen>(cardsScreen)

val Color.light: Boolean
    get() {
        val intColor = toArgb() // Convert Compose Color to ARGB Int
        val red = (intColor shr 16) and 0xFF
        val green = (intColor shr 8) and 0xFF
        val blue = intColor and 0xFF

        // Compute luminance
        val luminance = (0.299 * red + 0.587 * green + 0.114 * blue)

        return luminance > 128 // Threshold for light/dark distinction
    }

fun NavGraphBuilder.registerScreen(screen: Screen) {
    var currentScreen by currentScreen
    composable(screen.route) {
        currentScreen = screen
        screen.buildUI()
    }
}

val logger = LoggerFactory.getLogger("Logger")

//@Composable
//fun App() {
//    PreviewPieChart()
//}

@Composable
fun App() {
    AlertManager()
//    Recurring()
//    PreviewPieChart()
//    BottomNavigationWithOverflow()
//    return
    LaunchedEffect(Unit) {
        dispatchIO {
            if (settingsDao.getObject() == null)
                settingsDao.insert(
                    Settings()
                )
        }
    }
    navController = rememberNavController()
    var isLargeScreen by remember { mutableStateOf(false) }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        //Calculations for the Nav Rail
        isLargeScreen = maxWidth > 800.dp
    }
    var currentScreen by remember { currentScreen }
    Scaffold(
        bottomBar = {
            AnimatedVisibility(visible = !isLargeScreen) {
                NavBar()
            }
        },
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            Row {
                AnimatedVisibility(visible = isLargeScreen) {
                    NavRail()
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

