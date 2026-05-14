package com.nammashaale.inventory.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.nammashaale.inventory.data.model.Asset
import com.nammashaale.inventory.data.model.IssueLog
import com.nammashaale.inventory.ui.components.StatusBadge
import com.nammashaale.inventory.ui.components.getCategoryEmoji
import com.nammashaale.inventory.ui.theme.BackgroundBeige
import com.nammashaale.inventory.ui.theme.PrimaryGreen
import com.nammashaale.inventory.viewmodel.AssetViewModel
import com.nammashaale.inventory.viewmodel.IssueViewModel
import com.nammashaale.inventory.viewmodel.ViewModelFactory
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssetDetailScreen(
    assetId: Int,
    navController: NavController,
    viewModelFactory: ViewModelFactory
) {
    val assetViewModel: AssetViewModel = viewModel(factory = viewModelFactory)
    val issueViewModel: IssueViewModel = viewModel(factory = viewModelFactory)
    var asset by remember { mutableStateOf<Asset?>(null) }
    var showIssueSheet by remember { mutableStateOf(false) }

    LaunchedEffect(assetId) {
        asset = assetViewModel.getAsset(assetId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Asset Details") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { navController.navigate("add_asset?assetId=${assetId}") }) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit")
                    }
                }
            )
        }
    ) { innerPadding ->
        asset?.let { item ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(BackgroundBeige)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                // Header Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(getCategoryEmoji(item.category), fontSize = 40.sp)
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text(item.name, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                                Text(item.serialNumber, fontFamily = FontFamily.Monospace, color = PrimaryGreen)
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        StatusBadge(item.status)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Info Rows
                InfoRow("Category", item.category)
                InfoRow("Date Added", SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(item.dateAdded)))
                InfoRow("Last Checked", SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(item.lastCheckedDate)))

                Spacer(modifier = Modifier.height(16.dp))

                Text("Notes", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(item.notes.ifEmpty { "No notes provided" }, color = Color.Gray, modifier = Modifier.padding(top = 4.dp))

                Spacer(modifier = Modifier.height(24.dp))

                // Photo Section
                Text("Asset Photo", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(modifier = Modifier.height(8.dp))
                if (item.photoUri.isNotEmpty()) {
                    AsyncImage(
                        model = item.photoUri,
                        contentDescription = "Asset Photo",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .clip(RoundedCornerShape(12.dp)),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.LightGray.copy(alpha = 0.3f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.Image, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(48.dp))
                            Text("No photo captured", color = Color.Gray)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Actions
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(
                        onClick = { navController.navigate("camera/${item.id}") },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                    ) {
                        Icon(Icons.Default.PhotoCamera, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Update Photo")
                    }
                    OutlinedButton(
                        onClick = { showIssueSheet = true },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.ReportProblem, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Log Issue")
                    }
                }
            }
        } ?: Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }

        if (showIssueSheet) {
            IssueBottomSheet(
                onDismiss = { showIssueSheet = false },
                onConfirm = { type, desc ->
                    asset?.let {
                        val issue = IssueLog(
                            assetId = it.id,
                            assetName = it.name,
                            serialNumber = it.serialNumber,
                            issueType = type,
                            description = desc
                        )
                        issueViewModel.addIssue(issue)
                        
                        // If Damaged or Other issues (likely broken), also add to repair queue
                        if (type == "Damaged" || type == "Other") {
                            issueViewModel.addRepairRequest(
                                com.nammashaale.inventory.data.model.RepairRequest(
                                    assetId = it.id,
                                    assetName = it.name,
                                    serialNumber = it.serialNumber,
                                    actionRequired = desc,
                                    priority = "high"
                                )
                            )
                        }
                    }
                    showIssueSheet = false
                }
            )
        }
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = Color.Gray)
        Text(value, fontWeight = FontWeight.Medium)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IssueBottomSheet(onDismiss: () -> Unit, onConfirm: (String, String) -> Unit) {
    var type by remember { mutableStateOf("Lost") }
    var desc by remember { mutableStateOf("") }
    val types = listOf("Lost", "Damaged", "Stolen", "Expired", "Other")

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.padding(16.dp).padding(bottom = 32.dp)) {
            Text("Log an Issue", fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Spacer(modifier = Modifier.height(16.dp))
            
            Text("Issue Type")
            Row(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                types.forEach { t ->
                    FilterChip(
                        selected = type == t,
                        onClick = { type = t },
                        label = { Text(t) },
                        modifier = Modifier.padding(end = 8.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = desc,
                onValueChange = { desc = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Description") },
                minLines = 3
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = { onConfirm(type, desc) },
                modifier = Modifier.fillMaxWidth(),
                enabled = desc.isNotEmpty()
            ) {
                Text("Confirm Report")
            }
        }
    }
}
