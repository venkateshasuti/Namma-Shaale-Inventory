package com.nammashaale.inventory.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.nammashaale.inventory.ui.navigation.Screen
import com.nammashaale.inventory.ui.theme.BackgroundBeige
import com.nammashaale.inventory.ui.theme.PrimaryGreen
import com.nammashaale.inventory.ui.theme.SecondaryAmber
import com.nammashaale.inventory.viewmodel.ReportViewModel
import com.nammashaale.inventory.viewmodel.ViewModelFactory
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportScreen(
    navController: NavController,
    viewModelFactory: ViewModelFactory
) {
    val viewModel: ReportViewModel = viewModel(factory = viewModelFactory)
    val data by viewModel.reportData.collectAsState()
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Inventory Reports") },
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
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Summary Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Row(modifier = Modifier.height(IntrinsicSize.Min)) {
                    Box(modifier = Modifier.fillMaxHeight().width(6.dp).background(PrimaryGreen))
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Namma Shaale Inventory", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text("Status for ${SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(Date())}", color = Color.Gray, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        ReportRow("Total Assets", data.totalAssets.toString())
                        ReportRow("Working (%)", "${if (data.totalAssets > 0) (data.workingCount * 100 / data.totalAssets) else 0}%")
                        ReportRow("Needs Repair (%)", "${if (data.totalAssets > 0) (data.repairCount * 100 / data.totalAssets) else 0}%")
                        ReportRow("Broken (%)", "${if (data.totalAssets > 0) (data.brokenCount * 100 / data.totalAssets) else 0}%")
                        ReportRow("Issues Logged", data.issueCount.toString())
                        ReportRow("Pending SDMC", data.pendingRepairCount.toString())
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Category breakdown
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Category Breakdown", fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))
                    data.categoryCounts.forEach { (cat, count) ->
                        ReportRow(cat, count.toString())
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    val shareText = viewModel.generateShareText()
                    val sendIntent = Intent().apply {
                        action = Intent.ACTION_SEND
                        putExtra(Intent.EXTRA_TEXT, shareText)
                        type = "text/plain"
                    }
                    context.startActivity(Intent.createChooser(sendIntent, null))
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
            ) {
                Icon(Icons.Default.Share, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Share Report")
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = {
                    val uri = viewModel.generatePdfReport(context)
                    uri?.let {
                        val intent = Intent(Intent.ACTION_VIEW).apply {
                            setDataAndType(it, "application/pdf")
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        context.startActivity(intent)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Download, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Download PDF")
            }
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun ReportRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = Color.Gray, fontSize = 14.sp)
        Text(value, fontWeight = FontWeight.Bold, fontSize = 14.sp)
    }
}
