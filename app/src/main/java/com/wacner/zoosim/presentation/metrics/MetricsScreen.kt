package com.wacner.zoosim.presentation.metrics

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.wacner.zoosim.ui.theme.AgroGreen
import com.wacner.zoosim.ui.theme.Dimens
import com.wacner.zoosim.ui.theme.DangerRed
import com.wacner.zoosim.ui.theme.DeadGray
import com.wacner.zoosim.ui.theme.WarningAmber

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MetricsScreen(
    onBack: () -> Unit,
    viewModel: MetricsViewModel = hiltViewModel()
) {
    val metrics by viewModel.metrics.collectAsState()
    val experiment by viewModel.experiment.collectAsState()
    val exportMessage by viewModel.exportMessage.collectAsState()

    val csvLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv")
    ) { uri -> uri?.let(viewModel::exportCsv) }

    val jsonLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri -> uri?.let(viewModel::exportJson) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Dashboard de Métricas") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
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
            metrics?.let { m ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    KpiCard("Puntaje", "%.1f".format(m.score))
                    KpiCard("Día", m.day.toString())
                    KpiCard("Mortalidad", "%.1f%%".format(m.mortalityRate))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    KpiCard("Peso promedio", "%.2f kg".format(m.averageWeight))
                    KpiCard("GDP", "%.3f kg/d".format(m.averageDailyGain))
                    KpiCard("Costo alim.", "%.1f u".format(m.totalFeedCost))
                }

                Text("Distribución sanitaria", style = MaterialTheme.typography.titleMedium)
                DistributionChart(
                    healthy = m.healthy,
                    sick = m.sick,
                    critical = m.critical,
                    dead = m.dead
                )
                Text(
                    "● SANO (${m.healthy})  ● ENFERMO (${m.sick})  ● CRITICO (${m.critical})  ● MUERTO (${m.dead})",
                    style = MaterialTheme.typography.labelMedium
                )
            }

            Text("Exportación de datasets", style = MaterialTheme.typography.titleMedium)
            Text(
                "Archivos optimizados para SPSS, R o Excel (ANSI/UTF-8, sin delimitadores corruptos).",
                style = MaterialTheme.typography.bodyMedium
            )
            Button(
                onClick = { csvLauncher.launch("zoosim_dataset.csv") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(Dimens.TouchTargetMin)
            ) {
                Text("Exportar CSV")
            }
            OutlinedButton(
                onClick = { jsonLauncher.launch("zoosim_dataset.json") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(Dimens.TouchTargetMin)
            ) {
                Text("Exportar JSON")
            }

            if (experiment?.isFinished == false) {
                OutlinedButton(
                    onClick = viewModel::finishExperiment,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(Dimens.TouchTargetMin)
                ) {
                    Text("Finalizar experimento")
                }
            }

            exportMessage?.let {
                Text(it, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
private fun KpiCard(label: String, value: String) {
    Card {
        Column(
            modifier = Modifier.padding(Dimens.SpacingMedium),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.titleLarge)
            Text(label, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
private fun DistributionChart(
    healthy: Int,
    sick: Int,
    critical: Int,
    dead: Int
) {
    val total = (healthy + sick + critical + dead).coerceAtLeast(1)
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
    ) {
        var x = 0f
        listOf(
            healthy to AgroGreen,
            sick to WarningAmber,
            critical to DangerRed,
            dead to DeadGray
        ).forEach { (count, color) ->
            val width = size.width * count / total
            drawRect(
                color = color,
                topLeft = Offset(x, 0f),
                size = androidx.compose.ui.geometry.Size(width + 0.5f, size.height)
            )
            x += width
        }
    }
}
