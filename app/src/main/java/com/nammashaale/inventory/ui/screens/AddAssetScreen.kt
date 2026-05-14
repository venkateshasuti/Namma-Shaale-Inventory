package com.nammashaale.inventory.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.nammashaale.inventory.data.model.Asset
import com.nammashaale.inventory.ui.theme.BackgroundBeige
import com.nammashaale.inventory.ui.theme.PrimaryGreen
import com.nammashaale.inventory.viewmodel.AssetViewModel
import com.nammashaale.inventory.viewmodel.ViewModelFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddAssetScreen(
    assetId: Int = -1,
    navController: NavController,
    viewModelFactory: ViewModelFactory
) {
    val viewModel: AssetViewModel = viewModel(factory = viewModelFactory)
    val isEditing = assetId != -1
    
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Lab Equipment") }
    var serial by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("working") }
    var notes by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }

    val categories = listOf("Lab Equipment", "Sports Kit", "Technology", "Furniture", "Art & Craft")

    LaunchedEffect(assetId) {
        if (isEditing) {
            viewModel.getAsset(assetId)?.let {
                name = it.name
                category = it.category
                serial = it.serialNumber
                status = it.status
                notes = it.notes
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditing) "Edit Asset" else "Add New Asset") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(BackgroundBeige)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Asset Name *") },
                modifier = Modifier.fillMaxWidth()
            )

            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded }
            ) {
                OutlinedTextField(
                    value = category,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Category") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    categories.forEach { cat ->
                        DropdownMenuItem(
                            text = { Text(cat) },
                            onClick = {
                                category = cat
                                expanded = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = serial,
                onValueChange = { serial = it },
                label = { Text("Serial Number") },
                modifier = Modifier.fillMaxWidth()
            )

            Text("Initial Condition", fontSize = 14.sp)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("working", "repair", "broken").forEach { s ->
                    val selected = status == s
                    Button(
                        onClick = { status = s },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (selected) PrimaryGreen else Color.White,
                            contentColor = if (selected) Color.White else Color.Black
                        ),
                        border = if (!selected) ButtonDefaults.outlinedButtonBorder else null
                    ) {
                        Text(s.replaceFirstChar { it.uppercase() })
                    }
                }
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = {
                    val asset = Asset(
                        id = if (isEditing) assetId else 0,
                        name = name,
                        category = category,
                        serialNumber = serial,
                        status = status,
                        notes = notes
                    )
                    if (isEditing) viewModel.updateAsset(asset) else viewModel.addAsset(asset)
                    navController.popBackStack()
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = name.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
            ) {
                Text(if (isEditing) "Save Changes" else "Add to Register")
            }
        }
    }
}
