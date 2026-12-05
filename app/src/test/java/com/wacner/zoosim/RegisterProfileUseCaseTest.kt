package com.wacner.zoosim

import com.wacner.zoosim.domain.model.User
import com.wacner.zoosim.domain.usecase.RegisterProfileUseCase
import com.wacner.zoosim.fakes.FakeUserRepository
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import kotlinx.coroutines.test.runTest

@DisplayName("RegisterProfileUseCase: validación y registro del investigador")
class RegisterProfileUseCaseTest {

    private val userRepository = FakeUserRepository()
    private val useCase = RegisterProfileUseCase(userRepository)

    private val validUser = User(
        fullName = "Ana María Pérez",
        email = "ana@ula.ve",
        idCard = "V-12345678",
        phone = "+584141234567"
    )

    @Test
    fun `registra un perfil valido`() = runTest {
        val result = useCase.execute(validUser)
        assertTrue(result is RegisterProfileUseCase.RegistrationResult.Success)
        assertEquals(1, userRepository.inserted.size)
        assertEquals("Ana María Pérez", userRepository.inserted.first().fullName)
    }

    @Test
    fun `rechaza un perfil con errores y no inserta nada`() = runTest {
        val result = useCase.execute(
            validUser.copy(fullName = "A1", email = "correo-invalido", idCard = "X-12", phone = "123")
        )
        assertTrue(result is RegisterProfileUseCase.RegistrationResult.Error)
        val errors = (result as RegisterProfileUseCase.RegistrationResult.Error).fieldErrors
        assertEquals(4, errors.size)
        assertTrue(errors.containsKey("nombre"))
        assertTrue(errors.containsKey("correo"))
        assertTrue(errors.containsKey("cedula"))
        assertTrue(errors.containsKey("telefono"))
        assertTrue(userRepository.inserted.isEmpty())
    }
}
