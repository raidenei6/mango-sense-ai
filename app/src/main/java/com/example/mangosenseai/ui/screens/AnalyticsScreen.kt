package com.example.mangosenseai.ui.screens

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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mangosenseai.ui.components.MangoStatCard
import com.example.mangosenseai.ui.theme.MangoGreenPrimary

@Composable
fun AnalyticsScreen() {
    var period by remember { mutableStateOf("weekly") }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F8F5))
            .verticalScroll(rememberScrollState())
    ) {
        // Period Toggle
        Surface(modifier = Modifier.fillMaxWidth(), color = Color.White) {
            Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("weekly", "monthly").forEach { p ->
                    Button(
                        onClick = { period = p },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (period == p) Color(0xFFE8F5E9) else Color(0xFFF5F8F5)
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
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MangoStatCard("Total Processed", "248", Icons.Default.Eco, MangoGreenPrimary, Color(0xFFE8F5E9), Modifier.weight(1f))
                MangoStatCard("Avg Confidence", "92.4%", Icons.Default.Analytics, Color(0xFF7B1FA2), Color(0xFFF3E5F5), Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MangoStatCard("Top Grade", "Grade A", Icons.Default.EmojiEvents, Color(0xFFFF9800), Color(0xFFFFF3E0), Modifier.weight(1f))
                MangoStatCard("Avg Size", "Large", Icons.Default.Inventory, Color(0xFF0288D1), Color(0xFFE1F5FE), Modifier.weight(1f))
            }

            // Trend Chart Placeholder
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "${period.replaceFirstChar { it.uppercase() }} Detection Trend",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Color(0xFF1A1A1A)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Box(modifier = Modifier.fillMaxWidth().height(120.dp).background(Color(0xFFF9FBF9), RoundedCornerShape(10.dp)), contentAlignment = Alignment.Center) {
                        Text("Trend Chart Placeholder", color = Color.LightGray, fontSize = 12.sp)
                    }
                }
            }

            // Pie Charts Row Placeholder
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                AnalyticsPiePlaceholder("Ripeness", Modifier.weight(1f))
                AnalyticsPiePlaceholder("Grade", Modifier.weight(1f))
            }
            
            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}

@Composable
fun AnalyticsPiePlaceholder(title: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = Color(0xFF1A1A1A)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Box(modifier = Modifier.size(90.dp).align(Alignment.CenterHorizontally).background(Color(0xFFF9FBF9), CircleShape), contentAlignment = Alignment.Center) {
                 Text("Pie", color = Color.LightGray, fontSize = 10.sp)
            }
        }
    }
}
