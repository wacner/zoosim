package com.wacner.zoosim.presentation.auth

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.wacner.zoosim.ui.theme.Dimens

@Composable
fun AuthScreen(
    onRegistered: () -> Unit,
    onLoggedIn: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    val avatarPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri -> uri?.let(viewModel::onAvatarSelected) }

    LaunchedEffect(state.completed) {
        if (state.completed) {
            if (state.isRegisterMode) onRegistered() else onLoggedIn()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(Dimens.SpacingMedium),
        verticalArrangement = Arrangement.spacedBy(Dimens.SpacingSmall)
    ) {
        Text(
            text = if (state.isRegisterMode) "Registro de Perfil" else "Iniciar Sesión",
            style = MaterialTheme.typography.headlineSmall
        )

        if (state.isRegisterMode) {
            OutlinedTextField(
                value = state.fullName,
                onValueChange = viewModel::onFullNameChange,
                label = { Text("Nombre completo") },
                isError = state.nameError != null,
                supportingText = state.nameError?.let { { Text(it) } } ?: { Text("") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = state.idCard,
                onValueChange = viewModel::onIdCardChange,
                label = { Text("Cédula / Identificación (V-12345678)") },
                isError = state.idCardError != null,
                supportingText = state.idCardError?.let { { Text(it) } } ?: { Text("") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = state.phone,
                onValueChange = viewModel::onPhoneChange,
                label = { Text("Teléfono (+584141234567)") },
                isError = state.phoneError != null,
                supportingText = state.phoneError?.let { { Text(it) } } ?: { Text("") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedButton(
                onClick = {
                    avatarPicker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(Dimens.TouchTargetMin)
            ) {
                Text(
                    text = if (state.avatarUri != null) "Avatar seleccionado ✓" else "Seleccionar avatar (opcional)"
                )
            }
        }

        OutlinedTextField(
            value = state.email,
            onValueChange = viewModel::onEmailChange,
            label = { Text("Correo electrónico") },
            isError = state.emailError != null,
            supportingText = state.emailError?.let { { Text(it) } } ?: { Text("") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = state.password,
            onValueChange = viewModel::onPasswordChange,
            label = { Text("Contraseña") },
            isError = state.passwordError != null,
            supportingText = state.passwordError?.let { { Text(it) } } ?: { Text("") },
            modifier = Modifier.fillMaxWidth()
        )

        state.formError?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Button(
            onClick = viewModel::submit,
            enabled = !state.isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .height(Dimens.TouchTargetMin)
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp))
            } else {
                Text(if (state.isRegisterMode) "Confirmar registro" else "Entrar")
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilterChip(
                selected = state.isRegisterMode,
                onClick = { viewModel.toggleMode(true) },
                label = { Text("Registrarme") }
            )
            Spacer(Modifier.height(Dimens.SpacingSmall))
            FilterChip(
                selected = !state.isRegisterMode,
                onClick = { viewModel.toggleMode(false) },
                label = { Text("Ya tengo perfil") }
            )
        }
    }
}
