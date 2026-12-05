package com.wacner.zoosim.domain.model

enum class HealthState(val label: String) {
    SANO("SANO"),
    SICK("ENFERMO"),
    CRITICAL("CRITICO"),
    DEAD("MUERTO");

    val isAlive: Boolean get() = this != DEAD
    val isCompromised: Boolean get() = this == SICK || this == CRITICAL
}
