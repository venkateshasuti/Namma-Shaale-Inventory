package com.nammashaale.inventory.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.nammashaale.inventory.ui.components.getCategoryEmoji
import com.nammashaale.inventory.ui.navigation.Screen
import com.nammashaale.inventory.ui.theme.*
import com.nammashaale.inventory.viewmodel.HealthCheckViewModel
import com.nammashaale.inventory.viewmodel.ViewModelFactory

@Composable
fun HealthCheckScreen(
    navController: NavController,
    viewModelFactory: ViewModelFactory
) {
    val viewModel: HealthCheckViewModel = viewModel(factory = viewModelFactory)
    val assets by viewModel.itemsToCheck.collectAsState()
    val currentIndex by viewModel.currentIndex.collectAsState()
    val answers by viewModel.answers.collectAsState()
    val isComplete by viewModel.isComplete.collectAsState()

    if (isComplete) {
        CompletionScreen(
            onReset = { viewModel.reset() },
            onViewReport = { navController.navigate("report") }
        )
    } else if (assets.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No assets to check")
        }
    } else {
        val currentAsset = assets[currentIndex]
        
        Scaffold(
            topBar = {
                @OptIn(ExperimentalMaterial3Api::class)
                TopAppBar(
                    title = { Text("Monthly Health Audit") },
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
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(BackgroundBeige)
                    .padding(16.dp)
            ) {
                // Progress Dots
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    assets.indices.forEach { index ->
                        val color = when {
                            index < currentIndex -> PrimaryGreen
                            index == currentIndex -> SecondaryAmber
                            else -> Color.LightGray
                        }
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(color)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "${currentIndex + 1} of ${assets.size} reviewed · ~12 sec per item",
                    fontSize = 12.sp,
                    color = Color.Gray
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Asset Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(getCategoryEmoji(currentAsset.category), fontSize = 64.sp)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(currentAsset.name, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        Text("SN: ${currentAsset.serialNumber}", color = Color.Gray)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Last Status: ${currentAsset.status.uppercase()}", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Condition Selector
                Text("Condition", fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(12.dp))
                ConditionButton("Working", WorkingText, WorkingBg, answers[currentAsset.id] == "working") {
                    viewModel.selectCondition(currentAsset.id, "working")
                }
                Spacer(modifier = Modifier.height(8.dp))
                ConditionButton("Needs Repair", RepairText, RepairBg, answers[currentAsset.id] == "repair") {
                    viewModel.selectCondition(currentAsset.id, "repair")
                }
                Spacer(modifier = Modifier.height(8.dp))
                ConditionButton("Broken", BrokenText, BrokenBg, answers[currentAsset.id] == "broken") {
                    viewModel.selectCondition(currentAsset.id, "broken")
                }

                Spacer(modifier = Modifier.weight(1f))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(
                        onClick = { viewModel.goBack() },
                        modifier = Modifier.weight(1f),
                        enabled = currentIndex > 0
                    ) {
                        Text("Back")
                    }
                    Button(
                        onClick = { viewModel.goNext() },
                        modifier = Modifier.weight(1f),
                        enabled = answers.containsKey(currentAsset.id),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                    ) {
                        Text(if (currentIndex == assets.size - 1) "Complete Check" else "Next Asset →")
                    }
                }
            }
        }
    }
}

@Composable
fun ConditionButton(label: String, color: Color, bgColor: Color, selected: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected) color else Color.White,
            contentColor = if (selected) Color.White else color
        ),
        border = if (!selected) ButtonDefaults.outlinedButtonBorder.copy(brush = androidx.compose.ui.graphics.SolidColor(color)) else null,
        shape = RoundedCornerShape(12.dp)
    ) {
        Text(label, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun CompletionScreen(onReset: () -> Unit, onViewReport: () -> Unit) {
    Box(Modifier.fillMaxSize().background(PrimaryGreen), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("🎉", fontSize = 80.sp)
            Text("All items reviewed!", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 24.sp)
            Spacer(modifier = Modifier.height(32.dp))
            Button(onClick = onReset, colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = PrimaryGreen)) {
                Text("Start New Check")
            }
            TextButton(onClick = onViewReport) {
                Text("View Report", color = Color.White)
            }
        }
    }
}
