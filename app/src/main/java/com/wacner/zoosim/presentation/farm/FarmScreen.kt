package com.wacner.zoosim.presentation.farm

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.wacner.zoosim.presentation.components.SemaphoreBar
import com.wacner.zoosim.ui.theme.AlertRed
import com.wacner.zoosim.ui.theme.Dimens
import com.wacner.zoosim.ui.theme.HealthyGreen
import com.wacner.zoosim.ui.theme.WarningAmber

@Composable
fun FarmScreen(
    onOpenArea: (Long) -> Unit,
    onOpenMetrics: () -> Unit,
    viewModel: FarmViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val experiment = state.experiment

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = viewModel::advanceDay) {
                Icon(Icons.Filled.PlayArrow, contentDescription = "Avanzar un día simulado")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(Dimens.SpacingMedium),
            verticalArrangement = Arrangement.spacedBy(Dimens.SpacingMedium)
        ) {
            experiment?.let { exp ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Tablero de la Granja", style = MaterialTheme.typography.headlineSmall)
                        Text(
                            "Día ${exp.simulationDay} · ${exp.species.label} · ${exp.breed}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)) {
                        Column(
                            modifier = Modifier.padding(Dimens.SpacingMedium),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "%.1f".format(exp.score),
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color.White
                            )
                            Text("Puntaje", style = MaterialTheme.typography.labelMedium, color = Color.White)
                        }
                    }
                }

                AssistChip(
                    onClick = onOpenMetrics,
                    label = { Text("Métricas e investigación") },
                    leadingIcon = {
                        Icon(Icons.AutoMirrored.Filled.TrendingUp, contentDescription = null)
                    }
                )
            }

            if (state.alerts.isNotEmpty()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = AlertRed.copy(alpha = 0.1f))
                ) {
                    Column(modifier = Modifier.padding(Dimens.SpacingMedium)) {
                        Text(
                            "⚠ Alertas sanitarias (${state.totalSick} enfermos, ${state.totalDead} muertos)",
                            style = MaterialTheme.typography.titleMedium,
                            color = AlertRed
                        )
                        state.alerts.forEach {
                            Text(it, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }

            Text("Distribución del terreno", style = MaterialTheme.typography.titleMedium)
            LazyVerticalGrid(
                columns = GridCells.Adaptive(Dimens.GridCellSize + 40.dp),
                modifier = Modifier.height(((state.cells.size / 3 + 1) * 150).dp),
                horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingSmall),
                verticalArrangement = Arrangement.spacedBy(Dimens.SpacingSmall)
            ) {
                items(state.cells, key = { it.area.id }) { cell ->
                    AreaCellCard(cell = cell, onClick = { onOpenArea(cell.area.id) })
                }
            }
        }
    }
}

@Composable
private fun AreaCellCard(cell: AreaCell, onClick: () -> Unit) {
    val backgroundColor = when {
        cell.sickCount > 0 -> WarningAmber.copy(alpha = 0.15f)
        cell.averageThirst >= 60 || cell.averageHunger >= 60 -> WarningAmber.copy(alpha = 0.08f)
        else -> HealthyGreen.copy(alpha = 0.10f)
    }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        elevation = CardDefaults.cardElevation(defaultElevation = Dimens.CardElevation)
    ) {
        Column(
            modifier = Modifier.padding(Dimens.SpacingSmall),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(cell.area.name, style = MaterialTheme.typography.titleMedium)
            Text(
                "${cell.animalCount} animales",
                style = MaterialTheme.typography.labelMedium
            )
            if (cell.sickCount > 0) {
                Text(
                    "${cell.sickCount} en riesgo",
                    style = MaterialTheme.typography.labelMedium,
                    color = AlertRed
                )
            }
            SemaphoreBar("Hambre", cell.averageHunger, "Nivel de hambre promedio")
            SemaphoreBar("Sed", cell.averageThirst, "Nivel de sed promedio")
        }
    }
}
