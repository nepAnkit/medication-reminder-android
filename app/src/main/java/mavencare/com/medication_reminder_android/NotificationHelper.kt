package mavencare.com.medication_reminder_android

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

object NotificationHelper {
    private const val CHANNEL_ID = "medication_reminders"
    private const val TYPE_DUE = 1
    private const val TYPE_MISSED = 2

    fun showDue(context: Context, medication: Medication) {
        val title = context.getString(R.string.notification_due_title)
        val text = context.getString(
            R.string.notification_due_text,
            medication.name,
            medication.dosage
        )
        val sound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        show(
            context = context,
            medication = medication,
            title = title,
            text = text,
            sound = sound,
            type = TYPE_DUE,
            priority = Notification.PRIORITY_HIGH
        )
    }

    fun showMissed(context: Context, medication: Medication) {
        val title = context.getString(R.string.notification_missed_title)
        val text = context.getString(
            R.string.notification_missed_text,
            medication.name,
            medication.dosage
        )
        val sound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
        show(
            context = context,
            medication = medication,
            title = title,
            text = text,
            sound = sound,
            type = TYPE_MISSED,
            priority = Notification.PRIORITY_MAX
        )
    }

    private fun show(
        context: Context,
        medication: Medication,
        title: String,
        text: String,
        sound: Uri?,
        type: Int,
        priority: Int
    ) {
        createChannel(context)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val contentIntent = PendingIntent.getActivity(
            context,
            medication.id.hashCode(),
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(text)
            .setContentIntent(contentIntent)
            .setAutoCancel(true)
            .setPriority(priority)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setSound(sound)
            .build()
        NotificationManagerCompat.from(context).notify(notificationId(medication, type), notification)
    }

    private fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.notification_channel_description)
            }
            context.getSystemService(NotificationManager::class.java)
                ?.createNotificationChannel(channel)
        }
    }

    private fun notificationId(medication: Medication, type: Int): Int {
        val id = medication.id xor (medication.id ushr 32)
        return id.toInt() * 10 + type
    }
}
