package com.aurora.calculator.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.aurora.calculator.AuroraApplication
import com.aurora.calculator.domain.math.MathEngine
import com.aurora.calculator.preferences.AuroraPreferences
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

object AppRoutes {
    const val CALCULATOR = "calculator"
    const val SCIENTIFIC = "scientific"
    const val TOOLS = "tools"
    const val GRAPH = "graph"
    const val PROGRAMMER = "programmer"
    const val CONVERTER = "converter"
    const val FINANCIAL = "financial"
    const val CURRENCY = "currency"
    const val HISTORY = "history"
    const val FAVORITES = "favorites"
    const val SETTINGS = "settings"
    const val ABOUT = "about"
}

@Composable
fun AuroraRoot() {
    val context = LocalContext.current
    val app = context.applicationContext as AuroraApplication
    var preferenceState by remember { mutableStateOf<AuroraPreferences?>(null) }
    LaunchedEffect(app.preferences) {
        app.preferences.preferences.collect { preferenceState = it }
    }
    val navController = rememberNavController()
    val scope = rememberCoroutineScope()
    var pendingRestore by rememberSaveable { mutableStateOf<String?>(null) }
    val entry by navController.currentBackStackEntryAsState()
    val route = entry?.destination?.route ?: AppRoutes.CALCULATOR
    val preferences = preferenceState
    if (preferences == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    AuroraTheme(preferences.theme, preferences.accent) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    val items = listOf(
                        Triple(AppRoutes.CALCULATOR, "Calculate", Icons.Rounded.Calculate),
                        Triple(AppRoutes.TOOLS, "Tools", Icons.Rounded.Widgets),
                        Triple(AppRoutes.HISTORY, "History", Icons.Rounded.History),
                        Triple(AppRoutes.SETTINGS, "Settings", Icons.Rounded.Settings)
                    )
                    items.forEach { (destination, label, icon) ->
                        NavigationBarItem(
                            selected = route == destination || (destination == AppRoutes.CALCULATOR && route == AppRoutes.SCIENTIFIC),
                            onClick = {
                                navController.navigate(destination) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(icon, contentDescription = label) },
                            label = { Text(label) }
                        )
                    }
                }
            }
        ) { padding ->
            val startDestination = if (preferences.defaultMode == "SCIENTIFIC") AppRoutes.SCIENTIFIC else AppRoutes.CALCULATOR
            NavHost(navController = navController, startDestination = startDestination, modifier = Modifier.padding(padding)) {
                composable(AppRoutes.CALCULATOR) {
                    CalculatorScreen(
                        dao = app.database.calculationDao(), preferences = preferences,
                        onNavigate = navController::navigate, scientific = false,
                        onAngleMode = { mode -> scope.launch { app.preferences.setAngleMode(mode) } },
                        initialExpression = pendingRestore,
                        onInitialExpressionConsumed = { pendingRestore = null }
                    )
                }
                composable(AppRoutes.SCIENTIFIC) {
                    CalculatorScreen(
                        dao = app.database.calculationDao(), preferences = preferences,
                        onNavigate = navController::navigate, scientific = true,
                        onAngleMode = { mode -> scope.launch { app.preferences.setAngleMode(mode) } }
                    )
                }
                composable(AppRoutes.TOOLS) { ToolsScreen(onNavigate = navController::navigate) }
                composable(AppRoutes.GRAPH) { GraphScreen(angleMode = preferences.angleMode, onAngleMode = { mode -> scope.launch { app.preferences.setAngleMode(mode) } }, onBack = { navController.popBackStack() }) }
                composable(AppRoutes.PROGRAMMER) { ProgrammerScreen(onBack = { navController.popBackStack() }) }
                composable(AppRoutes.CONVERTER) { ConverterScreen(onBack = { navController.popBackStack() }) }
                composable(AppRoutes.FINANCIAL) { FinancialScreen(onBack = { navController.popBackStack() }) }
                composable(AppRoutes.CURRENCY) { CurrencyScreen(onBack = { navController.popBackStack() }) }
                composable(AppRoutes.HISTORY) {
                    HistoryScreen(
                        dao = app.database.calculationDao(), favoritesOnly = false,
                        onBack = { navController.popBackStack() },
                        onRestore = { expression ->
                            pendingRestore = expression
                            navController.popBackStack(AppRoutes.CALCULATOR, inclusive = false)
                        }
                    )
                }
                composable(AppRoutes.FAVORITES) {
                    HistoryScreen(
                        dao = app.database.calculationDao(), favoritesOnly = true,
                        onBack = { navController.popBackStack() },
                        onRestore = { expression ->
                            pendingRestore = expression
                            navController.popBackStack(AppRoutes.CALCULATOR, inclusive = false)
                        }
                    )
                }
                composable(AppRoutes.SETTINGS) { SettingsScreen(preferences, app.preferences, onNavigate = navController::navigate) }
                composable(AppRoutes.ABOUT) { AboutScreen(onBack = { navController.popBackStack() }) }
            }
        }
    }
}
