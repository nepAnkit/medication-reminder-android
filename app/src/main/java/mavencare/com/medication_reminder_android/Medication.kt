package mavencare.com.medication_reminder_android

import kotlinx.serialization.Serializable
import java.util.Calendar

@Serializable
data class Medication(
    val id: Long,
    val name: String,
    val dosage: String,
    val hour: Int,
    val minute: Int,
    val taken: Boolean = false
) {
    enum class Status { UPCOMING, READY, TAKEN, MISSED }

    fun timeMillis(): Long {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, hour)
        calendar.set(Calendar.MINUTE, minute)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }

    fun statusAt(nowMillis: Long = System.currentTimeMillis()): Status {
        if (taken) return Status.TAKEN
        val time = timeMillis()
        return when {
            nowMillis >= time + WINDOW_MILLIS -> Status.MISSED
            nowMillis >= time - WINDOW_MILLIS -> Status.READY
            else -> Status.UPCOMING
        }
    }

    companion object {
        const val WINDOW_MILLIS: Long = 5 * 60 * 1000L
    }
}
