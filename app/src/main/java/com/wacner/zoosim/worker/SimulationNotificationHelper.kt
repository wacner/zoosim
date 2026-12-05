package com.wacner.zoosim.worker

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SimulationNotificationHelper @Inject constructor(
    @ApplicationContext private val context: Context
) {

    fun notifyTickResult(newlySickCodes: List<String>, newlyDeadCodes: List<String>) {
        if (newlySickCodes.isEmpty() && newlyDeadCodes.isEmpty()) return
        if (!canNotify()) return

        val message = buildString {
            if (newlySickCodes.isNotEmpty()) {
                append("Brote detectado en ${newlySickCodes.size} animal(es): ")
                append(newlySickCodes.take(3).joinToString(", "))
                if (newlySickCodes.size > 3) append("…")
                append(". Aplique el tratamiento adecuado antes de las 48 h.")
            }
            if (newlyDeadCodes.isNotEmpty()) {
                if (isNotEmpty()) append(" · ")
                append("Se registraron ${newlyDeadCodes.size} muerte(s).")
            }
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_notify_error)
            .setContentTitle("ZooSim · Alerta sanitaria")
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
        } catch (_: SecurityException) {
        }
    }

    private fun canNotify(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
    }

    companion object {
        const val CHANNEL_ID = "simulation_alerts"
        const val NOTIFICATION_ID = 1001

        fun ensureChannel(context: Context) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Alertas de simulación",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Brotes epidemiológicos y mortalidad en el experimento activo"
            }
            manager.createNotificationChannel(channel)
        }
    }
}
