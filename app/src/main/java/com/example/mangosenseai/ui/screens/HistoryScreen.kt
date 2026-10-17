package com.example.mangosenseai.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mangosenseai.models.Grade
import com.example.mangosenseai.models.MangoRecord
import com.example.mangosenseai.models.Ripeness
import com.example.mangosenseai.models.Size
import com.example.mangosenseai.ui.components.MangoGridItem
import com.example.mangosenseai.ui.theme.MangoGreenPrimary
import com.example.mangosenseai.ui.theme.MangoYellow

enum class SortOption(val label: String) {
    NewestFirst("Newest First"),
    OldestFirst("Oldest First"),
    HighestConfidence("Highest Confidence"),
    LowestConfidence("Lowest Confidence")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    records: List<MangoRecord>,
    onRecordClick: (MangoRecord) -> Unit,
    initialSearchQuery: String? = null
) {
    var searchQuery by remember { mutableStateOf(initialSearchQuery ?: "") }
    var selectedVariety by remember { mutableStateOf<String?>(null) }
    var selectedGrade by remember { mutableStateOf<Grade?>(null) }
    var selectedRipeness by remember { mutableStateOf<Ripeness?>(null) }
    var selectedSize by remember { mutableStateOf<Size?>(null) }
    var selectedSort by remember { mutableStateOf(SortOption.NewestFirst) }
    var showFilterSheet by remember { mutableStateOf(false) }

    // Active filter count
    val activeFilterCount = (if (selectedVariety != null) 1 else 0) +
            (if (selectedGrade != null) 1 else 0) +
            (if (selectedRipeness != null) 1 else 0) +
            (if (selectedSize != null) 1 else 0) +
            (if (selectedSort != SortOption.NewestFirst) 1 else 0)

    val availableVarieties = remember(records) {
        records.map { it.variety.trim() }.filter { it.isNotBlank() && !it.equals("Unknown", ignoreCase = true) }.distinct()
    }

    val filteredRecords = remember(
        records,
        searchQuery,
        selectedVariety,
        selectedGrade,
        selectedRipeness,
        selectedSize,
        selectedSort
    ) {
        records.filter { record ->
            val matchesSearch = searchQuery.isBlank() ||
                    record.ripeness.label.contains(searchQuery, ignoreCase = true) ||
                    record.grade.label.contains(searchQuery, ignoreCase = true) ||
                    record.size.label.contains(searchQuery, ignoreCase = true) ||
                    record.variety.contains(searchQuery, ignoreCase = true)

            val matchesVariety = selectedVariety == null || record.variety.equals(selectedVariety, ignoreCase = true)
            val matchesGrade = selectedGrade == null || record.grade == selectedGrade
            val matchesRipeness = selectedRipeness == null || record.ripeness == selectedRipeness
            val matchesSize = selectedSize == null || record.size == selectedSize

            matchesSearch && matchesVariety && matchesGrade && matchesRipeness && matchesSize
        }.let { list ->
            when (selectedSort) {
                SortOption.NewestFirst -> list.sortedByDescending { it.timestamp }
                SortOption.OldestFirst -> list.sortedBy { it.timestamp }
                SortOption.HighestConfidence -> list.sortedByDescending { it.confidence }
                SortOption.LowestConfidence -> list.sortedBy { it.confidence }
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        // Search & Filter Header
        Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("Search variety, grade, ripeness...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Clear", tint = Color.Gray)
                                }
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = TextFieldDefaults.colors(
                            unfocusedContainerColor = MaterialTheme.colorScheme.background,
                            focusedContainerColor = MaterialTheme.colorScheme.background,
                            unfocusedIndicatorColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent
                        )
                    )

                    // Filter Sheet Button
                    BadgedBox(
                        badge = {
                            if (activeFilterCount > 0) {
                                Badge(containerColor = MangoGreenPrimary, contentColor = Color.White) {
                                    Text(activeFilterCount.toString())
                                }
                            }
                        }
                    ) {
                        IconButton(
                            onClick = { showFilterSheet = true },
                            modifier = Modifier
                                .size(52.dp)
                                .background(
                                    if (activeFilterCount > 0) MangoGreenPrimary.copy(alpha = 0.15f)
                                    else MaterialTheme.colorScheme.background,
                                    RoundedCornerShape(14.dp)
                                )
                        ) {
                            Icon(
                                Icons.Default.FilterList,
                                contentDescription = "Filter",
                                tint = if (activeFilterCount > 0) MangoGreenPrimary else Color.Gray
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Quick Filter Chips Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // "All" chip
                    FilterChip(
                        selected = selectedVariety == null && selectedGrade == null && selectedRipeness == null && selectedSize == null,
                        onClick = {
                            selectedVariety = null
                            selectedGrade = null
                            selectedRipeness = null
                            selectedSize = null
                        },
                        label = { Text("All") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MangoGreenPrimary,
                            selectedLabelColor = Color.White
                        )
                    )

                    // Quick Variety chips
                    availableVarieties.forEach { variety ->
                        FilterChip(
                            selected = selectedVariety == variety,
                            onClick = {
                                selectedVariety = if (selectedVariety == variety) null else variety
                            },
                            label = { Text(variety) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MangoGreenPrimary,
                                selectedLabelColor = Color.White
                            )
                        )
                    }

                    // Quick Grade chips
                    Grade.entries.forEach { grade ->
                        FilterChip(
                            selected = selectedGrade == grade,
                            onClick = {
                                selectedGrade = if (selectedGrade == grade) null else grade
                            },
                            label = { Text(grade.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MangoGreenPrimary,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }
        }

        // Grid List of Filtered Records
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(16.dp)
        ) {
            item(span = { GridItemSpan(2) }) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${filteredRecords.size} mangoes found",
                        color = Color.Gray,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                    if (activeFilterCount > 0 || searchQuery.isNotBlank()) {
                        TextButton(
                            onClick = {
                                searchQuery = ""
                                selectedVariety = null
                                selectedGrade = null
                                selectedRipeness = null
                                selectedSize = null
                                selectedSort = SortOption.NewestFirst
                            }
                        ) {
                            Text("Reset All", color = MangoGreenPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            items(filteredRecords) { record ->
                MangoGridItem(record = record, onClick = { onRecordClick(record) })
            }

            item(span = { GridItemSpan(2) }) {
                Spacer(modifier = Modifier.height(84.dp))
            }
        }

        // Filter Modal BottomSheet
        if (showFilterSheet) {
            ModalBottomSheet(
                onDismissRequest = { showFilterSheet = false },
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Filter & Sort", fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                        TextButton(
                            onClick = {
                                selectedVariety = null
                                selectedGrade = null
                                selectedRipeness = null
                                selectedSize = null
                                selectedSort = SortOption.NewestFirst
                            }
                        ) {
                            Text("Reset", color = Color.Red, fontWeight = FontWeight.Bold)
                        }
                    }

                    // Sort By
                    Text("Sort By", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SortOption.entries.forEach { option ->
                            FilterChip(
                                selected = selectedSort == option,
                                onClick = { selectedSort = option },
                                label = { Text(option.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MangoGreenPrimary,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }

                    // Variety Filter
                    if (availableVarieties.isNotEmpty()) {
                        Text("Variety", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            availableVarieties.forEach { variety ->
                                FilterChip(
                                    selected = selectedVariety == variety,
                                    onClick = {
                                        selectedVariety = if (selectedVariety == variety) null else variety
                                    },
                                    label = { Text(variety) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MangoGreenPrimary,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }
                    }

                    // Ripeness Filter
                    Text("Ripeness", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Ripeness.entries.forEach { ripeness ->
                            FilterChip(
                                selected = selectedRipeness == ripeness,
                                onClick = {
                                    selectedRipeness = if (selectedRipeness == ripeness) null else ripeness
                                },
                                label = { Text(ripeness.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color(ripeness.color),
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }

                    // Quality Grade Filter
                    Text("Quality Grade", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Grade.entries.forEach { grade ->
                            FilterChip(
                                selected = selectedGrade == grade,
                                onClick = {
                                    selectedGrade = if (selectedGrade == grade) null else grade
                                },
                                label = { Text(grade.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color(grade.color),
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }

                    // Size Filter
                    Text("Size", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Size.entries.forEach { size ->
                            FilterChip(
                                selected = selectedSize == size,
                                onClick = {
                                    selectedSize = if (selectedSize == size) null else size
                                },
                                label = { Text(size.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MangoGreenPrimary,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = { showFilterSheet = false },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MangoGreenPrimary)
                    ) {
                        Text("Apply Filters (${filteredRecords.size} Results)", fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
        }
    }
}
