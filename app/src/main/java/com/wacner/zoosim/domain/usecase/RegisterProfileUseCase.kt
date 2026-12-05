package com.wacner.zoosim.domain.usecase

import javax.inject.Inject
import com.wacner.zoosim.domain.model.User
import com.wacner.zoosim.domain.repository.UserRepository
import com.wacner.zoosim.domain.util.Validators

class RegisterProfileUseCase @Inject constructor(private val userRepository: UserRepository) {

    suspend fun execute(user: User): RegistrationResult {
        val errors = listOfNotNull(
            Validators.nameError(user.fullName)?.let { "nombre" to it },
            Validators.emailError(user.email)?.let { "correo" to it },
            Validators.idCardError(user.idCard)?.let { "cedula" to it },
            Validators.phoneError(user.phone)?.let { "telefono" to it }
        ).toMap()
        if (errors.isNotEmpty()) return RegistrationResult.Error(errors)

        userRepository.insert(user)
        return RegistrationResult.Success
    }

    sealed class RegistrationResult {
        data object Success : RegistrationResult()
        data class Error(val fieldErrors: Map<String, String>) : RegistrationResult()
    }
}
