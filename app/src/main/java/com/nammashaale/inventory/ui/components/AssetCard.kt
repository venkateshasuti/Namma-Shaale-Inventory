package com.nammashaale.inventory.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nammashaale.inventory.data.model.Asset
import com.nammashaale.inventory.ui.theme.PrimaryGreen

@Composable
fun AssetCard(asset: Asset, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Category Icon
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(PrimaryGreen.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Text(getCategoryEmoji(asset.category), fontSize = 24.sp)
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = asset.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Text(
                    text = asset.category,
                    fontSize = 12.sp,
                    color = Color.Gray
                )
                Text(
                    text = asset.serialNumber,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace,
                    color = PrimaryGreen
                )
            }

            StatusBadge(status = asset.status)
        }
    }
}

fun getCategoryEmoji(category: String): String {
    return when (category) {
        "Lab Equipment" -> "🔬"
        "Sports Kit" -> "⚽"
        "Technology" -> "💻"
        "Furniture" -> "🪑"
        "Art & Craft" -> "🎨"
        else -> "📦"
    }
}
