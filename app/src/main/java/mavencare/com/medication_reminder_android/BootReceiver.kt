package mavencare.com.medication_reminder_android

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val medications = MedicationRepository(context).medications.first()
                medications.forEach { medication ->
                    AlarmScheduler.schedule(context, medication)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
