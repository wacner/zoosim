package com.wacner.zoosim.presentation.treatment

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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.wacner.zoosim.domain.model.ClinicalRecordType
import com.wacner.zoosim.domain.model.Drug
import com.wacner.zoosim.domain.model.Feed
import com.wacner.zoosim.domain.model.HandlingAction
import com.wacner.zoosim.ui.theme.Dimens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TreatmentScreen(
    onBack: () -> Unit,
    viewModel: TreatmentViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val animal by viewModel.animal.collectAsState()
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedHandling by remember { mutableStateOf<HandlingAction?>(null) }
    var targetAreaId by remember { mutableStateOf<Long?>(null) }

    val tabs = listOf("Alimentación", "Hidratación", "Sanidad", "Manejo")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Intervención · ${animal?.uniqueCode ?: ""}") },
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
        ) {
            TabRow(selectedTabIndex = selectedTab) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title) }
                    )
                }
            }

            state.message?.let {
                Text(
                    it,
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(Dimens.SpacingMedium)
                )
            }
            state.errorMessage?.let {
                Text(
                    it,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(Dimens.SpacingMedium)
                )
            }

            when (selectedTab) {
                0 -> FeedTab(state.feeds, viewModel)
                1 -> HydrationTab(viewModel)
                2 -> HealthTab(state.drugs, state.activeDisease?.name, viewModel)
                3 -> HandlingTab(
                    state.areas,
                    selectedHandling,
                    targetAreaId,
                    onHandlingSelected = { selectedHandling = it },
                    onTargetAreaSelected = { targetAreaId = it },
                    viewModel = viewModel
                )
            }
        }
    }
}

@Composable
private fun FeedTab(feeds: List<Feed>, viewModel: TreatmentViewModel) {
    LazyColumn(
        modifier = Modifier.padding(Dimens.SpacingMedium),
        verticalArrangement = Arrangement.spacedBy(Dimens.SpacingSmall)
    ) {
        items(feeds, key = { it.id }) { feed ->
            Card {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(Dimens.SpacingMedium)
                ) {
                    Text(feed.name, style = MaterialTheme.typography.titleMedium)
                    Text(
                        "${feed.category} · ${feed.crudeProteinPercent}% PC · ${feed.energyMcalPerKg} Mcal/kg · ${feed.dryMatterPercent}% MS",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Button(
                        onClick = { viewModel.apply(ClinicalRecordType.FEEDING, feed.name) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(Dimens.TouchTargetMin)
                    ) {
                        Text("Suministrar")
                    }
                }
            }
        }
    }
}

@Composable
private fun HydrationTab(viewModel: TreatmentViewModel) {
    Column(
        modifier = Modifier.padding(Dimens.SpacingMedium),
        verticalArrangement = Arrangement.spacedBy(Dimens.SpacingMedium)
    ) {
        Card {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(Dimens.SpacingMedium),
                verticalArrangement = Arrangement.spacedBy(Dimens.SpacingSmall)
            ) {
                Text("Agua limpia", style = MaterialTheme.typography.titleMedium)
                Text("Provisión básica de hidratación", style = MaterialTheme.typography.bodyMedium)
                Button(
                    onClick = { viewModel.apply(ClinicalRecordType.HYDRATION, "Agua limpia") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(Dimens.TouchTargetMin)
                ) {
                    Text("Suministrar")
                }
            }
        }
        Card {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(Dimens.SpacingMedium),
                verticalArrangement = Arrangement.spacedBy(Dimens.SpacingSmall)
            ) {
                Text("Solución electrolítica", style = MaterialTheme.typography.titleMedium)
                Text("Recomendada en estados clínicos de deshidratación", style = MaterialTheme.typography.bodyMedium)
                Button(
                    onClick = { viewModel.apply(ClinicalRecordType.HYDRATION, "Solución electrolítica") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(Dimens.TouchTargetMin)
                ) {
                    Text("Suministrar")
                }
            }
        }
    }
}

@Composable
private fun HealthTab(
    drugs: List<Drug>,
    activeDisease: String?,
    viewModel: TreatmentViewModel
) {
    Column(modifier = Modifier.padding(Dimens.SpacingMedium)) {
        Text(
            text = activeDisease?.let { "Diagnóstico activo: $it" }
                ?: "Sin diagnóstico activo: use fármacos preventivos",
            style = MaterialTheme.typography.bodyMedium
        )
        LazyColumn(verticalArrangement = Arrangement.spacedBy(Dimens.SpacingSmall)) {
            items(drugs, key = { it.id }) { drug ->
                Card {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(Dimens.SpacingMedium)
                    ) {
                        Text(
                            drug.name + if (drug.isPreventive) " (preventivo)" else "",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(drug.activePrinciple, style = MaterialTheme.typography.bodyMedium)
                        Text(drug.doseDescription, style = MaterialTheme.typography.bodyMedium)
                        Text(drug.routeAndFrequency, style = MaterialTheme.typography.bodyMedium)
                        Button(
                            onClick = { viewModel.apply(ClinicalRecordType.HEALTH, drug.name) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(Dimens.TouchTargetMin)
                        ) {
                            Text("Aplicar")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HandlingTab(
    areas: List<com.wacner.zoosim.domain.model.Area>,
    selectedHandling: HandlingAction?,
    targetAreaId: Long?,
    onHandlingSelected: (HandlingAction) -> Unit,
    onTargetAreaSelected: (Long) -> Unit,
    viewModel: TreatmentViewModel
) {
    Column(
        modifier = Modifier.padding(Dimens.SpacingMedium),
        verticalArrangement = Arrangement.spacedBy(Dimens.SpacingSmall)
    ) {
        Text("Acción de manejo zootécnico", style = MaterialTheme.typography.titleMedium)
        HandlingAction.entries.forEach { action ->
            Button(
                onClick = { onHandlingSelected(action) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(Dimens.TouchTargetMin)
            ) {
                Text(
                    (if (selectedHandling == action) "✓ " else "") + action.label
                )
            }
        }

        if (selectedHandling == HandlingAction.ROTATE || selectedHandling == HandlingAction.QUARANTINE) {
            Text("Área de destino", style = MaterialTheme.typography.titleMedium)
            LazyColumn {
                items(areas, key = { it.id }) { area ->
                    Button(
                        onClick = { onTargetAreaSelected(area.id) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(Dimens.TouchTargetMin)
                    ) {
                        Text(
                            (if (targetAreaId == area.id) "✓ " else "") + area.name
                        )
                    }
                }
            }
        }

        Button(
            onClick = {
                viewModel.apply(
                    type = ClinicalRecordType.HANDLING,
                    itemName = selectedHandling?.label ?: "",
                    handlingAction = selectedHandling,
                    targetAreaId = targetAreaId
                )
            },
            enabled = selectedHandling != null,
            modifier = Modifier
                .fillMaxWidth()
                .height(Dimens.TouchTargetMin)
        ) {
            Text("Confirmar manejo")
        }
    }
}
