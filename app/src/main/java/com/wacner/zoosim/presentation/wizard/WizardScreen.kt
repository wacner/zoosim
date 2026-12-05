package com.wacner.zoosim.presentation.wizard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.wacner.zoosim.domain.model.AreaType
import com.wacner.zoosim.domain.model.ProductionPurpose
import com.wacner.zoosim.domain.model.Sex
import com.wacner.zoosim.domain.model.Species
import com.wacner.zoosim.ui.theme.Dimens

@Composable
fun WizardScreen(
    onFinished: (Long) -> Unit,
    viewModel: WizardViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(state.startedExperimentId) {
        state.startedExperimentId?.let(onFinished)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(Dimens.SpacingMedium),
        verticalArrangement = Arrangement.spacedBy(Dimens.SpacingMedium)
    ) {
        Text(text = "Asistente de Configuración", style = MaterialTheme.typography.headlineSmall)
        Text(text = "Paso ${state.step} de 3", style = MaterialTheme.typography.bodyMedium)
        LinearProgressIndicator(
            progress = { state.step / 3f },
            modifier = Modifier.fillMaxWidth()
        )

        when (state.step) {
            1 -> Step1Zootechnical(state, viewModel)
            2 -> Step2Infrastructure(state, viewModel)
            3 -> Step3Summary(state, viewModel)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            OutlinedButton(
                onClick = viewModel::previousStep,
                enabled = state.step > 1 && !state.isStarting,
                modifier = Modifier.height(Dimens.TouchTargetMin)
            ) {
                Text("Anterior")
            }
            when {
                state.step < 3 -> Button(
                    onClick = viewModel::nextStep,
                    enabled = if (state.step == 1) state.canAdvanceFromStep1 else state.canAdvanceFromStep2,
                    modifier = Modifier.height(Dimens.TouchTargetMin)
                ) {
                    Text("Siguiente")
                }
                else -> Button(
                    onClick = viewModel::startExperiment,
                    enabled = state.canFinish && !state.isStarting,
                    modifier = Modifier.height(Dimens.TouchTargetMin)
                ) {
                    if (state.isStarting) {
                        CircularProgressIndicator(modifier = Modifier.height(24.dp))
                    } else {
                        Text("Iniciar Simulación")
                    }
                }
            }
        }

        state.error?.let {
            Text(text = it, color = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
private fun Step1Zootechnical(state: WizardUiState, viewModel: WizardViewModel) {
    Column(verticalArrangement = Arrangement.spacedBy(Dimens.SpacingSmall)) {
        Text("Parámetros Zootécnicos", style = MaterialTheme.typography.titleMedium)
        Text("Especie", style = MaterialTheme.typography.bodyMedium)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingSmall)
        ) {
            Species.entries.take(4).forEach { species ->
                FilterChip(
                    selected = state.species == species,
                    onClick = { viewModel.onSpeciesChange(species) },
                    label = { Text(species.label) }
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingSmall)
        ) {
            Species.entries.drop(4).forEach { species ->
                FilterChip(
                    selected = state.species == species,
                    onClick = { viewModel.onSpeciesChange(species) },
                    label = { Text(species.label) }
                )
            }
        }

        state.species?.let { species ->
            Text("Raza", style = MaterialTheme.typography.bodyMedium)
            species.breeds.forEach { breed ->
                FilterChip(
                    selected = state.breed == breed,
                    onClick = { viewModel.onBreedChange(breed) },
                    label = { Text(breed) }
                )
            }

            Text("Propósito productivo", style = MaterialTheme.typography.bodyMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingSmall)) {
                species.purposes.forEach { purpose ->
                    FilterChip(
                        selected = state.purpose == purpose,
                        onClick = { viewModel.onPurposeChange(purpose) },
                        label = { Text(purpose.label) }
                    )
                }
            }

            Text("Sexo", style = MaterialTheme.typography.bodyMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingSmall)) {
                Sex.entries.forEach { sex ->
                    FilterChip(
                        selected = state.sex == sex,
                        onClick = { viewModel.onSexChange(sex) },
                        label = { Text(sex.label) }
                    )
                }
            }

            Text("Clasificación por edad", style = MaterialTheme.typography.bodyMedium)
            species.ageClasses.forEach { ageClass ->
                FilterChip(
                    selected = state.ageClass == ageClass,
                    onClick = { viewModel.onAgeClassChange(ageClass) },
                    label = { Text(ageClass) }
                )
            }
        }
    }
}

@Composable
private fun Step2Infrastructure(state: WizardUiState, viewModel: WizardViewModel) {
    Column(verticalArrangement = Arrangement.spacedBy(Dimens.SpacingSmall)) {
        Text("Infraestructura y Suelos", style = MaterialTheme.typography.titleMedium)
        Text(
            text = "Superficie: ${"%.1f".format(state.hectares)} ha",
            style = MaterialTheme.typography.labelMedium
        )
        Slider(
            value = state.hectares.toFloat(),
            onValueChange = { viewModel.onHectaresChange(it.toDouble()) },
            valueRange = 0.5f..50f
        )
        Text(
            text = "Se crearán ${maxOf(2, kotlin.math.ceil(state.hectares / 5.0).toInt())} " +
                if (state.species?.confinementOnly == true) AreaType.GALPON.label.lowercase() + "s"
                else AreaType.POTRERO.label.lowercase() + "s",
            style = MaterialTheme.typography.bodyMedium
        )

        Text("Cultivo/Forraje dominante", style = MaterialTheme.typography.bodyMedium)
        state.feeds.forEach { feed ->
            FilterChip(
                selected = state.forage == feed.name,
                onClick = { viewModel.onForageChange(feed.name) },
                label = { Text("${feed.name} (${feed.crudeProteinPercent}% PC)") }
            )
        }
    }
}

@Composable
private fun Step3Summary(state: WizardUiState, viewModel: WizardViewModel) {
    Column(verticalArrangement = Arrangement.spacedBy(Dimens.SpacingSmall)) {
        Text("Resumen del Diseño Experimental", style = MaterialTheme.typography.titleMedium)
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(Dimens.SpacingMedium),
                verticalArrangement = Arrangement.spacedBy(Dimens.SpacingSmall)
            ) {
                SummaryRow("Especie", state.species?.label ?: "-")
                SummaryRow("Raza", state.breed ?: "-")
                SummaryRow("Propósito", state.purpose?.label ?: "-")
                SummaryRow("Sexo", state.sex.label)
                SummaryRow("Edad", state.ageClass ?: "-")
                SummaryRow("Superficie", "${"%.1f".format(state.hectares)} ha")
                SummaryRow("Forraje", state.forage ?: "-")
                SummaryRow("Animales iniciales", "100 (SANO)")
                SummaryRow("Puntaje inicial", "100.0")
                SummaryRow("Reloj biológico", "1 día simulado = 1 hora real")
            }
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String) {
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
