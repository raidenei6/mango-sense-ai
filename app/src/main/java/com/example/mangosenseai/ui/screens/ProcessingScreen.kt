package com.example.mangosenseai.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Circle
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mangosenseai.data.MangoRepository
import com.example.mangosenseai.models.MangoRecord
import com.example.mangosenseai.ui.theme.MangoGreenPrimary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun ProcessingScreen(
    imageUri: Uri,
    onDone: (MangoRecord) -> Unit,
    onError: () -> Unit
) {
    val context = LocalContext.current
    val repository = remember { MangoRepository(context) }
    var progress by remember { mutableStateOf(0f) }
    var currentStep by remember { mutableStateOf(0) }
    
    val steps = listOf("Uploading Image", "Sending to API", "Running CNN Model", "Receiving Prediction", "Processing Complete")

    LaunchedEffect(Unit) {
        // Animation for visual progress
        val animationJob = launch {
            for (i in 0..90 step 1) {
                progress = i / 100f
                currentStep = (progress * 4).toInt()
                delay(100)
            }
        }

        val result = repository.classifyImage(imageUri)
        
        animationJob.cancel()
        
        result.onSuccess { record ->
            progress = 1f
            currentStep = 4
            delay(500)
            onDone(record)
        }.onFailure {
            Toast.makeText(context, "Classification failed: ${it.message}", Toast.LENGTH_LONG).show()
            onError()
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFFF1F8E9), Color(0xFFF9FBF9)))),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(contentAlignment = Alignment.Center) {
            CircularProgressIndicator(
                progress = { progress },
                modifier = Modifier.size(140.dp),
                color = MangoGreenPrimary,
                strokeWidth = 8.dp,
                trackColor = Color(0xFFE8F5E9)
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.Eco, contentDescription = null, tint = MangoGreenPrimary, modifier = Modifier.size(28.dp))
                Text("${(progress * 100).toInt()}%", fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        Text("Analyzing Mango", fontWeight = FontWeight.Bold, fontSize = 20.sp)
        Text("CNN Model v2.4.1 · Est. 1.2s", color = Color.Gray, fontSize = 13.sp)
        
        Spacer(modifier = Modifier.height(32.dp))
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            steps.forEachIndexed { index, step ->
                val isDone = index < currentStep
                val isActive = index == currentStep
                
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = if (isDone) Color(0xFFE8F5E9) else if (isActive) Color.White else Color.White.copy(alpha = 0.5f),
                    shadowElevation = if (isActive) 2.dp else 0.dp,
                    border = if (isActive) ButtonDefaults.outlinedButtonBorder.copy(brush = Brush.verticalGradient(listOf(Color(0xFFC8E6C9), Color(0xFFC8E6C9)))) else null
                ) {
                    Row(modifier = Modifier.padding(12.dp, 16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(32.dp).background(if (isDone) MangoGreenPrimary else if (isActive) Color(0xFFE8F5E9) else Color(0xFFF5F5F5), RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                if (isDone) Icons.Default.CheckCircle else Icons.Default.Circle,
                                contentDescription = null,
                                tint = if (isDone) Color.White else if (isActive) MangoGreenPrimary else Color.LightGray,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Text(
                            text = step,
                            fontWeight = if (isDone || isActive) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (isDone) MangoGreenPrimary else if (isActive) Color.Black else Color.LightGray,
                            fontSize = 13.sp
                        )
                        if (isDone) {
                            Spacer(modifier = Modifier.weight(1f))
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MangoGreenPrimary, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}
