package com.example.ilactakip

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build

class IlacTakipApp : Application() {
    override fun onCreate() {
        super.onCreate()
        createChannels()
    }

    private fun createChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(NOTIFICATION_SERVICE) as NotificationManager

            // Normal hatırlatma kanalı
            nm.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, "İlaç Hatırlatıcıları", NotificationManager.IMPORTANCE_HIGH).apply {
                    description = "Planlanan ilaç saatleri için bildirimler."
                    enableVibration(true)
                }
            )

            // Acil uyarı kanalı (3. ertelemede)
            nm.createNotificationChannel(
                NotificationChannel(URGENT_CHANNEL_ID, "Acil İlaç Uyarıları", NotificationManager.IMPORTANCE_MAX).apply {
                    description = "3 kere ertelenen ilaçlar için kritik uyarı."
                    enableVibration(true)
                    vibrationPattern = longArrayOf(0, 500, 200, 500, 200, 500)
                    enableLights(true)
                    lightColor = android.graphics.Color.RED
                }
            )
        }
    }

    companion object {
        const val CHANNEL_ID        = "ilac_reminders"
        const val URGENT_CHANNEL_ID = "ilac_urgent"
    }
}