package mavencare.com.medication_reminder_android

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build

object AlarmScheduler {
    private const val TYPE_DUE = 1
    private const val TYPE_MISSED = 2

    fun schedule(context: Context, medication: Medication) {
        cancel(context, medication)
        if (medication.taken) return

        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        val now = System.currentTimeMillis()
        val time = medication.timeMillis()
        if (time > now) {
            scheduleExact(
                alarmManager,
                time,
                pendingIntent(context, medication, ReminderReceiver.ACTION_DUE, TYPE_DUE)
            )
        }
        val missedAt = time + Medication.WINDOW_MILLIS
        if (missedAt > now) {
            scheduleExact(
                alarmManager,
                missedAt,
                pendingIntent(context, medication, ReminderReceiver.ACTION_MISSED, TYPE_MISSED)
            )
        }
    }

    fun cancel(context: Context, medication: Medication) {
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        alarmManager.cancel(
            pendingIntent(context, medication, ReminderReceiver.ACTION_DUE, TYPE_DUE)
        )
        alarmManager.cancel(
            pendingIntent(context, medication, ReminderReceiver.ACTION_MISSED, TYPE_MISSED)
        )
    }

    fun canScheduleExactAlarms(context: Context): Boolean {
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return false
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()
    }

    private fun scheduleExact(
        alarmManager: AlarmManager,
        triggerAtMillis: Long,
        operation: PendingIntent
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            !alarmManager.canScheduleExactAlarms()
        ) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, operation)
        } else {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                operation
            )
        }
    }

    private fun pendingIntent(
        context: Context,
        medication: Medication,
        action: String,
        type: Int
    ): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            this.action = action
            putExtra(ReminderReceiver.EXTRA_ID, medication.id)
        }
        val requestCode = requestCode(medication, type)
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun requestCode(medication: Medication, type: Int): Int {
        val id = medication.id xor (medication.id ushr 32)
        return id.toInt() * 10 + type
    }
}
