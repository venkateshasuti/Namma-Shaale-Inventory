package com.nammashaale.inventory.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.nammashaale.inventory.ui.components.IssueCard
import com.nammashaale.inventory.ui.components.RepairCard
import com.nammashaale.inventory.ui.components.SectionHeader
import com.nammashaale.inventory.ui.navigation.Screen
import com.nammashaale.inventory.ui.theme.BackgroundBeige
import com.nammashaale.inventory.ui.theme.PrimaryGreen
import com.nammashaale.inventory.viewmodel.IssueViewModel
import com.nammashaale.inventory.viewmodel.ViewModelFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IssuesScreen(
    navController: NavController,
    viewModelFactory: ViewModelFactory
) {
    val viewModel: IssueViewModel = viewModel(factory = viewModelFactory)
    val issues by viewModel.allIssues.collectAsState()
    val repairs by viewModel.allRepairRequests.collectAsState()
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Issues & Repairs") },
                actions = {
                    IconButton(onClick = { navController.navigate(Screen.Settings.route) }) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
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
            item { SectionHeader("Issue Log") }
            if (issues.isEmpty()) {
                item { Text("No issues reported", color = Color.Gray, modifier = Modifier.padding(8.dp)) }
            } else {
                items(issues) { issue ->
                    IssueCard(issue)
                }
            }

            item {
                SectionHeader(
                    title = "SDMC Repair Queue",
                    actionLabel = "Send List",
                    onActionClick = {
                        val text = repairs.joinToString("\n") { "${it.assetName} - ${it.actionRequired} (SN: ${it.serialNumber})" }
                        val sendIntent = Intent().apply {
                            action = Intent.ACTION_SEND
                            putExtra(Intent.EXTRA_TEXT, "Repair Queue:\n$text")
                            type = "text/plain"
                        }
                        val shareIntent = Intent.createChooser(sendIntent, null)
                        context.startActivity(shareIntent)
                    }
                )
            }
            
            if (repairs.isEmpty()) {
                item { Text("No pending repairs", color = Color.Gray, modifier = Modifier.padding(8.dp)) }
            } else {
                items(repairs) { repair ->
                    RepairCard(repair) { viewModel.completeRepair(repair.id) }
                }
            }
            
            item { Spacer(modifier = Modifier.height(32.dp)) }
        }
    }
}
