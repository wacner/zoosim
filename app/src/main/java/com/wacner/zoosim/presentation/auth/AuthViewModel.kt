package com.wacner.zoosim.presentation.auth

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wacner.zoosim.domain.model.User
import com.wacner.zoosim.domain.repository.UserRepository
import com.wacner.zoosim.domain.usecase.RegisterProfileUseCase
import com.wacner.zoosim.domain.util.Validators
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject

data class AuthUiState(
    val isRegisterMode: Boolean = true,
    val fullName: String = "",
    val email: String = "",
    val idCard: String = "",
    val phone: String = "",
    val password: String = "",
    val avatarUri: Uri? = null,
    val nameError: String? = null,
    val emailError: String? = null,
    val idCardError: String? = null,
    val phoneError: String? = null,
    val passwordError: String? = null,
    val formError: String? = null,
    val isLoading: Boolean = false,
    val completed: Boolean = false
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val userRepository: UserRepository,
    private val registerProfileUseCase: RegisterProfileUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(AuthUiState())
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            _state.update { it.copy(isRegisterMode = userRepository.count() == 0) }
        }
    }

    fun onFullNameChange(value: String) = _state.update {
        it.copy(fullName = value, nameError = Validators.nameError(value))
    }

    fun onEmailChange(value: String) = _state.update {
        it.copy(email = value, emailError = Validators.emailError(value))
    }

    fun onIdCardChange(value: String) = _state.update {
        it.copy(idCard = value, idCardError = Validators.idCardError(value))
    }

    fun onPhoneChange(value: String) = _state.update {
        it.copy(phone = value, phoneError = Validators.phoneError(value))
    }

    fun onPasswordChange(value: String) = _state.update {
        it.copy(password = value, passwordError = Validators.passwordError(value))
    }

    fun onAvatarSelected(uri: Uri) = _state.update { it.copy(avatarUri = uri) }

    fun submit() {
        val current = _state.value
        if (current.isLoading) return
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, formError = null) }
            if (current.isRegisterMode) {
                val user = User(
                    fullName = current.fullName.trim(),
                    email = current.email.trim(),
                    idCard = current.idCard.trim(),
                    phone = current.phone.trim(),
                    avatarPath = current.avatarUri?.let { copyAvatarToLocal(it) }
                )
                when (val result = registerProfileUseCase.execute(user)) {
                    is RegisterProfileUseCase.RegistrationResult.Success ->
                        _state.update { it.copy(isLoading = false, completed = true) }
                    is RegisterProfileUseCase.RegistrationResult.Error -> _state.update {
                        it.copy(
                            isLoading = false,
                            nameError = result.fieldErrors["nombre"],
                            emailError = result.fieldErrors["correo"],
                            idCardError = result.fieldErrors["cedula"],
                            phoneError = result.fieldErrors["telefono"]
                        )
                    }
                }
            } else {
                if (userRepository.count() > 0) {
                    _state.update { it.copy(isLoading = false, completed = true) }
                } else {
                    _state.update {
                        it.copy(isLoading = false, formError = "No existe un perfil registrado")
                    }
                }
            }
        }
    }

    private suspend fun copyAvatarToLocal(uri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            val dir = File(context.filesDir, "avatars").apply { mkdirs() }
            val file = File(dir, "avatar_${System.currentTimeMillis()}.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                file.outputStream().use { output -> input.copyTo(output) }
            }
            file.absolutePath
        }.getOrNull()
    }

    fun toggleMode(registerMode: Boolean) = _state.update {
        it.copy(
            isRegisterMode = registerMode,
            formError = null,
            nameError = null,
            emailError = null,
            idCardError = null,
            phoneError = null,
            passwordError = null
        )
    }
}
