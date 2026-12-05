package com.wacner.zoosim.presentation.animal

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.wacner.zoosim.presentation.components.StateChip
import com.wacner.zoosim.presentation.components.WeightTrendChart
import com.wacner.zoosim.ui.theme.Dimens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnimalDetailScreen(
    onOpenTreatment: (Long) -> Unit,
    onBack: () -> Unit,
    viewModel: AnimalDetailViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val animal = state.animal

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(animal?.uniqueCode ?: "Ficha del Animal") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        },
        floatingActionButton = {
            animal?.let {
                ExtendedFloatingActionButton(
                    onClick = { onOpenTreatment(it.id) },
                    icon = { Icon(Icons.Filled.MedicalServices, contentDescription = null) },
                    text = { Text("Intervenir") }
                )
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(Dimens.SpacingMedium),
            verticalArrangement = Arrangement.spacedBy(Dimens.SpacingMedium)
        ) {
            item {
                animal?.let { a ->
                    Card {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(Dimens.SpacingMedium),
                            verticalArrangement = Arrangement.spacedBy(Dimens.SpacingSmall)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(a.uniqueCode, style = MaterialTheme.typography.titleLarge)
                                StateChip(a.healthState)
                            }
                            DetailRow("Especie / Raza", "${a.species.label} · ${a.breed}")
                            DetailRow("Sexo / Edad", "${a.sex.label} · ${a.ageClass}")
                            DetailRow("Propósito", a.productionPurpose.label)
                            DetailRow(
                                "Peso inicial / actual",
                                "${"%.2f".format(a.initialWeight)} kg / ${"%.2f".format(a.currentWeight)} kg"
                            )
                            DetailRow("Días en simulación", a.daysInSimulation.toString())
                            DetailRow("Hambre / Sed", "${a.hungerLevel} / ${a.thirstLevel}")
                            state.diseaseName?.let {
                                DetailRow("Diagnóstico activo", it)
                            }
                        }
                    }
                }
            }
            item {
                Text("Curva de peso acumulado", style = MaterialTheme.typography.titleMedium)
                if (state.weights.size >= 2) {
                    WeightTrendChart(values = state.weights.map { it.weightKg.toFloat() })
                } else {
                    Text(
                        "Aún no hay suficientes pesajes registrados",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            item {
                Text("Historial cronológico", style = MaterialTheme.typography.titleMedium)
            }
            items(state.records, key = { it.id }) { record ->
                Card {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(Dimens.SpacingMedium)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(record.type.label, style = MaterialTheme.typography.titleMedium)
                            Text("Día ${record.day}", style = MaterialTheme.typography.labelMedium)
                        }
                        Text(record.itemName, style = MaterialTheme.typography.bodyMedium)
                        Text(record.detail, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Text(
            value,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary
        )
    }
}
