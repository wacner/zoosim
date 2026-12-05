package com.wacner.zoosim

import com.wacner.zoosim.domain.util.Validators
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("Validadores de formulario (nombre, correo, cédula, teléfono, contraseña)")
class ValidatorsTest {

    @Test
    fun `acepta un nombre con letras y espacios`() {
        assertNull(Validators.nameError("Ana María Pérez"))
        assertNull(Validators.nameError("José Ñáñez"))
    }

    @Test
    fun `rechaza nombres vacios con numeros o muy cortos`() {
        assertEquals("El nombre es obligatorio", Validators.nameError(""))
        assertEquals("El nombre es obligatorio", Validators.nameError("   "))
        assertEquals(
            "Solo letras y espacios (3 a 60)",
            Validators.nameError("Ana123")
        )
        assertEquals(
            "Solo letras y espacios (3 a 60)",
            Validators.nameError("An")
        )
    }

    @Test
    fun `acepta correos con formato valido`() {
        assertNull(Validators.emailError("investigador@ula.ve"))
        assertNull(Validators.emailError("user.name+tag@sub.dominio.com"))
    }

    @Test
    fun `rechaza correos invalidos con mensajes explicativos`() {
        assertEquals("El correo es obligatorio", Validators.emailError("  "))
        assertEquals("Falta el carácter @ en el correo", Validators.emailError("usuario.sin.arroba"))
        assertEquals("Formato de correo inválido", Validators.emailError("usuario@@dominio"))
    }

    @Test
    fun `acepta cedulas venezolanas con o sin guion`() {
        assertNull(Validators.idCardError("V-12345678"))
        assertNull(Validators.idCardError("V12345678"))
        assertNull(Validators.idCardError("e-12345"))
    }

    @Test
    fun `rechaza cedulas con formato incorrecto`() {
        assertEquals("La cédula es obligatoria", Validators.idCardError(""))
        assertEquals("Formato esperado: V-12345678", Validators.idCardError("X-12345678"))
        assertEquals("Formato esperado: V-12345678", Validators.idCardError("V-123"))
    }

    @Test
    fun `acepta telefonos de 10 a 15 digitos`() {
        assertNull(Validators.phoneError("+584141234567"))
        assertNull(Validators.phoneError("0414123456"))
    }

    @Test
    fun `rechaza telefonos con letras o longitud incorrecta`() {
        assertEquals("El teléfono es obligatorio", Validators.phoneError(""))
        assertEquals(
            "Solo dígitos (10 a 15, con + opcional)",
            Validators.phoneError("0414-abc")
        )
        assertEquals(
            "Solo dígitos (10 a 15, con + opcional)",
            Validators.phoneError("0414123")
        )
    }

    @Test
    fun `acepta contrasenas con los cuatro tipos de caracter`() {
        assertNull(Validators.passwordError("ZooSim2024*"))
    }

    @Test
    fun `rechaza contrasenas incompletas`() {
        assertEquals("La contraseña es obligatoria", Validators.passwordError(""))
        assertEquals("Mínimo 8 caracteres", Validators.passwordError("Ab1*"))
        assertEquals(
            "Debe incluir mayúscula, minúscula, número y símbolo",
            Validators.passwordError("solo Minusculas1")
        )
        assertEquals(
            "Debe incluir mayúscula, minúscula, número y símbolo",
            Validators.passwordError("SINSMAYUSCULAS1*")
        )
        assertEquals(
            "Debe incluir mayúscula, minúscula, número y símbolo",
            Validators.passwordError("SinSimbolo123")
        )
    }
}
