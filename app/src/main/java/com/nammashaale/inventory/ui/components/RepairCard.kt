package com.nammashaale.inventory.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nammashaale.inventory.data.model.RepairRequest
import com.nammashaale.inventory.ui.theme.PrimaryGreen
import com.nammashaale.inventory.ui.theme.SecondaryAmber

@Composable
fun RepairCard(repair: RepairRequest, onComplete: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onComplete) {
                Icon(
                    imageVector = if (repair.isCompleted) Icons.Default.CheckCircle else Icons.Outlined.Circle,
                    contentDescription = "Complete",
                    tint = if (repair.isCompleted) PrimaryGreen else Color.Gray
                )
            }
            
            Column(modifier = Modifier.weight(1f)) {
                Text(text = repair.assetName, fontWeight = FontWeight.Bold)
                Text(text = repair.actionRequired, fontSize = 13.sp)
                Text(text = "SN: ${repair.serialNumber}", fontSize = 11.sp, color = Color.Gray)
            }
            
            Badge(
                containerColor = when(repair.priority.lowercase()) {
                    "high" -> Color.Red.copy(alpha = 0.1f)
                    "medium" -> SecondaryAmber.copy(alpha = 0.1f)
                    else -> Color.Gray.copy(alpha = 0.1f)
                },
                contentColor = when(repair.priority.lowercase()) {
                    "high" -> Color.Red
                    "medium" -> SecondaryAmber
                    else -> Color.Gray
                }
            ) {
                Text(
                    text = repair.priority.uppercase(),
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
