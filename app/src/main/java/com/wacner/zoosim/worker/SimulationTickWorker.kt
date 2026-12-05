package com.wacner.zoosim.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.wacner.zoosim.domain.usecase.RunSimulationTickUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class SimulationTickWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParams: WorkerParameters,
    private val runSimulationTickUseCase: RunSimulationTickUseCase,
    private val notificationHelper: SimulationNotificationHelper
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            val outcome = runSimulationTickUseCase.execute()
            if (outcome != null) {
                notificationHelper.notifyTickResult(outcome.newlySickCodes, outcome.newlyDeadCodes)
            }
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }

    companion object {
        const val PERIODIC_WORK_NAME = "simulation_tick_periodic"
        const val ONE_SHOT_WORK_NAME = "simulation_tick_now"
    }
}
