package mavencare.com.medication_reminder_android

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        val id = intent.getLongExtra(EXTRA_ID, -1L)
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val medication = MedicationRepository(context).find(id)
                if (medication != null && !medication.taken) {
                    when (intent.action) {
                        ACTION_DUE -> NotificationHelper.showDue(context, medication)
                        ACTION_MISSED -> NotificationHelper.showMissed(context, medication)
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val ACTION_DUE = "mavencare.com.medication_reminder_android.action.DUE"
        const val ACTION_MISSED = "mavencare.com.medication_reminder_android.action.MISSED"
        const val EXTRA_ID = "mavencare.com.medication_reminder_android.extra.ID"
    }
}
