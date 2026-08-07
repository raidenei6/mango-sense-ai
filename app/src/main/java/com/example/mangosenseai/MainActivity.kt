package com.example.mangosenseai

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

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MangoSenseAITheme {
                MangoApp()
            }
        }
    }
}

@Composable
fun MangoApp() {
    val context = LocalContext.current
    val repository = remember { MangoRepository(context) }
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: "splash"
    
    val records = remember { mutableStateListOf<MangoRecord>() }
    var selectedRecord by remember { mutableStateOf<MangoRecord?>(null) }
    var capturedUri by remember { mutableStateOf<Uri?>(null) }

    LaunchedEffect(Unit) {
        repository.getRecords().collect { fetchedRecords ->
            records.clear()
            records.addAll(fetchedRecords)
        }
    }

    val showBottomNav = currentRoute !in listOf("splash", "landing", "scanner", "processing", "result")
    val showTopBar = currentRoute in listOf("history", "analytics", "settings")

    Scaffold(
        containerColor = Color.White,
        topBar = {
            if (showTopBar) {
                val title = when (currentRoute) {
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
            modifier = Modifier.padding(innerPadding)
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
                    onViewAllClick = { navController.navigate("history") },
                    onRecordClick = { record ->
                        selectedRecord = record
                        navController.navigate("detail")
                    }
                )
            }
            composable("scanner") {
                ScannerScreen(onCapture = { uri ->
                    capturedUri = uri
                    navController.navigate("processing")
                })
            }
            composable("processing") {
                ProcessingScreen(onDone = {
                    navController.navigate("result") {
                        popUpTo("scanner") { inclusive = false }
                    }
                })
            }
            composable("result") {
                ResultScreen(
                    record = SampleData.records[0], // Mock result
                    imageUri = capturedUri,
                    onSave = { navController.navigate("dashboard") { popUpTo("dashboard") { inclusive = true } } },
                    onScanAgain = { navController.navigate("scanner") { popUpTo("scanner") { inclusive = true } } },
                    onBack = { navController.popBackStack() }
                )
            }
            composable("history") {
                HistoryScreen(records = records, onRecordClick = { record ->
                    selectedRecord = record
                    navController.navigate("detail")
                })
            }
            composable("analytics") {
                AnalyticsScreen()
            }
            composable("settings") {
                SettingsScreen()
            }
            composable("detail") {
                selectedRecord?.let { record ->
                    DetailScreen(record = record, onBack = { navController.popBackStack() })
                }
            }
        }
    }
}
