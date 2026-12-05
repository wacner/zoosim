package com.wacner.zoosim.presentation.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import com.wacner.zoosim.domain.model.HealthState
import com.wacner.zoosim.ui.theme.DangerRed
import com.wacner.zoosim.ui.theme.DeadGray
import com.wacner.zoosim.ui.theme.HealthyGreen
import com.wacner.zoosim.ui.theme.WarningAmber

@Composable
fun StateChip(state: HealthState) {
    val (color, textColor) = when (state) {
        HealthState.SANO -> HealthyGreen to Color.White
        HealthState.SICK -> WarningAmber to Color.Black
        HealthState.CRITICAL -> DangerRed to Color.White
        HealthState.DEAD -> DeadGray to Color.White
    }
    Surface(
        color = color,
        shape = MaterialTheme.shapes.small
    ) {
        Text(
            text = state.label,
            color = textColor,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold
        )
    }
}
