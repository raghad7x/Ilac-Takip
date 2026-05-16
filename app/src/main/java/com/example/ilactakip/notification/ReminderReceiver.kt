package com.example.ilactakip.notification

import android.annotation.SuppressLint
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.ilactakip.IlacTakipApp
import com.example.ilactakip.MainActivity
import com.example.ilactakip.data.AppDatabase
import com.example.ilactakip.data.DoseLog
import com.example.ilactakip.notification.ReminderScheduler.EXTRA_DOSAGE
import com.example.ilactakip.notification.ReminderScheduler.EXTRA_HOUR
import com.example.ilactakip.notification.ReminderScheduler.EXTRA_MEDICINE_ID
import com.example.ilactakip.notification.ReminderScheduler.EXTRA_MEDICINE_NAME
import com.example.ilactakip.notification.ReminderScheduler.EXTRA_MINUTE
import com.example.ilactakip.notification.ReminderScheduler.EXTRA_SNOOZE_COUNT
import com.example.ilactakip.notification.ReminderScheduler.EXTRA_TIME_INDEX
import com.example.ilactakip.notification.ReminderScheduler.MAX_SNOOZE
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

// ── Alarm tetiklendiğinde (hem normal hem erteleme sonrası) ───────────────
class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val medicineId  = intent.getIntExtra(EXTRA_MEDICINE_ID, -1)
        val timeIndex   = intent.getIntExtra(EXTRA_TIME_INDEX, 0)
        val name        = intent.getStringExtra(EXTRA_MEDICINE_NAME) ?: "İlaç"
        val dosage      = intent.getStringExtra(EXTRA_DOSAGE) ?: ""
        val hour        = intent.getIntExtra(EXTRA_HOUR, 0)
        val minute      = intent.getIntExtra(EXTRA_MINUTE, 0)
        val snoozeCount = intent.getIntExtra(EXTRA_SNOOZE_COUNT, 0)
        if (medicineId == -1) return

        // Bildirimi göster
        showNotification(context, medicineId, timeIndex, name, dosage, hour, minute, snoozeCount)

        // Ertesi gün alarmını planla (NORMAL request kodu — erteleme alarmıyla çakışmaz)
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db  = AppDatabase.getInstance(context)
                val med = db.medicineDao().getById(medicineId)
                if (med != null) {
                    ReminderScheduler.rescheduleNext(
                        context, medicineId, timeIndex, name, dosage, hour, minute, med.daysOfWeek
                    )
                }
            } finally {
                pending.finish()
            }
        }
    }

    private fun showNotification(
        context: Context, medicineId: Int, timeIndex: Int,
        name: String, dosage: String, hour: Int, minute: Int, snoozeCount: Int
    ) {
        val notifId  = medicineId * 100 + timeIndex
        val timeText = "%02d:%02d".format(hour, minute)
        val content  = if (dosage.isBlank()) name else "$name  •  $dosage"

        // Uygulamayı aç
        val openPi = PendingIntent.getActivity(
            context, notifId + 1000,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            piFlags()
        )

        // "Aldım" butonu
        val takenPi = PendingIntent.getBroadcast(
            context, notifId + 50000,
            Intent(context, MarkTakenReceiver::class.java).apply {
                action = "com.example.ilactakip.MARK_TAKEN"
                putExtra(EXTRA_MEDICINE_ID, medicineId)
                putExtra(EXTRA_TIME_INDEX,  timeIndex)
                putExtra(EXTRA_HOUR,        hour)
                putExtra(EXTRA_MINUTE,      minute)
            },
            piFlags()
        )

        // "Ertele" butonu → SnoozeReceiver'a gider
        val snoozePi = PendingIntent.getBroadcast(
            context, notifId + 90000,
            Intent(context, SnoozeReceiver::class.java).apply {
                action = "com.example.ilactakip.SNOOZE"
                putExtra(EXTRA_MEDICINE_ID,   medicineId)
                putExtra(EXTRA_TIME_INDEX,    timeIndex)
                putExtra(EXTRA_MEDICINE_NAME, name)
                putExtra(EXTRA_DOSAGE,        dosage)
                putExtra(EXTRA_HOUR,          hour)
                putExtra(EXTRA_MINUTE,        minute)
                putExtra(EXTRA_SNOOZE_COUNT,  snoozeCount)
            },
            piFlags()
        )

        val remaining = MAX_SNOOZE - snoozeCount
        val builder = NotificationCompat.Builder(context, IlacTakipApp.CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("$timeText – İlaç vakti")
            .setContentText(content)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(openPi)
            .addAction(0, "✓ Aldım", takenPi)

        if (snoozeCount < MAX_SNOOZE) {
            builder.addAction(0, "⏰ Ertele ($remaining hak)", snoozePi)
        }

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(notifId, builder.build())
    }

    private fun piFlags() =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        else
            PendingIntent.FLAG_UPDATE_CURRENT
}

// ── "Ertele" butonuna basıldığında ───────────────────────────────────────
class SnoozeReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val medicineId  = intent.getIntExtra(EXTRA_MEDICINE_ID, -1)
        val timeIndex   = intent.getIntExtra(EXTRA_TIME_INDEX, 0)
        val name        = intent.getStringExtra(EXTRA_MEDICINE_NAME) ?: "İlaç"
        val dosage      = intent.getStringExtra(EXTRA_DOSAGE) ?: ""
        val hour        = intent.getIntExtra(EXTRA_HOUR, 0)
        val minute      = intent.getIntExtra(EXTRA_MINUTE, 0)
        val snoozeCount = intent.getIntExtra(EXTRA_SNOOZE_COUNT, 0)
        if (medicineId == -1) return

        // Mevcut bildirimi kapat
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.cancel(medicineId * 100 + timeIndex)

        val newCount = snoozeCount + 1

        if (newCount >= MAX_SNOOZE) {
            // 3. erteleme — Artık ertele hakkı yok, ACİL uyarı
            showUrgentNotification(context, medicineId, timeIndex, name, dosage, hour, minute)
        } else {
            // 5 dk sonra SNOOZE request koduyla alarm — normal alarmı ezmez
            ReminderScheduler.scheduleSnooze(
                context, medicineId, timeIndex, name, dosage, hour, minute, newCount
            )
        }
    }

    @SuppressLint("WrongConstant")
    private fun showUrgentNotification(
        context: Context, medicineId: Int, timeIndex: Int,
        name: String, dosage: String, hour: Int, minute: Int
    ) {
        val notifId  = medicineId * 100 + timeIndex
        val timeText = "%02d:%02d".format(hour, minute)
        val content  = if (dosage.isBlank()) name else "$name  •  $dosage"

        var flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        else
            PendingIntent.FLAG_UPDATE_CURRENT

        val openPi = PendingIntent.getActivity(
            context, notifId + 200000,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            flags
        )

        val takenPi = PendingIntent.getBroadcast(
            context, notifId + 150000,
            Intent(context, MarkTakenReceiver::class.java).apply {
                action = "com.example.ilactakip.MARK_TAKEN"
                putExtra(EXTRA_MEDICINE_ID, medicineId)
                putExtra(EXTRA_TIME_INDEX,  timeIndex)
                putExtra(EXTRA_HOUR,        hour)
                putExtra(EXTRA_MINUTE,      minute)
            },
            flags
        )

        val notif = NotificationCompat.Builder(context, IlacTakipApp.URGENT_CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle("!!! $timeText – İLACINIZI ALMANIZ GEREKİYOR !!!")
            .setContentText(content)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("$content\n\nBu ilacı $MAX_SNOOZE kez erteledi. Lütfen hemen alın!")
            )
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(false)
            .setOngoing(true)
            .setColor(Color.RED)
            .setColorized(true)
            .setVibrate(longArrayOf(0, 700, 200, 700, 200, 700))
            .setContentIntent(openPi)
            .addAction(0, "✓ Şimdi Aldım", takenPi)
            .build()

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(notifId, notif)
    }
}

// ── "Aldım" butonuna basıldığında ────────────────────────────────────────
class MarkTakenReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val medicineId = intent.getIntExtra(EXTRA_MEDICINE_ID, -1)
        val timeIndex  = intent.getIntExtra(EXTRA_TIME_INDEX, 0)
        val hour       = intent.getIntExtra(EXTRA_HOUR, 0)
        val minute     = intent.getIntExtra(EXTRA_MINUTE, 0)
        if (medicineId == -1) return

        // Bildirimi (hem normal hem acil) kapat
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.cancel(medicineId * 100 + timeIndex)

        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db  = AppDatabase.getInstance(context)
                val cal = java.util.Calendar.getInstance().apply {
                    set(java.util.Calendar.HOUR_OF_DAY, hour)
                    set(java.util.Calendar.MINUTE,      minute)
                    set(java.util.Calendar.SECOND,      0)
                    set(java.util.Calendar.MILLISECOND, 0)
                }
                db.doseLogDao().insert(
                    DoseLog(
                        medicineId  = medicineId,
                        scheduledAt = cal.timeInMillis,
                        status      = "taken"
                    )
                )
                // Stoktan 1 düş
                val med = db.medicineDao().getById(medicineId)
                if (med != null && (med.stockCount ?: 0) > 0) {
                    db.medicineDao().updateStock(medicineId, (med.stockCount ?: 1) - 1)
                }
            } finally {
                pending.finish()
            }
        }
    }
}