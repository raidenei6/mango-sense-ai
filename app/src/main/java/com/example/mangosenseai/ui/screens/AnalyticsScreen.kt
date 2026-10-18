package com.example.mangosenseai.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mangosenseai.models.Grade
import com.example.mangosenseai.models.MangoRecord
import com.example.mangosenseai.models.Ripeness
import com.example.mangosenseai.ui.components.MangoStatCard
import com.example.mangosenseai.ui.theme.MangoGreenPrimary
import java.util.*

@Composable
fun AnalyticsScreen(records: List<MangoRecord>) {
    var period by remember { mutableStateOf("weekly") }
    
    val analyticsData = remember(records, period) {
        calculateAnalytics(records, period)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
    ) {
        // Period Toggle
        Surface(modifier = Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.surface) {
            Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("weekly", "monthly").forEach { p ->
                    Button(
                        onClick = { period = p },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (period == p) Color(0xFFE8F5E9) else MaterialTheme.colorScheme.background
                        )
                    ) {
                        Text(
                            text = p.replaceFirstChar { it.uppercase() },
                            color = if (period == p) MangoGreenPrimary else Color.Gray,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }

        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MangoStatCard("Total Processed", analyticsData.total.toString(), Icons.Default.Eco, MangoGreenPrimary, Color(0xFFE8F5E9), Modifier.weight(1f))
                MangoStatCard("Avg Confidence", "${String.format(Locale.US, "%.1f", analyticsData.avgConfidence)}%", Icons.Default.Analytics, Color(0xFF7B1FA2), Color(0xFFF3E5F5), Modifier.weight(1f))
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MangoStatCard("Top Grade", analyticsData.topGrade, Icons.Default.EmojiEvents, Color(0xFFFF9800), Color(0xFFFFF3E0), Modifier.weight(1f))
                MangoStatCard("Top Variety", analyticsData.topVariety, Icons.Default.Inventory, Color(0xFF0288D1), Color(0xFFE1F5FE), Modifier.weight(1f))
            }

            // Trend Chart
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "${period.replaceFirstChar { it.uppercase() }} Detection Trend",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    MangoTrendChart(data = analyticsData.trendData)
                }
            }

            // Distribution Row
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MangoPieCard("Ripeness", analyticsData.ripenessDist, Modifier.weight(1f))
                MangoPieCard("Grade", analyticsData.gradeDist, Modifier.weight(1f))
            }
            
            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}

@Composable
fun MangoTrendChart(data: List<Int>) {
    val maxVal = data.maxOrNull()?.coerceAtLeast(1) ?: 1
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        data.forEach { value ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(value.toFloat() / maxVal)
                    .background(MangoGreenPrimary.copy(alpha = 0.8f), RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
            )
        }
    }
}

@Composable
fun MangoPieCard(title: String, distribution: List<PieData>, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(16.dp))
            
            Box(modifier = Modifier.size(90.dp).align(Alignment.CenterHorizontally)) {
                MangoPieChart(distribution)
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                distribution.forEach { data ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(8.dp).background(data.color, CircleShape))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = data.label, fontSize = 9.sp, color = Color.Gray, modifier = Modifier.weight(1f))
                        Text(text = "${data.percent.toInt()}%", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }
    }
}

@Composable
fun MangoPieChart(data: List<PieData>) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        var startAngle = -90f
        data.forEach { segment ->
            val sweepAngle = segment.percent * 3.6f
            drawArc(
                color = segment.color,
                startAngle = startAngle,
                sweepAngle = sweepAngle,
                useCenter = false,
                style = Stroke(width = 25f)
            )
            startAngle += sweepAngle
        }
    }
}

data class PieData(val label: String, val percent: Float, val color: Color)

data class AnalyticsData(
    val total: Int,
    val avgConfidence: Float,
    val topGrade: String,
    val topVariety: String,
    val trendData: List<Int>,
    val ripenessDist: List<PieData>,
    val gradeDist: List<PieData>
)

private fun calculateAnalytics(records: List<MangoRecord>, period: String): AnalyticsData {
    if (records.isEmpty()) return AnalyticsData(0, 0f, "-", "-", emptyList(), emptyList(), emptyList())

    val total = records.size
    val avgConf = records.map { it.confidence }.average().toFloat()
    val topGrade = records.groupBy { it.grade }.maxByOrNull { it.value.size }?.key?.label ?: "-"
    val topVariety = records.groupBy { it.variety }.maxByOrNull { it.value.size }?.key ?: "-"

    // Trend calculation
    val trend = if (period == "weekly") {
        // Last 7 days
        val counts = MutableList(7) { 0 }
        val now = Calendar.getInstance()
        records.forEach { r ->
            val rCal = Calendar.getInstance().apply { time = r.timestamp }
            val diff = ((now.timeInMillis - rCal.timeInMillis) / (1000 * 60 * 60 * 24)).toInt()
            if (diff in 0..6) counts[6 - diff]++
        }
        counts
    } else {
        // Last 4 weeks
        val counts = MutableList(4) { 0 }
        val now = Calendar.getInstance()
        records.forEach { r ->
            val rCal = Calendar.getInstance().apply { time = r.timestamp }
            val diff = ((now.timeInMillis - rCal.timeInMillis) / (1000 * 60 * 60 * 24 * 7)).toInt()
            if (diff in 0..3) counts[3 - diff]++
        }
        counts
    }

    // Distribution calculation
    val ripenessDist = Ripeness.entries.map { r ->
        val count = records.count { it.ripeness == r }
        PieData(r.label, (count.toFloat() / total * 100), Color(r.color))
    }.filter { it.percent > 0 }

    val gradeDist = Grade.entries.map { g ->
        val count = records.count { it.grade == g }
        PieData(g.label, (count.toFloat() / total * 100), Color(g.color))
    }.filter { it.percent > 0 }

    return AnalyticsData(total, avgConf, topGrade, topVariety, trend, ripenessDist, gradeDist)
}
