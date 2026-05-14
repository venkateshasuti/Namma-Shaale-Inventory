package com.nammashaale.inventory.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.nammashaale.inventory.ui.theme.BrokenText
import com.nammashaale.inventory.ui.theme.RepairText
import com.nammashaale.inventory.ui.theme.WorkingText

@Composable
fun HealthBar(working: Int, repair: Int, broken: Int) {
    val total = (working + repair + broken).coerceAtLeast(1)
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(12.dp)
            .clip(RoundedCornerShape(6.dp))
    ) {
        if (working > 0) {
            Box(modifier = Modifier.weight(working.toFloat()).fillMaxHeight().background(WorkingText))
        }
        if (repair > 0) {
            Box(modifier = Modifier.weight(repair.toFloat()).fillMaxHeight().background(RepairText))
        }
        if (broken > 0) {
            Box(modifier = Modifier.weight(broken.toFloat()).fillMaxHeight().background(BrokenText))
        }
    }
}
