package com.example.mangosenseai.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.mangosenseai.data.MangoRepository
import com.example.mangosenseai.models.MangoRecord
import com.example.mangosenseai.ui.theme.MangoGreenDark
import com.example.mangosenseai.ui.theme.MangoGreenPrimary
import com.example.mangosenseai.ui.theme.MangoYellow
import kotlinx.coroutines.launch

@Composable
fun ResultScreen(
    record: MangoRecord,
    imageUri: Uri? = null,
    onSave: () -> Unit,
    onScanAgain: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val repository = remember { MangoRepository(context) }
    var isSaving by remember { mutableStateOf(false) }
    var showFullScreenImage by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
    ) {
        // Image Section
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .clickable { showFullScreenImage = true }
        ) {
            AsyncImage(
                model = imageUri ?: record.image,
                contentDescription = "Tap to view full image",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.6f))))
            )
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .padding(16.dp)
                    .size(36.dp)
                    .background(Color.Black.copy(alpha = 0.4f), CircleShape)
            ) {
                Icon(Icons.Default.ChevronLeft, contentDescription = null, tint = Color.White)
            }

            // Fullscreen Expand Icon Badge
            Surface(
                onClick = { showFullScreenImage = true },
                shape = CircleShape,
                color = Color.Black.copy(alpha = 0.5f),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
                    .size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Default.Fullscreen,
                        contentDescription = "View Full Image",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Badge(record.variety, MangoYellow)
                Badge(record.ripeness.label, Color(record.ripeness.color))
                Badge(record.grade.label, Color(record.grade.color))
                Badge(record.size.label, Color(0xFF607D8B))
            }
        }

        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            // Model Confidence Breakdown Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "CNN Model Confidence",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    val varConfPct = String.format(java.util.Locale.US, "%.1f%%", record.varietyConfidence * 100f)
                    val ripeConfPct = String.format(java.util.Locale.US, "%.1f%%", record.ripenessConfidence * 100f)
                    val gradeConfPct = String.format(java.util.Locale.US, "%.1f%%", record.gradeConfidence * 100f)
                    val sizeConfPct = String.format(java.util.Locale.US, "%.1f%%", record.sizeConfidence * 100f)

                    ConfidenceRow("Variety", record.variety, varConfPct, MangoYellow)
                    Spacer(modifier = Modifier.height(8.dp))
                    ConfidenceRow("Ripeness", record.ripeness.label, ripeConfPct, Color(record.ripeness.color))
                    Spacer(modifier = Modifier.height(8.dp))
                    ConfidenceRow("Quality Grade", record.grade.label, gradeConfPct, Color(record.grade.color))
                    Spacer(modifier = Modifier.height(8.dp))
                    ConfidenceRow("Size", record.size.label, sizeConfPct, Color(0xFF607D8B))
                }
            }

            // Dimensions Card
            val displayLength = record.lengthCm.replace(" cm", "").ifBlank { "--" }
            val displayWidth = record.widthCm.replace(" cm", "").ifBlank { "--" }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Estimated Dimensions",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        DimensionItem("Length", if (displayLength != "--") "$displayLength cm" else "--", Modifier.weight(1f))
                        DimensionItem("Width", if (displayWidth != "--") "$displayWidth cm" else "--", Modifier.weight(1f))
                    }
                }
            }

            // Actions
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = {
                        if (imageUri != null) {
                            scope.launch {
                                isSaving = true
                                val result = repository.uploadAndSave(imageUri, record)
                                isSaving = false
                                result.onSuccess {
                                    Toast.makeText(context, "Saved Successfully!", Toast.LENGTH_SHORT).show()
                                    onSave()
                                }.onFailure {
                                    Toast.makeText(context, "Failed to save: ${it.message}", Toast.LENGTH_LONG).show()
                                }
                            }
                        }
                    },
                    modifier = Modifier.weight(1f).height(54.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MangoGreenPrimary),
                    enabled = !isSaving
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White, strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Save", fontWeight = FontWeight.Bold)
                    }
                }
                OutlinedButton(
                    onClick = { },
                    modifier = Modifier.weight(1f).height(54.dp),
                    shape = RoundedCornerShape(16.dp),
                    border = ButtonDefaults.outlinedButtonBorder.copy(
                        brush = Brush.verticalGradient(
                            listOf(
                                MaterialTheme.colorScheme.outline,
                                MaterialTheme.colorScheme.outline
                            )
                        )
                    )
                ) {
                    Icon(
                        Icons.Default.Share,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Share",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            
            Button(
                onClick = onScanAgain,
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF1F8E9))
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null, tint = MangoGreenPrimary, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Scan Again", color = MangoGreenPrimary, fontWeight = FontWeight.Bold)
            }
        }
    }

    // Full Screen Image Modal Dialog
    if (showFullScreenImage) {
        Dialog(
            onDismissRequest = { showFullScreenImage = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
            ) {
                AsyncImage(
                    model = imageUri ?: record.image,
                    contentDescription = "Full Image View",
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(vertical = 40.dp),
                    contentScale = ContentScale.Fit
                )
                
                // Top Close Button
                IconButton(
                    onClick = { showFullScreenImage = false },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .statusBarsPadding()
                        .padding(16.dp)
                        .size(40.dp)
                        .background(Color.White.copy(alpha = 0.2f), CircleShape)
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                }

                // Bottom Caption
                Surface(
                    color = Color.Black.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 32.dp)
                        .padding(horizontal = 20.dp)
                ) {
                    Text(
                        text = "Full Image View · ${record.variety}",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ConfidenceRow(category: String, label: String, percentage: String, accentColor: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.03f), RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(category, fontSize = 11.sp, color = Color.Gray)
            Text(label, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
        }
        Surface(color = accentColor.copy(alpha = 0.15f), shape = CircleShape) {
            Text(
                text = percentage,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.sp,
                color = if (accentColor == MangoYellow) MangoGreenDark else accentColor,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
fun Badge(text: String, color: Color) {
    val contentColor = if (color == MangoYellow) Color.Black else Color.White
    Surface(color = color, shape = CircleShape) {
        Text(
            text = text,
            color = contentColor,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun DimensionItem(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .background(
                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f),
                RoundedCornerShape(12.dp)
            )
            .padding(12.dp)
    ) {
        Icon(
            Icons.Default.Straighten,
            contentDescription = null,
            tint = Color(0xFFFF9800),
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = label,
            color = Color.Gray,
            fontSize = 10.sp
        )
    }
}
