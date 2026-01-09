package com.example.emped

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import co.yml.charts.axis.AxisData
import co.yml.charts.common.model.Point
import co.yml.charts.ui.barchart.BarChart
import co.yml.charts.ui.barchart.models.BarChartData
import co.yml.charts.ui.barchart.models.BarData
import co.yml.charts.ui.linechart.LineChart
import co.yml.charts.ui.linechart.model.GridLines
import co.yml.charts.ui.linechart.model.IntersectionPoint
import co.yml.charts.ui.linechart.model.Line
import co.yml.charts.ui.linechart.model.LineChartData
import co.yml.charts.ui.linechart.model.LinePlotData
import co.yml.charts.ui.linechart.model.LineStyle
import co.yml.charts.ui.piechart.charts.PieChart
import co.yml.charts.ui.piechart.models.PieChartConfig
import co.yml.charts.ui.piechart.models.PieChartData
import co.yml.charts.common.model.PlotType
import com.google.firebase.firestore.FirebaseFirestore
import java.util.*

@Composable
fun AdminChartsScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Performance Insights",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF0F172A)
        )
        Spacer(modifier = Modifier.height(24.dp))
        AverageRatingByDeptChart()
        Spacer(modifier = Modifier.height(24.dp))
        PerformanceSplitChart()
        Spacer(modifier = Modifier.height(24.dp))
        MonthlyImprovementChart()
    }
}

@Composable
fun AverageRatingByDeptChart() {
    var chartData by remember { mutableStateOf<List<BarData>>(emptyList()) }
    val departments = listOf("Eng", "Des", "Mkt", "Ops")

    LaunchedEffect(Unit) {
        val db = FirebaseFirestore.getInstance()
        db.collection("employees").get().addOnSuccessListener { result ->
            val deptRatings = departments.associateWith { mutableListOf<Double>() }.toMutableMap()
            for (document in result) {
                val department = document.getString("department") ?: continue
                val rating = document.getDouble("rating") ?: continue
                if (deptRatings.containsKey(department)) {
                    deptRatings[department]?.add(rating)
                }
            }
            val avgRatings = deptRatings.mapValues { (_, ratings) -> if (ratings.isNotEmpty()) ratings.average() else 0.0 }
            chartData = departments.mapIndexed { index, dept ->
                BarData(
                    point = Point(index.toFloat(), (avgRatings[dept] ?: 0.0).toFloat()),
                    color = Color(0xFF3B82F6),
                    label = dept
                )
            }
        }
    }

    if (chartData.isNotEmpty()) {
        val xAxisData = AxisData.Builder()
            .axisStepSize(100.dp)
            .steps(chartData.size - 1)
            .bottomPadding(40.dp)
            .axisLabelAngle(20f)
            .labelData { i -> chartData[i].label }
            .build()
        val yAxisData = AxisData.Builder()
            .steps(5)
            .labelAndAxisLinePadding(20.dp)
            .axisOffset(20.dp)
            .labelData { i -> (i * 1).toString() } // Assuming max rating is 5
            .build()
        val barChartData = BarChartData(
            chartData = chartData,
            xAxisData = xAxisData,
            yAxisData = yAxisData
        )
        BarChart(modifier = Modifier.height(300.dp), barChartData = barChartData)
    }
}

@Composable
fun PerformanceSplitChart() {
    var high by remember { mutableStateOf(0f) }
    var med by remember { mutableStateOf(0f) }
    var low by remember { mutableStateOf(0f) }

    LaunchedEffect(Unit) {
        val db = FirebaseFirestore.getInstance()
        db.collection("employees").get().addOnSuccessListener { result ->
            var highCount = 0
            var medCount = 0
            var lowCount = 0
            for (document in result) {
                val rating = document.getDouble("rating") ?: 0.0
                when {
                    rating >= 4.0 -> highCount++
                    rating >= 3.0 -> medCount++
                    else -> lowCount++
                }
            }
            val total = highCount + medCount + lowCount
            if (total > 0) {
                high = highCount.toFloat() / total
                med = medCount.toFloat() / total
                low = lowCount.toFloat() / total
            }
        }
    }

    val pieChartData = PieChartData(
        slices = listOf(
            PieChartData.Slice("High", high, Color(0xFF22C55E)),
            PieChartData.Slice("Med", med, Color(0xFF3B82F6)),
            PieChartData.Slice("Low", low, Color(0xFFEF4444))
        ),
        plotType = PlotType.Donut
    )
    val pieChartConfig = PieChartConfig(
        isAnimationEnable = true,
        showSliceLabels = true,
        animationDuration = 1000
    )

    Card {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = "Performance Split", fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (high > 0 || med > 0 || low > 0) {
                    PieChart(
                        modifier = Modifier.size(150.dp),
                        pieChartData = pieChartData,
                        pieChartConfig = pieChartConfig
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(Color(0xFF22C55E)))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "High (${(high * 100).toInt()}%)")
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(Color(0xFF3B82F6)))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "Med (${(med * 100).toInt()}%)")
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(Color(0xFFEF4444)))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "Low (${(low * 100).toInt()}%)")
                    }
                }
            }
        }
    }
}

@Composable
fun MonthlyImprovementChart() {
    var points by remember { mutableStateOf<List<Point>>(emptyList()) }

    LaunchedEffect(Unit) {
        points = listOf(
            Point(0f, 3.8f),
            Point(1f, 4.0f),
            Point(2f, 4.2f),
            Point(3f, 4.1f),
            Point(4f, 4.5f),
            Point(5f, 4.7f)
        )
    }

    if (points.isNotEmpty()) {
        val steps = 5
        val xAxisData = AxisData.Builder()
            .axisStepSize(100.dp)
            .steps(points.size - 1)
            .labelData { i ->
                val month = Calendar.getInstance().apply { add(Calendar.MONTH, i - 5) }
                month.getDisplayName(Calendar.MONTH, Calendar.SHORT, Locale.getDefault()) ?: ""
            }
            .build()
        val yAxisData = AxisData.Builder()
            .steps(steps)
            .labelAndAxisLinePadding(20.dp)
            .labelData { i ->
                val value = i * (5.0 / steps)
                String.format(Locale.getDefault(), "%.1f", value)
            }
            .build()
        val lineChartData = LineChartData(
            linePlotData = LinePlotData(
                lines = listOf(
                    Line(
                        dataPoints = points,
                        lineStyle = LineStyle(color = Color(0xFF4F46E5)),
                        intersectionPoint = IntersectionPoint(color = Color(0xFF4F46E5))
                    )
                )
            ),
            xAxisData = xAxisData,
            yAxisData = yAxisData,
            gridLines = GridLines(color = Color.LightGray.copy(alpha = 0.5f))
        )
        Card {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "Monthly Improvement", fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(16.dp))
                LineChart(
                    modifier = Modifier.fillMaxSize().height(300.dp),
                    lineChartData = lineChartData
                )
            }
        }
    }
}