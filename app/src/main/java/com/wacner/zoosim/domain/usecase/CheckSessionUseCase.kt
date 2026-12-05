package com.wacner.zoosim.domain.usecase

import javax.inject.Inject
import com.wacner.zoosim.domain.model.SessionDestination
import com.wacner.zoosim.domain.repository.ExperimentRepository
import com.wacner.zoosim.domain.repository.UserRepository

class CheckSessionUseCase @Inject constructor(
    private val userRepository: UserRepository,
    private val experimentRepository: ExperimentRepository
) {
    suspend fun execute(): SessionDestination {
        if (userRepository.count() == 0) return SessionDestination.Auth
        val experiment = experimentRepository.getActive()
        return if (experiment != null && !experiment.isFinished) {
            SessionDestination.Farm(experiment.id)
        } else {
            SessionDestination.Wizard
        }
    }
}
