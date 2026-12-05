package com.wacner.zoosim.presentation.splash

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.wacner.zoosim.domain.model.SessionDestination
import com.wacner.zoosim.ui.theme.AgroGreen
import com.wacner.zoosim.ui.theme.CleanWhite

@Composable
fun SplashScreen(
    onGoToAuth: () -> Unit,
    onGoToWizard: () -> Unit,
    onGoToFarm: () -> Unit,
    viewModel: SplashViewModel = hiltViewModel()
) {
    val destination by viewModel.destination.collectAsState()

    LaunchedEffect(destination) {
        when (destination) {
            is SessionDestination.Auth -> onGoToAuth()
            is SessionDestination.Wizard -> onGoToWizard()
            is SessionDestination.Farm -> onGoToFarm()
            null -> Unit
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AgroGreen),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "ZooSim",
                style = MaterialTheme.typography.displaySmall,
                color = CleanWhite,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Simulación Experimental de Producción Animal",
                style = MaterialTheme.typography.bodyLarge,
                color = CleanWhite,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}
