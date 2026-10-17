package com.example.mangosenseai.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.util.Log
import java.io.File
import java.text.SimpleDateFormat
import java.util.*
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.mangosenseai.ui.theme.MangoGreenPrimary
import com.example.mangosenseai.ui.theme.MangoYellow

@Composable
fun ScannerScreen(
    onCapture: (Uri) -> Unit,
    onBack: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var capturedImageUri by remember { mutableStateOf<Uri?>(null) }

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted -> hasCameraPermission = granted }
    )

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            launcher.launch(Manifest.permission.CAMERA)
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = { uri ->
            if (uri != null) {
                capturedImageUri = uri
            }
        }
    )

    var flashOn by remember { mutableStateOf(false) }
    var zoomRatio by remember { mutableFloatStateOf(1f) }
    var cameraSelector by remember { mutableStateOf(CameraSelector.DEFAULT_BACK_CAMERA) }
    val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }
    var imageCapture: ImageCapture? by remember { mutableStateOf(null) }
    var camera: Camera? by remember { mutableStateOf(null) }

    // Surface provider holder
    var previewView: PreviewView? by remember { mutableStateOf(null) }

    // Re-bind camera when selector or permission changes
    LaunchedEffect(cameraSelector, hasCameraPermission, flashOn) {
        if (hasCameraPermission && previewView != null) {
            val cameraProvider = cameraProviderFuture.get()
            cameraProvider.unbindAll()

            val preview = Preview.Builder().build().also {
                it.setSurfaceProvider(previewView!!.surfaceProvider)
            }

            val capture = ImageCapture.Builder()
                .setFlashMode(if (flashOn) ImageCapture.FLASH_MODE_ON else ImageCapture.FLASH_MODE_OFF)
                .build()
            imageCapture = capture

            try {
                val boundCamera = cameraProvider.bindToLifecycle(
                    lifecycleOwner,
                    cameraSelector,
                    preview,
                    capture
                )
                camera = boundCamera
                boundCamera.cameraControl.enableTorch(flashOn)
                boundCamera.cameraControl.setZoomRatio(zoomRatio)
            } catch (e: Exception) {
                Log.e("ScannerScreen", "Use case binding failed", e)
            }
        }
    }

    // Update zoom when state changes
    LaunchedEffect(zoomRatio) {
        camera?.cameraControl?.setZoomRatio(zoomRatio)
    }

    fun takePhoto() {
        val capture = imageCapture ?: return

        val photoFile = File(
            context.cacheDir,
            SimpleDateFormat("yyyy-MM-dd-HH-mm-ss-SSS", Locale.US)
                .format(System.currentTimeMillis()) + ".jpg"
        )

        val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()

        capture.takePicture(
            outputOptions,
            ContextCompat.getMainExecutor(context),
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                    capturedImageUri = Uri.fromFile(photoFile)
                }

                override fun onError(exc: ImageCaptureException) {
                    Log.e("ScannerScreen", "Photo capture failed: ${exc.message}", exc)
                }
            }
        )
    }

    val infiniteTransition = rememberInfiniteTransition()
    val scanY by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        if (hasCameraPermission) {
            AndroidView(
                factory = { ctx ->
                    PreviewView(ctx).apply {
                        scaleType = PreviewView.ScaleType.FIT_CENTER
                        previewView = this
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        } else {
            // Placeholder if permission denied
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Camera permission required", color = Color.White)
            }
        }

        // Scan Overlay
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Box(modifier = Modifier.size(220.dp)) {
                // Viewfinder Corners
                ViewfinderCorners(modifier = Modifier.fillMaxSize(), color = MangoYellow)
                
                // Center Cross
                ViewfinderCross(modifier = Modifier.align(Alignment.Center), color = MangoYellow)
                
                // Scan Line
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.01f)
                        .align(Alignment.Center)
                        .offset(y = (220 * (scanY - 0.5f)).dp)
                        .background(Brush.horizontalGradient(listOf(Color.Transparent, MangoYellow, Color.Transparent)))
                )
            }
        }

        // Top Controls
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (onBack != null) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.size(40.dp).background(Color.Black.copy(alpha = 0.5f), CircleShape)
                    ) {
                        Icon(Icons.Default.ChevronLeft, contentDescription = "Back", tint = Color.White)
                    }
                }
                IconButton(
                    onClick = { flashOn = !flashOn },
                    modifier = Modifier.size(40.dp).background(if (flashOn) MangoYellow else Color.Black.copy(alpha = 0.5f), CircleShape)
                ) {
                    Icon(if (flashOn) Icons.Default.FlashOn else Icons.Default.FlashOff, contentDescription = null, tint = if (flashOn) Color.Black else Color.White)
                }
            }
            IconButton(
                onClick = { 
                    cameraSelector = if (cameraSelector == CameraSelector.DEFAULT_BACK_CAMERA) {
                        CameraSelector.DEFAULT_FRONT_CAMERA
                    } else {
                        CameraSelector.DEFAULT_BACK_CAMERA
                    }
                },
                modifier = Modifier.size(40.dp).background(Color.Black.copy(alpha = 0.5f), CircleShape)
            ) {
                Icon(Icons.Default.FlipCameraAndroid, contentDescription = null, tint = Color.White)
            }
        }

        // Hint
        Box(
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 140.dp)
                .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Text("Position mango within frame", color = Color.White, fontSize = 12.sp)
        }

        // Bottom Controls
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Color(0xFF111111))
                .padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Zoom Selector
            Row(
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                listOf(1f, 2f).forEach { ratio ->
                    val isSelected = zoomRatio == ratio
                    Surface(
                        onClick = { zoomRatio = ratio },
                        shape = CircleShape,
                        color = if (isSelected) MangoYellow else Color.Transparent,
                        contentColor = if (isSelected) Color.Black else Color.White,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "${ratio.toInt()}x",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.size(52.dp).clip(RoundedCornerShape(14.dp))) {
                    AsyncImage(model = "https://images.unsplash.com/photo-1553279768-865429fa0078?w=100", contentDescription = null, contentScale = ContentScale.Crop)
                }
                IconButton(
                    onClick = {
                        takePhoto()
                    },
                    modifier = Modifier.size(72.dp).background(Brush.linearGradient(listOf(MangoGreenPrimary, Color(0xFF66BB6A))), CircleShape)
                ) {
                    Icon(Icons.Default.Camera, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
                }
                IconButton(
                    onClick = { galleryLauncher.launch("image/*") },
                    modifier = Modifier.size(52.dp).background(Color.White.copy(alpha = 0.1f), RoundedCornerShape(14.dp))
                ) {
                    Icon(Icons.Default.Upload, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                }
            }
        }

        // Confirmation Overlay
        if (capturedImageUri != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White)
            ) {
                AsyncImage(
                    model = capturedImageUri,
                    contentDescription = "Captured image",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit
                )
                
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(32.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Button(
                        onClick = { capturedImageUri = null },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.DarkGray,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Retake")
                    }
                    
                    Button(
                        onClick = { onCapture(capturedImageUri!!) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MangoGreenPrimary,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Confirm")
                    }
                }
            }
        }
    }
}

@Composable
fun ViewfinderCross(modifier: Modifier = Modifier, color: Color) {
    val thickness = 2.dp
    val length = 20.dp
    
    Box(
        modifier = modifier
            .size(length),
        contentAlignment = Alignment.Center
    ) {
        // Horizontal line
        Box(
            modifier = Modifier
                .width(length)
                .height(thickness)
                .background(color, RoundedCornerShape(thickness / 2))
        )
        // Vertical line
        Box(
            modifier = Modifier
                .width(thickness)
                .height(length)
                .background(color, RoundedCornerShape(thickness / 2))
        )
    }
}

@Composable
fun ViewfinderCorners(modifier: Modifier = Modifier, color: Color) {
    Box(modifier = modifier) {
        // Top Left
        ViewfinderCorner(Modifier.align(Alignment.TopStart), color, isTop = true, isLeft = true)
        // Top Right
        ViewfinderCorner(Modifier.align(Alignment.TopEnd), color, isTop = true, isLeft = false)
        // Bottom Left
        ViewfinderCorner(Modifier.align(Alignment.BottomStart), color, isTop = false, isLeft = true)
        // Bottom Right
        ViewfinderCorner(Modifier.align(Alignment.BottomEnd), color, isTop = false, isLeft = false)
    }
}

@Composable
fun ViewfinderCorner(modifier: Modifier = Modifier, color: Color, isTop: Boolean, isLeft: Boolean) {
    val thickness = 3.dp
    val length = 24.dp
    
    Box(
        modifier = modifier
            .size(length)
    ) {
        // Horizontal line
        Box(
            modifier = Modifier
                .align(if (isTop) Alignment.TopStart else Alignment.BottomStart)
                .width(length)
                .height(thickness)
                .background(color, RoundedCornerShape(thickness / 2))
        )
        // Vertical line
        Box(
            modifier = Modifier
                .align(if (isLeft) Alignment.TopStart else Alignment.TopEnd)
                .width(thickness)
                .height(length)
                .background(color, RoundedCornerShape(thickness / 2))
        )
    }
}
