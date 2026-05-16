package com.example.ilactakip.notification

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.ilactakip.data.Medicine
import java.util.Calendar

object ReminderScheduler {

    fun scheduleAll(context: Context, medicine: Medicine) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        medicine.times.forEachIndexed { idx, t ->
            val parts  = t.split(":")
            if (parts.size != 2) return@forEachIndexed
            val hour   = parts[0].toIntOrNull() ?: return@forEachIndexed
            val minute = parts[1].toIntOrNull() ?: return@forEachIndexed
            val triggerAt = nextTriggerMillis(hour, minute, medicine.daysOfWeek)
            setAlarm(am, buildReminderPi(context, medicine.id, idx, medicine.name, medicine.dosage, hour, minute, 0), triggerAt)
        }
    }

    fun cancelAll(context: Context, medicine: Medicine) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        medicine.times.forEachIndexed { idx, t ->
            val parts  = t.split(":")
            val hour   = parts.getOrNull(0)?.toIntOrNull() ?: 0
            val minute = parts.getOrNull(1)?.toIntOrNull() ?: 0
            // Normal alarm
            val pi = buildReminderPi(context, medicine.id, idx, medicine.name, medicine.dosage, hour, minute, 0)
            am.cancel(pi); pi.cancel()
            // Erteleme alarmı varsa onu da iptal et
            val snoozePi = buildSnoozePi(context, medicine.id, idx, medicine.name, medicine.dosage, hour, minute, 0)
            am.cancel(snoozePi); snoozePi.cancel()
        }
    }

    /** Ertesi gün/haftaki normal alarmı planla — her zaman NORMAL request kodu kullanır */
    fun rescheduleNext(
        context: Context, medicineId: Int, timeIndex: Int,
        medicineName: String, dosage: String, hour: Int, minute: Int,
        daysOfWeek: List<Int>
    ) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val triggerAt = nextTriggerMillis(hour, minute, daysOfWeek, fromTomorrow = true)
        // NORMAL request kodu → erteleme alarmını EZMİYOR
        setAlarm(am, buildReminderPi(context, medicineId, timeIndex, medicineName, dosage, hour, minute, 0), triggerAt)
    }

    /** 5 dakika sonrası için erteleme alarmı — AYRI request kodu kullanır */
    fun scheduleSnooze(
        context: Context, medicineId: Int, timeIndex: Int,
        medicineName: String, dosage: String, hour: Int, minute: Int,
        snoozeCount: Int
    ) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val triggerAt = System.currentTimeMillis() + 5 * 60 * 1000L
        // SNOOZE request kodu → normal alarmı EZMİYOR
        setAlarm(am, buildSnoozePi(context, medicineId, timeIndex, medicineName, dosage, hour, minute, snoozeCount), triggerAt)
    }

    // ── PendingIntent oluşturucular ───────────────────────────────

    /** Normal alarm PI — requestCode = medicineId*100 + timeIndex */
    fun buildReminderPi(
        context: Context, medicineId: Int, timeIndex: Int,
        medicineName: String, dosage: String, hour: Int, minute: Int,
        snoozeCount: Int
    ): PendingIntent = PendingIntent.getBroadcast(
        context,
        normalRequestCode(medicineId, timeIndex),
        reminderIntent(context, medicineId, timeIndex, medicineName, dosage, hour, minute, snoozeCount)
            .apply { action = "com.example.ilactakip.REMINDER" },
        piFlags()
    )

    /** Erteleme alarm PI — requestCode = medicineId*100 + timeIndex + 20000 (normal alarmla çakışmaz) */
    fun buildSnoozePi(
        context: Context, medicineId: Int, timeIndex: Int,
        medicineName: String, dosage: String, hour: Int, minute: Int,
        snoozeCount: Int
    ): PendingIntent = PendingIntent.getBroadcast(
        context,
        snoozeRequestCode(medicineId, timeIndex),
        reminderIntent(context, medicineId, timeIndex, medicineName, dosage, hour, minute, snoozeCount)
            .apply { action = "com.example.ilactakip.SNOOZE_REMINDER" },
        piFlags()
    )

    private fun reminderIntent(
        context: Context, medicineId: Int, timeIndex: Int,
        medicineName: String, dosage: String, hour: Int, minute: Int,
        snoozeCount: Int
    ) = Intent(context, ReminderReceiver::class.java).apply {
        putExtra(EXTRA_MEDICINE_ID,   medicineId)
        putExtra(EXTRA_TIME_INDEX,    timeIndex)
        putExtra(EXTRA_MEDICINE_NAME, medicineName)
        putExtra(EXTRA_DOSAGE,        dosage)
        putExtra(EXTRA_HOUR,          hour)
        putExtra(EXTRA_MINUTE,        minute)
        putExtra(EXTRA_SNOOZE_COUNT,  snoozeCount)
    }

    private fun piFlags() =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        else
            PendingIntent.FLAG_UPDATE_CURRENT

    fun setAlarm(am: AlarmManager, pi: PendingIntent, triggerAt: Long) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && am.canScheduleExactAlarms()) {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
            } else {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
            }
        } catch (_: SecurityException) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
        }
    }

    fun nextTriggerMillis(
        hour: Int, minute: Int, daysOfWeek: List<Int>, fromTomorrow: Boolean = false
    ): Long {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE,      minute)
            set(Calendar.SECOND,      0)
            set(Calendar.MILLISECOND, 0)
            if (fromTomorrow || timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_YEAR, 1)
        }
        if (daysOfWeek.isEmpty() || daysOfWeek.size == 7) return cal.timeInMillis
        repeat(7) {
            if (daysOfWeek.contains(isoDayOfWeek(cal))) return cal.timeInMillis
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        return cal.timeInMillis
    }

    private fun isoDayOfWeek(cal: Calendar): Int {
        val d = cal.get(Calendar.DAY_OF_WEEK)
        return if (d == Calendar.SUNDAY) 7 else d - 1
    }

    private fun normalRequestCode(medicineId: Int, timeIndex: Int) = medicineId * 100 + timeIndex
    private fun snoozeRequestCode(medicineId: Int, timeIndex: Int)  = medicineId * 100 + timeIndex + 20000

    const val EXTRA_MEDICINE_ID   = "medicineId"
    const val EXTRA_TIME_INDEX    = "timeIndex"
    const val EXTRA_MEDICINE_NAME = "medicineName"
    const val EXTRA_DOSAGE        = "dosage"
    const val EXTRA_HOUR          = "hour"
    const val EXTRA_MINUTE        = "minute"
    const val EXTRA_SNOOZE_COUNT  = "snoozeCount"
    const val MAX_SNOOZE          = 3
}