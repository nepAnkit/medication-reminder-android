package mavencare.com.medication_reminder_android;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class ReminderReceiver extends BroadcastReceiver {
    public static final String ACTION_DUE = "mavencare.com.medication_reminder_android.action.DUE";
    public static final String ACTION_MISSED = "mavencare.com.medication_reminder_android.action.MISSED";
    public static final String EXTRA_ID = "mavencare.com.medication_reminder_android.extra.ID";

    @Override
    public void onReceive(Context context, Intent intent) {
        long id = intent.getLongExtra(EXTRA_ID, -1);
        Medication medication = new MedicationStore(context).find(id);
        if (medication == null || medication.isTaken()) {
            return;
        }
        if (ACTION_DUE.equals(intent.getAction())) {
            NotificationHelper.showDue(context, medication);
        } else if (ACTION_MISSED.equals(intent.getAction())) {
            NotificationHelper.showMissed(context, medication);
        }
    }
}
