package com.wacner.zoosim.domain.model

sealed class SessionDestination {
    data object Auth : SessionDestination()
    data object Wizard : SessionDestination()
    data class Farm(val experimentId: Long) : SessionDestination()
}
