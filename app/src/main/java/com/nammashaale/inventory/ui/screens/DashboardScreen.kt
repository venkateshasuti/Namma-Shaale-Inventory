package com.nammashaale.inventory.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.nammashaale.inventory.ui.components.*
import com.nammashaale.inventory.ui.navigation.Screen
import com.nammashaale.inventory.ui.theme.*
import com.nammashaale.inventory.viewmodel.DashboardViewModel
import com.nammashaale.inventory.viewmodel.ViewModelFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    navController: NavController,
    viewModelFactory: ViewModelFactory
) {
    val viewModel: DashboardViewModel = viewModel(factory = viewModelFactory)
    val total by viewModel.totalCount.collectAsState()
    val working by viewModel.workingCount.collectAsState()
    val repair by viewModel.repairCount.collectAsState()
    val broken by viewModel.brokenCount.collectAsState()
    val recentIssues by viewModel.recentIssues.collectAsState()
    val pendingRepairs by viewModel.pendingRepairs.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "Namma Shaale Inventory",
                        fontSize = 18.sp, 
                        fontWeight = FontWeight.Bold 
                    ) 
                },
                actions = {
                    IconButton(onClick = { navController.navigate(Screen.Settings.route) }) {
                        Icon(
                            Icons.Default.Settings,
                            contentDescription = "Settings"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = PrimaryGreen,
                    titleContentColor = Color.White,
                    actionIconContentColor = Color.White
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(BackgroundBeige)
                .padding(horizontal = 16.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Dashboard",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryGreen,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }

            item {
                // Metrics Grid (2x2)
                Row(modifier = Modifier.fillMaxWidth()) {
                    MetricCard(
                        label = "Total Assets",
                        value = total.toString(),
                        containerColor = PrimaryGreen,
                        contentColor = Color.White,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    MetricCard(
                        label = "Working",
                        value = working.toString(),
                        containerColor = WorkingBg,
                        contentColor = WorkingText,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    MetricCard(
                        label = "Needs Repair",
                        value = repair.toString(),
                        containerColor = RepairBg,
                        contentColor = RepairText,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    MetricCard(
                        label = "Broken",
                        value = broken.toString(),
                        containerColor = BrokenBg,
                        contentColor = BrokenText,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
            }

            item {
                // Health Bar
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Inventory Health Status", fontWeight = FontWeight.Medium, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        HealthBar(working, repair, broken)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${if (total > 0) (working * 100 / total) else 0}% Working", fontSize = 11.sp, color = Color.Gray)
                            Text("${if (total > 0) ((repair + broken) * 100 / total) else 0}% Issues", fontSize = 11.sp, color = Color.Gray)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            item {
                // Health Check Banner
                Card(
                    onClick = { navController.navigate("healthcheck") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = SecondaryAmber)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Monthly Health Check", color = Color.White, fontWeight = FontWeight.Bold)
                            Text("Perform audit for this month", color = Color.White.copy(alpha = 0.9f), fontSize = 12.sp)
                        }
                        Text("Audit Now →", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }

            item { SectionHeader("Recent Issues") }
            if (recentIssues.isEmpty()) {
                item { Text("No recent issues", color = Color.Gray, fontSize = 14.sp, modifier = Modifier.padding(vertical = 8.dp)) }
            } else {
                items(recentIssues) { issue ->
                    IssueCard(issue)
                }
            }

            item { SectionHeader("SDMC Repair Queue") }
            if (pendingRepairs.isEmpty()) {
                item { Text("Queue is empty", color = Color.Gray, fontSize = 14.sp, modifier = Modifier.padding(vertical = 8.dp)) }
            } else {
                items(pendingRepairs) { repair ->
                    RepairCard(repair) { viewModel.refreshAll() }
                }
            }
        }
    }
}
