package com.nammashaale.inventory.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.nammashaale.inventory.ui.screens.*
import com.nammashaale.inventory.viewmodel.*

sealed class Screen(val route: String, val label: String, val icon: ImageVector) {
    object Login : Screen("login", "Login", Icons.Default.Login)
    object Register : Screen("register", "Register", Icons.Default.PersonAdd)
    object Dashboard : Screen("dashboard", "Dashboard", Icons.Default.Home)
    object Assets : Screen("assets", "Assets", Icons.Default.Inventory2)
    object HealthCheck : Screen("healthcheck", "Health", Icons.Default.MonitorHeart)
    object Issues : Screen("issues", "Issues", Icons.Default.Warning)
    object Report : Screen("report", "Report", Icons.Default.Assessment)
    object Settings : Screen("settings", "Settings", Icons.Default.Settings)
    object Profile : Screen("profile", "Profile", Icons.Default.Person)
    object HelpCenter : Screen("help_center", "Help Center", Icons.Default.Help)
    object Feedback : Screen("feedback", "Feedback", Icons.Default.Feedback)
    object Privacy : Screen("privacy", "Privacy", Icons.Default.PrivacyTip)
    object About : Screen("about", "About", Icons.Default.Info)
}

@Composable
fun NavGraph(
    navController: NavHostController,
    viewModelFactory: ViewModelFactory
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Login.route
    ) {
        composable(Screen.Login.route) {
            LoginScreen(navController, viewModelFactory)
        }
        composable(Screen.Register.route) {
            RegisterScreen(navController, viewModelFactory)
        }
        composable(Screen.Dashboard.route) {
            DashboardScreen(navController, viewModelFactory)
        }
        composable(Screen.Assets.route) {
            AssetsScreen(navController, viewModelFactory)
        }
        composable(Screen.HealthCheck.route) {
            HealthCheckScreen(navController, viewModelFactory)
        }
        composable(Screen.Issues.route) {
            IssuesScreen(navController, viewModelFactory)
        }
        composable(Screen.Report.route) {
            ReportScreen(navController, viewModelFactory)
        }
        composable(Screen.Settings.route) {
            SettingsScreen(navController, viewModelFactory)
        }
        composable(Screen.Profile.route) {
            ProfileScreen(navController, viewModelFactory)
        }
        composable(Screen.HelpCenter.route) {
            HelpCenterScreen(navController)
        }
        composable(Screen.Feedback.route) {
            FeedbackScreen(navController)
        }
        composable(Screen.Privacy.route) {
            PrivacyPolicyScreen(navController)
        }
        composable(Screen.About.route) {
            AboutScreen(navController)
        }
        composable(
            route = "asset_detail/{assetId}",
            arguments = listOf(navArgument("assetId") { type = NavType.IntType })
        ) { backStackEntry ->
            val assetId = backStackEntry.arguments?.getInt("assetId") ?: 0
            AssetDetailScreen(assetId, navController, viewModelFactory)
        }
        composable(
            route = "add_asset?assetId={assetId}",
            arguments = listOf(navArgument("assetId") { type = NavType.IntType; defaultValue = -1 })
        ) { backStackEntry ->
            val assetId = backStackEntry.arguments?.getInt("assetId") ?: -1
            AddAssetScreen(assetId, navController, viewModelFactory)
        }
        composable("camera/{assetId}") { backStackEntry ->
            val assetIdString = backStackEntry.arguments?.getString("assetId") ?: "0"
            val assetId = assetIdString.toInt()
            CameraScreen(assetId, navController, viewModelFactory)
        }
    }
}
