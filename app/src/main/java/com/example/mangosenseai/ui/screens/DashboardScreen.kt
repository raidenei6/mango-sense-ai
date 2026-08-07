package com.example.mangosenseai.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mangosenseai.models.MangoRecord
import com.example.mangosenseai.ui.components.MangoRecordItem
import com.example.mangosenseai.ui.components.MangoStatCard
import com.example.mangosenseai.ui.theme.MangoGreenDark
import com.example.mangosenseai.ui.theme.MangoGreenPrimary
import com.example.mangosenseai.models.SampleData
import androidx.compose.ui.tooling.preview.Preview
import com.example.mangosenseai.ui.theme.MangoSenseAITheme
import java.util.Calendar
import java.util.Date

@Composable
fun DashboardScreen(
    records: List<MangoRecord>,
    onScanClick: () -> Unit,
    onUploadClick: () -> Unit,
    onViewAllClick: () -> Unit,
    onRecordClick: (MangoRecord) -> Unit
) {
    val weeklyData = remember(records) { calculateWeeklyData(records) }
    val currentDayIndex = remember { 
        val cal = Calendar.getInstance()
        // Calendar.DAY_OF_WEEK: 1=Sun, 2=Mon... 7=Sat
        // We want: 0=Mon, 1=Tue... 6=Sun
        val day = cal.get(Calendar.DAY_OF_WEEK)
        if (day == Calendar.SUNDAY) 6 else day - 2
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F8F5))
    ) {
        item {
            HeaderSection(onScanClick, onUploadClick)
        }

        item {
            StatsSection()
        }

        item {
            ChartSection(weeklyData, currentDayIndex)
        }

        item {
            RecentSection(records, onViewAllClick, onRecordClick)
        }
        
        item {
            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}

@Composable
fun HeaderSection(onScanClick: () -> Unit, onUploadClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.linearGradient(listOf(MangoGreenDark, MangoGreenPrimary)),
                RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
            )
            .padding(20.dp)
            .padding(bottom = 8.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = onScanClick,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFEB3B))
            ) {
                Icon(Icons.Default.CameraAlt, contentDescription = null, tint = MangoGreenDark, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Scan Mango", color = MangoGreenDark, fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = onUploadClick,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.15f))
            ) {
                Icon(Icons.Default.Upload, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Upload", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun StatsSection() {
    Column(modifier = Modifier.padding(20.dp)) {
        Text(
            text = "OVERVIEW",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Gray,
            letterSpacing = 0.8.sp
        )
        Spacer(modifier = Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MangoStatCard("Total Classified", "248", Icons.Default.Eco, MangoGreenPrimary, Color(0xFFE8F5E9), Modifier.weight(1f))
            MangoStatCard("Today's Scans", "12", Icons.Default.Camera, Color(0xFFFF9800), Color(0xFFFFF3E0), Modifier.weight(1f))
            MangoStatCard("Avg. Conf.", "94.2%", Icons.Default.Timeline, Color(0xFF7B1FA2), Color(0xFFF3E5F5), Modifier.weight(1f))
        }
    }
}

@Composable
fun ChartSection(data: List<Int>, currentDayIndex: Int) {
    var selectedDayIndex by remember { mutableIntStateOf(-1) }
    
    Card(
        modifier = Modifier
            .padding(horizontal = 20.dp)
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { selectedDayIndex = -1 }, // Clear selection when clicking card bg
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    text = "This Week",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = Color(0xFF1A1A1A)
                )
                Text(text = "${data.sum()} total", color = MangoGreenPrimary, fontWeight = FontWeight.Bold, fontSize = 11.sp)
            }
            Spacer(modifier = Modifier.height(14.dp))
            // Weekly Chart
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp), // Increased height for professional floating display
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                val days = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
                val maxVal = data.maxOrNull()?.coerceAtLeast(1) ?: 1
                
                data.forEachIndexed { index, value ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { selectedDayIndex = if (selectedDayIndex == index) -1 else index },
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            val barHeight = (value.toFloat() / maxVal * 60).dp
                            
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.6f)
                                    .height(barHeight)
                                    .background(
                                        if (index == currentDayIndex) MangoGreenPrimary else Color(0xFFA5D6A7),
                                        RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)
                                    )
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = days[index],
                                fontSize = 10.sp,
                                color = if (index == currentDayIndex) MangoGreenPrimary else Color.Gray,
                                fontWeight = if (index == currentDayIndex) FontWeight.Bold else FontWeight.Medium
                            )
                        }

                        if (selectedDayIndex == index) {
                            val barHeight = (value.toFloat() / maxVal * 60).dp
                            // Professional floating tooltip
                            Card(
                                shape = RoundedCornerShape(8.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF333333)),
                                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                                modifier = Modifier
                                    .padding(bottom = barHeight + 35.dp) // Float above the bar
                                    .align(Alignment.BottomCenter)
                            ) {
                                Text(
                                    text = value.toString(),
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun calculateWeeklyData(records: List<MangoRecord>): List<Int> {
    val counts = MutableList(7) { 0 }
    
    // Set to current Monday
    val monday = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
        
        val dayOfWeek = get(Calendar.DAY_OF_WEEK)
        if (dayOfWeek == Calendar.SUNDAY) {
            add(Calendar.DATE, -6)
        } else {
            add(Calendar.DATE, -(dayOfWeek - Calendar.MONDAY))
        }
    }

    val nextMonday = (monday.clone() as Calendar).apply {
        add(Calendar.DATE, 7)
    }

    records.forEach { record ->
        val recordCal = Calendar.getInstance().apply { time = record.timestamp }
        if (recordCal.after(monday) && recordCal.before(nextMonday)) {
            val day = recordCal.get(Calendar.DAY_OF_WEEK)
            val index = if (day == Calendar.SUNDAY) 6 else day - 2
            if (index in 0..6) {
                counts[index]++
            }
        }
    }
    
    return counts
}

@Composable
fun RecentSection(
    records: List<MangoRecord>,
    onViewAllClick: () -> Unit,
    onRecordClick: (MangoRecord) -> Unit
) {
    Column(modifier = Modifier.padding(20.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Recent Classifications",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = Color(0xFF1A1A1A)
            )
            TextButton(onClick = onViewAllClick) {
                Text(text = "View all", color = MangoGreenPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MangoGreenPrimary, modifier = Modifier.size(14.dp))
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            records.take(3).forEach { record ->
                MangoRecordItem(record = record, onClick = { onRecordClick(record) })
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DashboardScreenPreview() {
    MangoSenseAITheme {
        DashboardScreen(
            records = SampleData.records,
            onScanClick = {},
            onUploadClick = {},
            onViewAllClick = {},
            onRecordClick = {}
        )
    }
}
