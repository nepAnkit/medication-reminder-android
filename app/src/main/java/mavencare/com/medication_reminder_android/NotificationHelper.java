package mavencare.com.medication_reminder_android;

import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.media.RingtoneManager;
import android.net.Uri;
import android.support.v4.app.NotificationCompat;

public class NotificationHelper {
    public static void showDue(Context context, Medication medication) {
        String title = context.getString(R.string.notification_due_title);
        String text = context.getString(R.string.notification_due_text,
                medication.getName(), medication.getDosage());
        Uri sound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
        show(context, medication, title, text, sound,
                (int) (medication.getId() * 10) + 1, Notification.PRIORITY_HIGH);
    }

    public static void showMissed(Context context, Medication medication) {
        String title = context.getString(R.string.notification_missed_title);
        String text = context.getString(R.string.notification_missed_text,
                medication.getName(), medication.getDosage());
        Uri sound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
        show(context, medication, title, text, sound,
                (int) (medication.getId() * 10) + 2, Notification.PRIORITY_MAX);
    }

    private static void show(Context context, Medication medication, String title, String text,
                             Uri sound, int notificationId, int priority) {
        Intent intent = new Intent(context, MainActivity.class);
        PendingIntent contentIntent = PendingIntent.getActivity(context, (int) medication.getId(),
                intent, PendingIntent.FLAG_UPDATE_CURRENT);
        Notification notification = new NotificationCompat.Builder(context)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(title)
                .setContentText(text)
                .setContentIntent(contentIntent)
                .setAutoCancel(true)
                .setPriority(priority)
                .setCategory(NotificationCompat.CATEGORY_REMINDER)
                .setSound(sound)
                .build();
        NotificationManager manager =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        manager.notify(notificationId, notification);
    }
}
