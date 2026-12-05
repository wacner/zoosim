package com.wacner.zoosim.presentation.area

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.hilt.navigation.compose.hiltViewModel
import com.wacner.zoosim.presentation.components.StateChip
import com.wacner.zoosim.ui.theme.Dimens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AreaDetailScreen(
    onOpenAnimal: (Long) -> Unit,
    onBack: () -> Unit,
    viewModel: AreaDetailViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(state.area?.name ?: "Área") },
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
                .padding(Dimens.SpacingMedium),
            verticalArrangement = Arrangement.spacedBy(Dimens.SpacingSmall)
        ) {
            state.area?.let { area ->
                Text(
                    "${area.type.label} · ${"%.1f".format(area.hectares)} ha · capacidad ${area.capacityAnimals}",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Text(
                "${state.animals.size} animales alojados",
                style = MaterialTheme.typography.titleMedium
            )
            LazyColumn(verticalArrangement = Arrangement.spacedBy(Dimens.SpacingSmall)) {
                items(state.animals, key = { it.id }) { animal ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenAnimal(animal.id) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(Dimens.SpacingMedium),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    animal.uniqueCode,
                                    style = MaterialTheme.typography.labelMedium
                                )
                                Text(
                                    "${"%.2f".format(animal.currentWeight)} kg · hambre ${animal.hungerLevel} · sed ${animal.thirstLevel}",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                            StateChip(animal.healthState)
                        }
                    }
                }
            }
        }
    }
}
