package com.example.mangosenseai.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mangosenseai.models.MangoRecord
import com.example.mangosenseai.ui.components.MangoRecordItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(records: List<MangoRecord>, onRecordClick: (MangoRecord) -> Unit) {
    var searchQuery by remember { mutableStateOf("") }
    
    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFF5F8F5))) {
        // Search Bar
        Box(modifier = Modifier.fillMaxWidth().background(Color.White).padding(16.dp)) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search by ripeness, grade, size...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray) },
                shape = RoundedCornerShape(14.dp),
                colors = TextFieldDefaults.colors(
                    unfocusedContainerColor = Color(0xFFF5F8F5),
                    focusedContainerColor = Color(0xFFF5F8F5),
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    focusedTextColor = Color(0xFF1A1A1A),
                    unfocusedTextColor = Color(0xFF1A1A1A)
                )
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp)
        ) {
            item {
                Text("${records.size} mangoes found", color = Color.Gray, fontSize = 13.sp)
            }
            items(records.filter { 
                it.ripeness.label.contains(searchQuery, ignoreCase = true) || 
                it.grade.label.contains(searchQuery, ignoreCase = true) ||
                it.size.label.contains(searchQuery, ignoreCase = true)
            }) { record ->
                MangoRecordItem(record = record, onClick = { onRecordClick(record) })
            }
        }
    }
}
