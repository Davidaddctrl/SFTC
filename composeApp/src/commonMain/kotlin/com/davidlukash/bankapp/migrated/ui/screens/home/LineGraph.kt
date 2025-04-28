package com.davidlukash.bankapp.migrated.ui.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.davidlukash.bankapp.migrated.database.entities.Account
import com.davidlukash.bankapp.rememberMarker
import com.patrykandpatrick.vico.multiplatform.cartesian.CartesianChartHost
import com.patrykandpatrick.vico.multiplatform.cartesian.Zoom
import com.patrykandpatrick.vico.multiplatform.cartesian.axis.HorizontalAxis
import com.patrykandpatrick.vico.multiplatform.cartesian.axis.VerticalAxis
import com.patrykandpatrick.vico.multiplatform.cartesian.data.CartesianChartModelProducer
import com.patrykandpatrick.vico.multiplatform.cartesian.data.CartesianValueFormatter
import com.patrykandpatrick.vico.multiplatform.cartesian.data.lineSeries
import com.patrykandpatrick.vico.multiplatform.cartesian.layer.LineCartesianLayer
import com.patrykandpatrick.vico.multiplatform.cartesian.layer.rememberLine
import com.patrykandpatrick.vico.multiplatform.cartesian.layer.rememberLineCartesianLayer
import com.patrykandpatrick.vico.multiplatform.cartesian.rememberCartesianChart
import com.patrykandpatrick.vico.multiplatform.cartesian.rememberVicoZoomState
import com.patrykandpatrick.vico.multiplatform.common.Fill
import com.patrykandpatrick.vico.multiplatform.common.Insets
import com.patrykandpatrick.vico.multiplatform.common.LegendItem
import com.patrykandpatrick.vico.multiplatform.common.component.ShapeComponent
import com.patrykandpatrick.vico.multiplatform.common.component.rememberShapeComponent
import com.patrykandpatrick.vico.multiplatform.common.component.rememberTextComponent
import com.patrykandpatrick.vico.multiplatform.common.data.ExtraStore
import com.patrykandpatrick.vico.multiplatform.common.rememberVerticalLegend
import com.patrykandpatrick.vico.multiplatform.common.shape.CorneredShape

private val BottomAxisLabelKey = ExtraStore.Key<List<String>>()

private val BottomAxisValueFormatter = CartesianValueFormatter { context, x, _ ->
    context.model.extraStore[BottomAxisLabelKey][x.toInt()]
}

private val LegendLabelKey = ExtraStore.Key<Set<String>>()

@Composable
fun LineGraph(account: Account, totalData: List<Double>, dates: List<String>, loading: Boolean = false) {
    val modelProducer = remember { CartesianChartModelProducer() }
    LaunchedEffect(Unit) {
        modelProducer.runTransaction {
            lineSeries {
                series(totalData)
            }
            extras { it[BottomAxisLabelKey] = dates }
            extras { extraStore -> extraStore[LegendLabelKey] = setOf("Total") }
        }
    }
    Column(
        modifier = Modifier.padding(8.dp).fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            account.name,
            modifier = Modifier.padding(bottom = 8.dp),
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Medium
            )
        )
        if (loading) {
            CircularProgressIndicator()
            return@Column
        }
        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
        val lineColors = listOf(
            account.color
        )
        val legendItemLabelComponent =
            rememberTextComponent(TextStyle(LocalContentColor.current, 18.sp, fontWeight = FontWeight.Medium))
        val zoomState = rememberVicoZoomState(
            zoomEnabled = false,
            initialZoom = Zoom.fixed(1f)
        )
        CartesianChartHost(
            chart =
                rememberCartesianChart(
                    rememberLineCartesianLayer(
                        LineCartesianLayer.LineProvider.series(
                            lineColors.map { color ->
                                LineCartesianLayer.rememberLine(
                                    fill = LineCartesianLayer.LineFill.single(Fill(color)),
                                    areaFill = null,
                                    pointProvider =
                                        LineCartesianLayer.PointProvider.single(
                                            LineCartesianLayer.Point(
                                                rememberShapeComponent(
                                                    Fill(color),
                                                    CorneredShape.Pill
                                                )
                                            )
                                        ),
                                )
                            }
                        )
                    ),
                    startAxis = VerticalAxis.rememberStart(),
                    bottomAxis =
                        HorizontalAxis.rememberBottom(
                            itemPlacer = remember { HorizontalAxis.ItemPlacer.segmented() },
                            valueFormatter = BottomAxisValueFormatter,
                        ),
                    legend =
                        rememberVerticalLegend(
                            items = { extraStore ->
                                extraStore[LegendLabelKey].forEachIndexed { index, label ->
                                    add(
                                        LegendItem(
                                            ShapeComponent(Fill(lineColors[index]), CorneredShape.Pill),
                                            legendItemLabelComponent,
                                            label,
                                        )
                                    )
                                }
                            },
                            padding = Insets(top = 8.dp),
                        ),
                    marker = rememberMarker(),
                ),
            modelProducer = modelProducer,
            zoomState = zoomState
        )
    }
}