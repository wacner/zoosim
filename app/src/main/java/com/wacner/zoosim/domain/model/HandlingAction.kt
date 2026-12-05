package com.wacner.zoosim.domain.model

enum class HandlingAction(val label: String) {
    ROTATE("Rotación de potrero"),
    QUARANTINE("Aislamiento en cuarentena"),
    WEIGHING("Pesaje de control"),
    CLEAN("Limpieza e higiene del área")
}
