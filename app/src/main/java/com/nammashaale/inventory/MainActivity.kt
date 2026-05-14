package com.nammashaale.inventory

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.SystemBarStyle
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.nammashaale.inventory.ui.navigation.NavGraph
import com.nammashaale.inventory.ui.navigation.Screen
import com.nammashaale.inventory.ui.theme.LightGreenStatus
import com.nammashaale.inventory.ui.theme.NammaShaaleTheme
import com.nammashaale.inventory.viewmodel.ViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Explicitly set the status bar to have dark (black) icons
        // SystemBarStyle.light(scrim, navigationBarScrim) ensures dark icons
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                LightGreenStatus.toArgb(),
                LightGreenStatus.toArgb()
            )
        )
        
        val app = application as NammaShaalApplication
        val viewModelFactory = ViewModelFactory(app.repository, app.authRepository)
        
        setContent {
            NammaShaaleTheme {
                val navController = rememberNavController()
                val screens = listOf(
                    Screen.Dashboard,
                    Screen.Assets,
                    Screen.HealthCheck,
                    Screen.Issues,
                    Screen.Report
                )
                
                Scaffold(
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    bottomBar = {
                        val navBackStackEntry by navController.currentBackStackEntryAsState()
                        val currentDestination = navBackStackEntry?.destination
                        
                        // Only show bottom bar on main screens
                        val showBottomBar = screens.any { it.route == currentDestination?.route }
                        
                        if (showBottomBar) {
                            NavigationBar {
                                screens.forEach { screen ->
                                    NavigationBarItem(
                                        icon = { Icon(screen.icon, contentDescription = null) },
                                        label = { Text(screen.label) },
                                        selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                                        onClick = {
                                            navController.navigate(screen.route) {
                                                popUpTo(navController.graph.findStartDestination().id) {
                                                    saveState = true
                                                }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    NavGraphWrapper(
                        navController = navController,
                        viewModelFactory = viewModelFactory,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun NavGraphWrapper(
    navController: androidx.navigation.NavHostController,
    viewModelFactory: ViewModelFactory,
    modifier: Modifier
) {
    Surface(modifier = modifier) {
        NavGraph(navController, viewModelFactory)
    }
}
