package com.davidlukash.bankapp.experimental

//import androidx.compose.foundation.BorderStroke
//import androidx.compose.foundation.Canvas
//import androidx.compose.foundation.layout.*
//import androidx.compose.foundation.shape.RoundedCornerShape
//import androidx.compose.material3.MaterialTheme
//import androidx.compose.material3.Surface
//import androidx.compose.material3.Text
//import androidx.compose.runtime.Composable
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.geometry.Offset
//import androidx.compose.ui.graphics.Color
//import androidx.compose.ui.text.drawText
//import androidx.compose.ui.text.rememberTextMeasurer
//import androidx.compose.ui.text.style.TextAlign
//import androidx.compose.ui.unit.dp
//import com.davidlukash.bankapp.database.Category
//import com.davidlukash.bankapp.db
//import com.davidlukash.bankapp.entry.Entry
//import com.davidlukash.bankapp.entry.EntryType
//import com.davidlukash.bankapp.formatMoney
//import com.davidlukash.bankapp.light
//import kotlinx.coroutines.runBlocking
//import kotlinx.datetime.Clock
//import kotlinx.datetime.TimeZone
//import kotlinx.datetime.toLocalDateTime
//import org.jetbrains.compose.ui.tooling.preview.Preview
//import kotlin.math.cos
//import kotlin.math.round
//import kotlin.math.sin
//
//data class FullPieChart(val label: String, val data: MutableList<PieChartData>, val key: MutableMap<String, Color>)
//
//val pieCharts = mutableListOf<FullPieChart>()
//
//suspend fun categoryPieChart(entries: List<Entry>, categories: List<Category>, type: EntryType, label: String) {
//    val categoryMap = mutableMapOf<Category?, Float>()
//    entries.forEach { entry ->
//        if (entry.type == type) {
//            val selectedCategories = selectedCategoryDao.getByEntryUUIDAsList(entry.id)
//            val categories = selectedCategories.mapNotNull { selectedCategory ->
//                categories.find { selectedCategory.name == it.name }
//            }
//            categories.forEach { category ->
//                categoryMap[category] = (((categoryMap[category] ?: 0f) * 100 +
//                        entry.money.toFloat() * 100 / categories.size) / 100)
//            }
//            if (categories.isEmpty()) {
//                categoryMap[null] = ((categoryMap[null] ?: 0f) * 100 +
//                        entry.money.toFloat() * 100) / 100
//            }
//        }
//    }
//    var total = 0f
//    categoryMap.forEach { (_, value) ->
//        total = ((total * 100) + value * 100) / 100
//    }
//    val data = mutableListOf<PieChartData>()
//    val keyMap = mutableMapOf<String, Color>()
//    categoryMap.forEach { (category, _) ->
//        keyMap[category?.name ?: "Other"] = category?.color ?: Color.Black
//    }
//    println(keyMap)
//    pieCharts.add(
//        FullPieChart(
//            label,
//            data,
//            keyMap
//        )
//    )
//    categoryMap.forEach { (category, value) ->
//        data.add(
//            PieChartData(
//                value,
//                category?.color ?: Color.Black,
//                "${formatMoney(value.toDouble())}\n${round(value * 1000 / total) / 10}%"
//            )
//        )
//    }
//}
//
//
//fun spentEarnedPieChart(entries: List<Entry>) {
//    var spentTotal = 0f
//    var earnedTotal = 0f
//    entries.forEach { entry ->
//        if (entry.date <= Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date)
//            if (entry.type == EntryType.SPENT)
//                spentTotal = (spentTotal * 100 + entry.money.toFloat() * 100) / 100
//            else
//                earnedTotal = (earnedTotal * 100 + entry.money.toFloat() * 100) / 100
//    }
//    val data = mutableListOf<PieChartData>(
//        PieChartData(
//            spentTotal,
//            Color.Red,
//            "${formatMoney(spentTotal.toDouble())}\n${round(spentTotal * 1000 / (spentTotal + earnedTotal)) / 10}%"
//        ),
//        PieChartData(
//            earnedTotal,
//            Color.Green,
//            "${formatMoney(earnedTotal.toDouble())}\n${round(earnedTotal * 1000 / (spentTotal + earnedTotal)) / 10}%"
//        )
//    )
//    pieCharts.add(
//        FullPieChart(
//            "Spent and Earned",
//            data,
//            mutableMapOf(
//                "Spent" to Color.Red,
//                "Earned" to Color.Green
//            )
//        )
//    )
//}
//
//data class PieChartData(val value: Float, val color: Color, val text: String)
//
//@Composable
//fun PieChart(
//    data: List<PieChartData>,
//    modifier: Modifier = Modifier.size(200.dp),
//) {
//    val total = data.map { it.value }.sum()
//    val measurer = rememberTextMeasurer()
//    val typography = MaterialTheme.typography
//
//    Canvas(modifier) {
//        var startAngle = 0f
//        val centerX = size.width / 2
//        val centerY = size.height / 2
//        val radius = size.minDimension / 2 * 0.8f // Keep some padding inside
//        val textRadius = radius * 0.75f // Slightly smaller than arc radius
//
//
//        data.forEach { entry ->
//            val angle = entry.value / total * 360f
//            drawArc(
//                color = entry.color,
//                startAngle = startAngle,
//                sweepAngle = angle,
//                useCenter = true
//            )
//
//            // Calculate the angle for text placement (middle of arc)
//            val textAngle = startAngle + angle / 2
//            val radians = Math.toRadians(textAngle.toDouble())
//
//            // Convert polar to Cartesian coordinates
//            val textX = centerX + (textRadius * cos(radians)).toFloat()
//            val textY = centerY + (textRadius * sin(radians)).toFloat()
//
//            val layout = measurer.measure(
//                text = entry.text,
//                style = typography.bodySmall
//            )
//
//            drawText(
//                measurer,
//                entry.text,
//                topLeft = Offset(
//                    textX - layout.size.width / 2,
//                    textY - layout.size.height / 2
//                ),
//                style = typography.bodySmall.copy(color = if (entry.color.light) Color.Black else Color.White),
//            )
//            startAngle += angle
//        }
//    }
//}
//
//
//@OptIn(ExperimentalLayoutApi::class)
//@Preview
//@Composable
//fun PreviewPieChart() {
//    FlowRow(horizontalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.padding(8.dp)) {
//        pieCharts.forEach { (label, data, key) ->
//            Column(modifier = Modifier.width(350.dp)) {
//                Text(label, textAlign = TextAlign.Center, modifier = Modifier.width(350.dp))
//                PieChart(
//                    data = data,
//                    modifier = Modifier.size(350.dp)
//                )
//                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
//                    key.forEach { (label, color) ->
//                        Row(verticalAlignment = Alignment.CenterVertically) {
//                            Surface(
//                                modifier = Modifier
//                                    .size(30.dp)
//                                    .aspectRatio(2f),
//                                color = color,
//                                shape = RoundedCornerShape(6.dp),
//                                border = BorderStroke(2.dp, Color.Black)
//                            ) {}
//                            Spacer(Modifier.width(2.dp))
//                            Text(label)
//                        }
//                    }
//                }
//            }
//        }
//    }
//}
//
//fun pieChartInit() {
//    runBlocking {
//        val entries = entryDao.getByCardName("Bank")
//        val categories = categoryDao.getAllAsList()
//        categoryPieChart(
//            entries,
//            categories,
//            EntryType.SPENT,
//            "Spent By Category",
//        )
//        categoryPieChart(
//            entries,
//            categories,
//            EntryType.EARNED,
//            "Earned By Category",
//        )
//        spentEarnedPieChart(entries)
//    }
//}