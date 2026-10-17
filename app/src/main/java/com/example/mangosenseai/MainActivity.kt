package com.example.mangosenseai

import android.content.Context
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.mangosenseai.data.MangoRepository
import com.example.mangosenseai.models.MangoRecord
import com.example.mangosenseai.models.SampleData
import com.example.mangosenseai.ui.components.MangoBottomNav
import com.example.mangosenseai.ui.components.MangoTopAppBar
import com.example.mangosenseai.ui.screens.*
import com.example.mangosenseai.ui.theme.MangoSenseAITheme
import androidx.compose.foundation.isSystemInDarkTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val prefs = getSharedPreferences("app_prefs", Context.MODE_PRIVATE)

        setContent {
            val systemDark = isSystemInDarkTheme()
            var isDarkTheme by remember {
                mutableStateOf(
                    if (prefs.contains("is_dark_theme")) {
                        prefs.getBoolean("is_dark_theme", false)
                    } else {
                        systemDark
                    }
                )
            }

            MangoSenseAITheme(darkTheme = isDarkTheme) {
                MangoApp(
                    isDarkTheme = isDarkTheme,
                    onToggleDarkTheme = { newValue ->
                        isDarkTheme = newValue
                        prefs.edit().putBoolean("is_dark_theme", newValue).apply()
                    }
                )
            }
        }
    }
}

@Composable
fun MangoApp(
    isDarkTheme: Boolean,
    onToggleDarkTheme: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val repository = remember { MangoRepository(context) }
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: "splash"
    
    val records = remember { mutableStateListOf<MangoRecord>() }
    var selectedRecord by remember { mutableStateOf<MangoRecord?>(null) }
    var capturedUri by remember { mutableStateOf<Uri?>(null) }
    var classificationResult by remember { mutableStateOf<MangoRecord?>(null) }
    var historyFilter by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        repository.getRecords().collect { fetchedRecords ->
            records.clear()
            records.addAll(fetchedRecords)
        }
    }

    val showBottomNav = currentRoute !in listOf("splash", "landing", "scanner", "processing", "result")
    val showTopBar = currentRoute in listOf("dashboard", "history", "analytics", "settings")

    Scaffold(
        topBar = {
            if (showTopBar) {
                val title = when (currentRoute) {
                    "dashboard" -> "Mangoriqsa"
                    "history" -> "Classified Mangoes"
                    "analytics" -> "Analytics"
                    "settings" -> "Settings"
                    else -> ""
                }
                MangoTopAppBar(title = title)
            }
        },
        bottomBar = {
            if (showBottomNav) {
                MangoBottomNav(
                    activeScreen = currentRoute,
                    onNavClick = { route ->
                        navController.navigate(route) {
                            historyFilter = null // Clear filter when using bottom nav
                            popUpTo(navController.graph.startDestinationId) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "splash",
            modifier = Modifier.padding(
                top = if (showTopBar) innerPadding.calculateTopPadding() else 0.dp,
                bottom = if (showBottomNav) innerPadding.calculateBottomPadding() else 0.dp
            )
        ) {
            composable("splash") {
                SplashScreen(onDone = { navController.navigate("landing") { popUpTo("splash") { inclusive = true } } })
            }
            composable("landing") {
                LandingScreen(onContinue = { navController.navigate("dashboard") { popUpTo("landing") { inclusive = true } } })
            }
            composable("dashboard") {
                DashboardScreen(
                    records = records,
                    onScanClick = { navController.navigate("scanner") },
                    onUploadClick = { navController.navigate("scanner") },
                    onViewAllClick = {
                        historyFilter = null
                        navController.navigate("history")
                    },
                    onRecordClick = { record ->
                        selectedRecord = record
                        navController.navigate("detail")
                    },
                    onVarietyClick = { variety ->
                        historyFilter = variety
                        navController.navigate("history")
                    }
                )
            }
            composable("scanner") {
                ScannerScreen(
                    onCapture = { uri ->
                        capturedUri = uri
                        navController.navigate("processing")
                    },
                    onBack = {
                        navController.popBackStack()
                    }
                )
            }
            composable("processing") {
                capturedUri?.let { uri ->
                    ProcessingScreen(
                        imageUri = uri,
                        onDone = { result ->
                            classificationResult = result
                            navController.navigate("result") {
                                popUpTo("scanner") { inclusive = false }
                            }
                        },
                        onError = {
                            navController.popBackStack()
                        },
                        onCancel = {
                            navController.popBackStack()
                        }
                    )
                }
            }
            composable("result") {
                classificationResult?.let { result ->
                    ResultScreen(
                        record = result,
                        imageUri = capturedUri,
                        onSave = { 
                            classificationResult = null
                            navController.navigate("dashboard") { popUpTo("dashboard") { inclusive = true } } 
                        },
                        onScanAgain = { 
                            classificationResult = null
                            navController.navigate("scanner") { popUpTo("scanner") { inclusive = true } } 
                        },
                        onBack = { 
                            classificationResult = null
                            navController.popBackStack() 
                        }
                    )
                }
            }
            composable("history") {
                HistoryScreen(
                    records = records,
                    onRecordClick = { record ->
                        selectedRecord = record
                        navController.navigate("detail")
                    },
                    initialSearchQuery = historyFilter
                )
            }
            composable("analytics") {
                AnalyticsScreen(records = records)
            }
            composable("settings") {
                SettingsScreen(
                    isDarkTheme = isDarkTheme,
                    onDarkThemeChange = onToggleDarkTheme
                )
            }
            composable("detail") {
                selectedRecord?.let { record ->
                    DetailScreen(record = record, onBack = { navController.popBackStack() })
                }
            }
        }
    }
}
