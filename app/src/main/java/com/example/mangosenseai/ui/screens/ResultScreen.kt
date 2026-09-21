package com.example.mangosenseai.ui.screens

import android.net.Uri
import android.widget.Toast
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.mangosenseai.data.MangoRepository
import com.example.mangosenseai.models.MangoRecord
import com.example.mangosenseai.ui.theme.MangoGreenLight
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
    ) {
        // Image Section
        Box(modifier = Modifier.fillMaxWidth().height(220.dp)) {
            AsyncImage(
                model = imageUri ?: record.image,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.6f))))
            )
            IconButton(onClick = onBack, modifier = Modifier.padding(16.dp).size(36.dp).background(Color.Black.copy(alpha = 0.4f), CircleShape)) {
                Icon(Icons.Default.ChevronLeft, contentDescription = null, tint = Color.White)
            }
            Row(
                modifier = Modifier.align(Alignment.BottomStart).padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Badge(record.variety, MangoYellow)
                Badge(record.ripeness.label, Color(record.ripeness.color))
                Badge(record.grade.label, Color(record.grade.color))
                Badge(record.size.label, Color(0xFF607D8B))
            }
        }

        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            // Confidence Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(80.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(
                            progress = { record.confidence / 100f },
                            modifier = Modifier.fillMaxSize(),
                            color = MangoGreenPrimary,
                            strokeWidth = 7.dp,
                            trackColor = MangoGreenLight
                        )
                        Text(
                            text = "${record.confidence.toInt()}%",
                            fontWeight = FontWeight.ExtraBold,
                            color = MangoGreenPrimary
                        )
                    }
                    Spacer(modifier = Modifier.width(20.dp))
                    Column {
                        Text("CNN Confidence", color = Color.Gray, fontSize = 13.sp)
                        Text(
                            text = "${record.confidence}%",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 22.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Dimensions Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Dimensions",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        DimensionItem("Length", "${record.lengthCm} cm", Modifier.weight(1f))
                        DimensionItem("Width", "${record.widthCm} cm", Modifier.weight(1f))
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

