package com.wacner.zoosim.domain.util

import java.util.regex.Pattern

object Validators {

    private val EMAIL_PATTERN = Pattern.compile(
        "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    )

    private val PASSWORD_PATTERN = Pattern.compile(
        "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@\$!%*?&#+\\-_.])[A-Za-z\\d@\$!%*?&#+\\-_.]{8,}$"
    )

    private val ID_CARD_PATTERN = Pattern.compile("^[VEJG]-?\\d{5,9}$", Pattern.CASE_INSENSITIVE)

    private val PHONE_PATTERN = Pattern.compile("^\\+?[0-9]{10,15}$")

    private val NAME_PATTERN = Pattern.compile("^[A-Za-zÁÉÍÓÚÑáéíóúñ\\s]{3,60}$")

    fun emailError(email: String): String? = when {
        email.isBlank() -> "El correo es obligatorio"
        !email.contains("@") -> "Falta el carácter @ en el correo"
        !EMAIL_PATTERN.matcher(email).matches() -> "Formato de correo inválido"
        else -> null
    }

    fun passwordError(password: String): String? = when {
        password.isBlank() -> "La contraseña es obligatoria"
        password.length < 8 -> "Mínimo 8 caracteres"
        !PASSWORD_PATTERN.matcher(password).matches() ->
            "Debe incluir mayúscula, minúscula, número y símbolo"
        else -> null
    }

    fun idCardError(idCard: String): String? = when {
        idCard.isBlank() -> "La cédula es obligatoria"
        !ID_CARD_PATTERN.matcher(idCard.replace(" ", "")).matches() ->
            "Formato esperado: V-12345678"
        else -> null
    }

    fun phoneError(phone: String): String? = when {
        phone.isBlank() -> "El teléfono es obligatorio"
        !PHONE_PATTERN.matcher(phone.replace(" ", "")).matches() ->
            "Solo dígitos (10 a 15, con + opcional)"
        else -> null
    }

    fun nameError(name: String): String? = when {
        name.isBlank() -> "El nombre es obligatorio"
        !NAME_PATTERN.matcher(name).matches() -> "Solo letras y espacios (3 a 60)"
        else -> null
    }
}
