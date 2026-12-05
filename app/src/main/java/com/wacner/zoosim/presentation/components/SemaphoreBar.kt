package com.wacner.zoosim.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.wacner.zoosim.ui.theme.AlertRed
import com.wacner.zoosim.ui.theme.Dimens
import com.wacner.zoosim.ui.theme.HealthyGreen
import com.wacner.zoosim.ui.theme.WarningAmber

@Composable
fun SemaphoreBar(
    label: String,
    value: Int,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    val color = when {
        value >= 90 -> AlertRed
        value >= 60 -> WarningAmber
        else -> HealthyGreen
    }
    Column(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "$label $value%",
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.padding(end = Dimens.SpacingSmall)
            )
        }
        LinearProgressIndicator(
            progress = { value.coerceIn(0, 100) / 100f },
            color = color,
            trackColor = Color(0xFFE0E0E0),
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .padding(top = 2.dp)
        )
    }
}
