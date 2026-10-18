package com.example.mangosenseai.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.mangosenseai.models.Grade
import com.example.mangosenseai.models.MangoRecord
import com.example.mangosenseai.models.Ripeness
import com.example.mangosenseai.ui.theme.MangoGreenDark
import com.example.mangosenseai.ui.theme.MangoGreenLight
import com.example.mangosenseai.ui.theme.MangoGreenPrimary
import com.example.mangosenseai.ui.theme.MangoYellow
import java.util.Date

import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection

class BottomBarCradleShape : Shape {
    override fun createOutline(
        size: androidx.compose.ui.geometry.Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val cradleRadius = with(density) { 38.dp.toPx() }
        val cradleDepth = with(density) { 26.dp.toPx() }
        val centerX = size.width / 2f

        val path = Path().apply {
            moveTo(0f, 0f)
            lineTo(centerX - cradleRadius - 12f, 0f)
            
            // Smooth cradle curve down
            cubicTo(
                centerX - cradleRadius + 4f, 0f,
                centerX - cradleRadius / 2f, cradleDepth,
                centerX, cradleDepth
            )
            // Smooth cradle curve up
            cubicTo(
                centerX + cradleRadius / 2f, cradleDepth,
                centerX + cradleRadius - 4f, 0f,
                centerX + cradleRadius + 12f, 0f
            )
            
            lineTo(size.width, 0f)
            lineTo(size.width, size.height)
            lineTo(0f, size.height)
            close()
        }
        return Outline.Generic(path)
    }
}

@Composable
fun MangoBottomNav(
    activeScreen: String,
    onNavClick: (String) -> Unit
) {
    val sideItems = listOf(
        Triple("dashboard", Icons.Outlined.Dashboard, "Dashboard"),
        Triple("analytics", Icons.Outlined.BarChart, "Analytics"),
        Triple("history", Icons.Outlined.History, "History"),
        Triple("settings", Icons.Outlined.Settings, "Settings")
    )

    val isScannerActive = activeScreen == "scanner"

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(88.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        // Bottom Bar Surface with Cradle Shape
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp),
            shape = BottomBarCradleShape(),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp,
            shadowElevation = 8.dp
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left 2 items
                sideItems.take(2).forEach { (route, icon, label) ->
                    val isActive = activeScreen == route
                    NavItemView(
                        route = route,
                        icon = icon,
                        label = label,
                        isActive = isActive,
                        onNavClick = onNavClick,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Center Spacer for Cradle Cutout
                Spacer(modifier = Modifier.width(72.dp))

                // Right 2 items
                sideItems.drop(2).forEach { (route, icon, label) ->
                    val isActive = activeScreen == route
                    NavItemView(
                        route = route,
                        icon = icon,
                        label = label,
                        isActive = isActive,
                        onNavClick = onNavClick,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Floating Center Scanner FAB Button
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 2.dp)
                .size(56.dp)
                .shadow(10.dp, CircleShape)
                .clip(CircleShape)
                .background(
                    if (isScannerActive) {
                        Brush.linearGradient(listOf(MangoGreenPrimary, Color(0xFF388E3C)))
                    } else {
                        Brush.linearGradient(listOf(MangoGreenPrimary, Color(0xFF66BB6A)))
                    }
                )
                .clickable { onNavClick("scanner") },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.CameraAlt,
                contentDescription = "Scanner",
                tint = Color.White,
                modifier = Modifier.size(26.dp)
            )
        }
    }
}

@Composable
private fun NavItemView(
    route: String,
    icon: ImageVector,
    label: String,
    isActive: Boolean,
    onNavClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxHeight()
            .clickable { onNavClick(route) },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (isActive) MangoGreenPrimary else Color.Gray,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
            color = if (isActive) MangoGreenPrimary else Color.Gray
        )
    }
}

@Composable
fun MangoTopAppBar(
    title: String,
    onBackClick: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp),
        color = Color.Transparent
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(listOf(MangoGreenDark, MangoGreenPrimary)),
                    RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
                )
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (onBackClick != null) {
                        IconButton(onClick = onBackClick) {
                            Icon(
                                Icons.Default.ChevronLeft,
                                contentDescription = "Back",
                                tint = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                    }
                    Text(
                        text = title,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 22.sp,
                        color = Color.White
                    )
                }
                Row {
                    actions()
                }
            }
        }
    }
}

@Composable
fun MangoStatCard(
    label: String,
    value: String,
    icon: ImageVector,
    iconColor: Color,
    bgColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .fillMaxHeight(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(bgColor, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                fontSize = 9.sp,
                color = Color.Gray,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun MangoRecordItem(
    record: MangoRecord,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = record.image,
                contentDescription = null,
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    VarietyBadge(record.variety)
                    RipenessBadge(record.ripeness)
                    GradeBadge(record.grade)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${record.size.label} · ${timeAgo(record.timestamp)}",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                    Text(
                        text = "${record.confidence}%",
                        fontWeight = FontWeight.Bold,
                        color = MangoGreenPrimary
                    )
                }
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.LightGray)
        }
    }
}

@Composable
fun MangoGridItem(
    record: MangoRecord,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            AsyncImage(
                model = record.image,
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp)),
                contentScale = ContentScale.Crop
            )
            Column(modifier = Modifier.padding(10.dp)) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    SmallBadge(record.variety, MangoYellow.copy(alpha = 0.2f), MangoGreenPrimary)
                    SmallBadge(record.ripeness.label, Color(record.ripeness.color).copy(alpha = 0.1f), Color(record.ripeness.color))
                    SmallBadge(record.grade.label, Color(record.grade.color).copy(alpha = 0.1f), Color(record.grade.color))
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = timeAgo(record.timestamp),
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                    Text(
                        text = "${record.confidence.toInt()}%",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = MangoGreenPrimary
                    )
                }
            }
        }
    }
}

@Composable
fun VarietyCollectionCard(
    variety: String,
    records: List<MangoRecord>,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(280.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // 2x2 Image Grid
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
            ) {
                val gridImages = records.take(4)
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(modifier = Modifier.weight(1f)) {
                        GridImage(gridImages.getOrNull(0)?.image, Modifier.weight(1f))
                        Spacer(modifier = Modifier.width(2.dp))
                        GridImage(gridImages.getOrNull(1)?.image, Modifier.weight(1f))
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(modifier = Modifier.weight(1f)) {
                        GridImage(gridImages.getOrNull(2)?.image, Modifier.weight(1f))
                        Spacer(modifier = Modifier.width(2.dp))
                        GridImage(gridImages.getOrNull(3)?.image, Modifier.weight(1f))
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "$variety Variety",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${records.size} classifications",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
                Icon(
                    Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = MangoGreenPrimary
                )
            }
        }
    }
}

@Composable
private fun GridImage(imageUrl: String?, modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize()) {
        if (imageUrl != null) {
            AsyncImage(
                model = imageUrl,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Gray.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Image,
                    contentDescription = null,
                    tint = Color.Gray.copy(alpha = 0.3f),
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

fun timeAgo(date: Date): String {
    val diff = System.currentTimeMillis() - date.time
    val seconds = diff / 1000
    val minutes = seconds / 60
    val hours = minutes / 60
    val days = hours / 24

    return when {
        seconds < 60 -> "Just now"
        minutes < 60 -> "${minutes}m ago"
        hours < 24 -> "${hours}h ago"
        days < 7 -> "${days}d ago"
        else -> {
            val cal = java.util.Calendar.getInstance().apply { time = date }
            "${cal.get(java.util.Calendar.DAY_OF_MONTH)}/${cal.get(java.util.Calendar.MONTH) + 1}/${cal.get(java.util.Calendar.YEAR)}"
        }
    }
}

@Composable
fun SmallBadge(text: String, bgColor: Color, textColor: Color) {
    Surface(
        color = bgColor,
        shape = CircleShape
    ) {
        Text(
            text = text,
            color = textColor,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun VarietyBadge(variety: String) {
    Surface(
        color = MangoYellow.copy(alpha = 0.2f),
        shape = CircleShape
    ) {
        Text(
            text = variety,
            color = MangoGreenPrimary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun RipenessBadge(ripeness: Ripeness) {
    Surface(
        color = Color(ripeness.color).copy(alpha = 0.1f),
        shape = CircleShape
    ) {
        Text(
            text = ripeness.label,
            color = Color(ripeness.color),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun GradeBadge(grade: Grade) {
    Surface(
        color = Color(grade.color).copy(alpha = 0.1f),
        shape = CircleShape
    ) {
        Text(
            text = grade.label,
            color = Color(grade.color),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
        )
    }
}
