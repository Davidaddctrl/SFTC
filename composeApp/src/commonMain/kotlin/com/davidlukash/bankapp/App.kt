package com.davidlukash.bankapp

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import bankappcompose.composeapp.generated.resources.Res
import bankappcompose.composeapp.generated.resources.payments
import com.davidlukash.bankapp.database.Category
import com.davidlukash.bankapp.entry.EntryType
import com.davidlukash.bankapp.screens.Screens
import com.davidlukash.bankapp.screens.Screens.calendarScreen
import com.davidlukash.bankapp.screens.Screens.cardsScreen
import com.davidlukash.bankapp.screens.Screens.syncScreen
import com.davidlukash.bankapp.screens.Screens.transactionsScreen
import io.ktor.client.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.LocalDate
import kotlinx.datetime.format.char
import kotlinx.serialization.json.Json
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.imageResource
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.slf4j.LoggerFactory
import java.util.logging.Logger
import kotlin.math.cos
import kotlin.math.sin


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

//The date format is needed for the calendar and transaction screens
val dateFormat = LocalDate.Format {
    dayOfMonth()
    char('/')
    monthNumber()
    char('/')
    year()
}

val pieChartEntries = mutableListOf<PieChartData>()

fun init() {
    cardsScreen.initialize()
    calendarScreen.initialize()
    transactionsScreen.initialize()
    syncScreen.initialize()
//    runBlocking {
//        val entries = db.entryDao().getEntriesByCard("Bank")
//        val categories = db.categoryDao().getAllCategoriesAsList()
//        val categoryMap = mutableMapOf<Category?, Float>()
//        entries.forEach { entry ->
//            if (entry.type == EntryType.SPENT) {
//                val selectedCategories = db.selectedCategoryDao().getByEntryUuidAsList(entry.id)
//                val categories = selectedCategories.mapNotNull { selectedCategory ->
//                    categories.find { selectedCategory.name == it.name }
//                }
//                categories.forEach { category ->
//                    categoryMap[category] = (categoryMap[category]?.toFloat() ?: 0f) + entry.money.toFloat()
//                }
//                if (categories.isEmpty()) {
//                    categoryMap[null] = (categoryMap[null]?.toFloat() ?: 0f) + entry.money.toFloat()
//                }
//            }
//        }
//        categoryMap.forEach { (category, value) ->
//            pieChartEntries.add(
//                PieChartData(
//                    value,
//                    category?.color ?: Color.Black,
//                    value.toString()
//                )
//            )
//        }
//    }
}

val client = HttpClient(CIO) {
    install(ContentNegotiation) {
        json(Json {
            prettyPrint = false
        })
    }
}
val currentScreen = mutableStateOf<Screen>(cardsScreen)


/**
 * A composable navigation item for the bottom navigation bar.
 *
 * @param icon A composable function that provides the icon.
 * @param label The label text for the navigation item.
 * @param screen The destination screen associated with this item.
 */
@Composable
fun RowScope.ShortNavigationBarItem(icon: @Composable () -> Unit, label: String, screen: Screen) {
    var currentScreen by remember { currentScreen }
    NavigationBarItem(
        icon = icon,
        label = { Text(text = label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        selected = currentScreen == screen,
        onClick = { screen.navigateTo() }
    )
}

@Composable
fun RowScope.ShortNavigationBarItem(icon: ImageVector, label: String, screen: Screen) {
    ShortNavigationBarItem(
        icon = {
            Icon(
                icon,
                contentDescription = label,
                tint = Color.Black,
                modifier = Modifier.size(24.dp)
            )
        },
        label = label,
        screen = screen
    )
}

@Composable
fun RowScope.ShortNavigationBarItem(icon: DrawableResource, label: String, screen: Screen) {
    ShortNavigationBarItem(
        icon = {
            Icon(
                imageResource(icon),
                contentDescription = label,
                tint = Color.Black,
                modifier = Modifier.size(24.dp)
            )
        },
        label = label,
        screen = screen
    )
}

lateinit var navController: NavHostController // This is global because all the screens need to access it

@Composable
fun NavBar() {
    NavigationBar(modifier = Modifier.scrollable(rememberScrollState(), Orientation.Horizontal)) {
        ShortNavigationBarItem(
            icon = Icons.Default.Person,
            label = "Accounts",
            screen = cardsScreen
        )
        ShortNavigationBarItem(
            icon = Icons.Default.DateRange,
            label = "Calendar",
            screen = calendarScreen
        )
        ShortNavigationBarItem(
            icon = Res.drawable.payments,
            label = "Transactions",
            screen = transactionsScreen
        )
        ShortNavigationBarItem(
            icon = Icons.Default.Person,
            label = "Sync",
            screen = syncScreen
        )
    }
}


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

/**
 * A composable navigation item for the side navigation rail.
 *
 * @param icon A composable function that provides the icon.
 * @param label The label text for the navigation item.
 * @param screen The destination screen associated with this item.
 */
@Composable
fun ShortNavigationRailItem(icon: @Composable () -> Unit, label: String, screen: Screen) {
    var currentScreen by remember { currentScreen }
    NavigationRailItem(
        icon = icon,
        label = { Text(text = label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        selected = currentScreen == screen,
        onClick = { screen.navigateTo() }
    )
}

@Composable
fun ShortNavigationRailItem(icon: ImageVector, label: String, screen: Screen) {
    ShortNavigationRailItem(
        icon = {
            Icon(
                icon,
                contentDescription = label,
                tint = Color.Black,
                modifier = Modifier.size(24.dp)
            )
        },
        label = label,
        screen = screen
    )
}

@Composable
fun ShortNavigationRailItem(icon: DrawableResource, label: String, screen: Screen) {
    ShortNavigationRailItem(
        icon = {
            Icon(
                imageResource(icon),
                contentDescription = label,
                tint = Color.Black,
                modifier = Modifier.size(24.dp)
            )
        },
        label = label,
        screen = screen
    )
}

@Composable
fun NavRail() {
    NavigationRail(modifier = Modifier.scrollable(rememberScrollState(), Orientation.Vertical).width(96.dp)) {
        ShortNavigationRailItem(
            icon = Icons.Default.Person,
            label = "Accounts",
            screen = cardsScreen
        )
        ShortNavigationRailItem(
            icon = Icons.Default.DateRange,
            label = "Calendar",
            screen = calendarScreen
        )
        ShortNavigationRailItem(
            icon = Res.drawable.payments,
            label = "Transactions",
            screen = transactionsScreen
        )
        ShortNavigationRailItem(
            icon = Icons.Default.Person,
            label = "Sync",
            screen = syncScreen
        )
    }
}

fun NavGraphBuilder.registerScreen(screen: Screen) {
    var currentScreen by currentScreen
    composable(screen.route) {
        currentScreen = screen
        screen.buildUI()
    }
}

data class PieChartData(val value: Float, val color: Color, val text: String)

@Composable
fun PieChart(
    data: List<PieChartData>,
    modifier: Modifier = Modifier.size(200.dp),
) {
    val total = data.map { it.value }.sum()
    val measurer = rememberTextMeasurer()
    val typography = MaterialTheme.typography

    Canvas(modifier) {
        var startAngle = 0f
        val centerX = size.width / 2
        val centerY = size.height / 2
        val radius = size.minDimension / 2 * 0.8f // Keep some padding inside
        val textRadius = radius * 0.9f // Slightly smaller than arc radius


        data.forEach { entry ->
            val angle = entry.value / total * 360f
            drawArc(
                color = entry.color,
                startAngle = startAngle,
                sweepAngle = angle,
                useCenter = true
            )

            // Calculate the angle for text placement (middle of arc)
            val textAngle = startAngle + angle / 2
            val radians = Math.toRadians(textAngle.toDouble())

            // Convert polar to Cartesian coordinates
            val textX = centerX + (textRadius * cos(radians)).toFloat()
            val textY = centerY + (textRadius * sin(radians)).toFloat()

            val layout = measurer.measure(
                text = entry.text,
                style = typography.bodyLarge
            )

            drawText(
                measurer,
                entry.text,
                topLeft = Offset(
                    textX - layout.size.width / 2,
                    textY - layout.size.height / 2
                ),
                style = typography.bodyLarge.copy(color = if (entry.color.light) Color.Black else Color.White)
            )
            startAngle += angle
        }
    }
}


@Preview
@Composable
fun PreviewPieChart() {
    PieChart(
        data = pieChartEntries,
        modifier = Modifier.aspectRatio(1f)
    )
}


val logger = LoggerFactory.getLogger("Logger")

//@Composable
//fun App() {
//    PreviewPieChart()
//}

@Composable
fun App() {
//    PreviewPieChart()
//    return
    navController = rememberNavController()
    var isLargeScreen by remember { mutableStateOf(false) }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        //Calculations for the Nav Rail
        isLargeScreen = maxWidth > 800.dp
    }
    AlertManager()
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
                    Screens.screens.forEach { screen ->
                        registerScreen(screen)
                    }
                }
            }
        }
    }
}

