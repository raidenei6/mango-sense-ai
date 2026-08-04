package com.example.mangosenseai.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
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

@Composable
fun DashboardScreen(
    records: List<MangoRecord>,
    onScanClick: () -> Unit,
    onUploadClick: () -> Unit,
    onViewAllClick: () -> Unit,
    onRecordClick: (MangoRecord) -> Unit
) {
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
            ChartSection()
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
fun ChartSection() {
    Card(
        modifier = Modifier
            .padding(horizontal = 20.dp)
            .fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = "This Week", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text(text = "85 total", color = MangoGreenPrimary, fontWeight = FontWeight.Bold, fontSize = 11.sp)
            }
            Spacer(modifier = Modifier.height(14.dp))
            // Weekly Chart
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(90.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                val data = listOf(8, 14, 11, 19, 22, 7, 4)
                val days = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
                
                data.forEachIndexed { index, value ->
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height((value * 2.5).dp) // Scaled height for better visibility
                                .background(
                                    if (index == 4) MangoGreenPrimary else Color(0xFFA5D6A7),
                                    RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)
                                )
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = days[index],
                            fontSize = 10.sp,
                            color = Color.Gray,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RecentSection(
    records: List<MangoRecord>,
    onViewAllClick: () -> Unit,
    onRecordClick: (MangoRecord) -> Unit
) {
    Column(modifier = Modifier.padding(20.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(text = "Recent Classifications", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            TextButton(onClick = onViewAllClick) {
                Text(text = "View all", color = MangoGreenPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MangoGreenPrimary, modifier = Modifier.size(14.dp))
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            records.take(4).forEach { record ->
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
