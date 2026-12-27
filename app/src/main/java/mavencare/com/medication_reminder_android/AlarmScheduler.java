package mavencare.com.medication_reminder_android;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

import java.util.List;

public class AlarmScheduler {
    private static final int TYPE_DUE = 1;
    private static final int TYPE_MISSED = 2;

    public static void scheduleAll(Context context, List<Medication> medications) {
        for (Medication medication : medications) {
            schedule(context, medication);
        }
    }

    public static void schedule(Context context, Medication medication) {
        cancel(context, medication);
        if (medication.isTaken()) {
            return;
        }
        AlarmManager alarmManager =
                (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        long now = System.currentTimeMillis();
        long time = medication.getTimeMillis();
        if (time > now) {
            alarmManager.setExact(AlarmManager.RTC_WAKEUP, time,
                    pendingIntent(context, medication, ReminderReceiver.ACTION_DUE, TYPE_DUE));
        }
        long missedAt = time + Medication.WINDOW_MILLIS;
        if (missedAt > now) {
            alarmManager.setExact(AlarmManager.RTC_WAKEUP, missedAt,
                    pendingIntent(context, medication, ReminderReceiver.ACTION_MISSED, TYPE_MISSED));
        }
    }

    public static void cancel(Context context, Medication medication) {
        AlarmManager alarmManager =
                (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        alarmManager.cancel(pendingIntent(context, medication, ReminderReceiver.ACTION_DUE, TYPE_DUE));
        alarmManager.cancel(pendingIntent(context, medication, ReminderReceiver.ACTION_MISSED, TYPE_MISSED));
    }

    private static PendingIntent pendingIntent(Context context, Medication medication,
                                               String action, int type) {
        Intent intent = new Intent(context, ReminderReceiver.class);
        intent.setAction(action);
        intent.putExtra(ReminderReceiver.EXTRA_ID, medication.getId());
        int requestCode = (int) (medication.getId() * 10) + type;
        return PendingIntent.getBroadcast(context, requestCode, intent,
                PendingIntent.FLAG_UPDATE_CURRENT);
    }
}
