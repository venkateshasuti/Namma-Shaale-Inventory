package com.nammashaale.inventory.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.nammashaale.inventory.ui.theme.BackgroundBeige
import com.nammashaale.inventory.ui.theme.PrimaryGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InfoScreenTemplate(
    title: String,
    navController: NavController,
    content: @Composable ColumnScope.() -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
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
                .padding(24.dp)
        ) {
            content()
        }
    }
}

@Composable
fun HelpCenterScreen(navController: NavController) {
    InfoScreenTemplate("Help Center", navController) {
        Text("Frequently Asked Questions", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = PrimaryGreen)
        Spacer(modifier = Modifier.height(16.dp))
        
        FAQItem("How do I add a new asset?", "Go to the Assets screen and click the '+' button at the bottom right.")
        FAQItem("How do I report a broken item?", "Open the Asset details and click 'Log Issue' or use the Issues screen.")
        FAQItem("What is the Health Check?", "It's a monthly audit to ensure all school equipment is in working condition.")
        
        Spacer(modifier = Modifier.height(24.dp))
        Text("Contact Support", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Text("Email: support@nammashaale.org", modifier = Modifier.padding(top = 8.dp))
    }
}

@Composable
fun FAQItem(question: String, answer: String) {
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Text(question, fontWeight = FontWeight.SemiBold)
        Text(answer, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
    }
}

@Composable
fun FeedbackScreen(navController: NavController) {
    InfoScreenTemplate("Feedback & Suggestion", navController) {
        Text("We value your input!", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = PrimaryGreen)
        Spacer(modifier = Modifier.height(16.dp))
        Text("Please let us know how we can improve Namma Shaale Inventory Management.")
        
        Spacer(modifier = Modifier.height(24.dp))
        OutlinedTextField(
            value = "",
            onValueChange = {},
            label = { Text("Your Message") },
            modifier = Modifier.fillMaxWidth().height(150.dp),
            placeholder = { Text("Type your suggestions here...") }
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = { navController.popBackStack() }, modifier = Modifier.fillMaxWidth()) {
            Text("Submit Feedback")
        }
    }
}

@Composable
fun PrivacyPolicyScreen(navController: NavController) {
    InfoScreenTemplate("Privacy Policy & Terms", navController) {
        Text("Terms of Service", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Text("By using Namma Shaale Inventory, you agree to keep school data confidential and use the application only for authorized school management purposes.", modifier = Modifier.padding(vertical = 8.dp))
        
        Spacer(modifier = Modifier.height(16.dp))
        Text("Privacy Policy", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Text("We collect minimal data required for inventory tracking. Your personal information like Teacher ID is used only for authentication and profile management.", modifier = Modifier.padding(vertical = 8.dp))
    }
}

@Composable
fun AboutScreen(navController: NavController) {
    InfoScreenTemplate("About Namma Shaale", navController) {
        Text("Namma Shaale Inventory", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = PrimaryGreen)
        Text("Version 1.0.0", fontSize = 14.sp, color = MaterialTheme.colorScheme.secondary)
        
        Spacer(modifier = Modifier.height(24.dp))
        Text("Namma Shaale is dedicated to providing smart inventory solutions for government schools. This app helps teachers track lab equipment, sports kits, and technology assets efficiently.")
    }
}
