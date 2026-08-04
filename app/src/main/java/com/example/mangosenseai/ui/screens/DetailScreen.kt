package com.example.mangosenseai.ui.screens

import androidx.compose.runtime.Composable
import com.example.mangosenseai.models.MangoRecord

@Composable
fun DetailScreen(record: MangoRecord, onBack: () -> Unit) {
    // Detail screen is very similar to ResultScreen in the design
    // For now, reuse ResultScreen logic but with a "Back" behavior
    ResultScreen(
        record = record,
        onSave = onBack,
        onScanAgain = onBack,
        onBack = onBack
    )
}
