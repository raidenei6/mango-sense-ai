package com.example.mangosenseai.ui.screens

import androidx.compose.runtime.Composable
import com.example.mangosenseai.models.MangoRecord

@Composable
fun DetailScreen(record: MangoRecord, onBack: () -> Unit) {
    ResultScreen(
        record = record,
        onScanAgain = onBack,
        onBack = onBack
    )
}
