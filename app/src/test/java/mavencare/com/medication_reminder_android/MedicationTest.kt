package mavencare.com.medication_reminder_android

import org.junit.Assert.assertEquals
import org.junit.Test

class MedicationTest {
    @Test
    fun statusFollowsFiveMinuteWindow() {
        val medication = Medication(1, "Aspirin", "500mg", 10, 30)
        val time = medication.timeMillis()

        assertEquals(
            Medication.Status.UPCOMING,
            medication.statusAt(time - Medication.WINDOW_MILLIS - 1)
        )
        assertEquals(
            Medication.Status.READY,
            medication.statusAt(time - Medication.WINDOW_MILLIS)
        )
        assertEquals(Medication.Status.READY, medication.statusAt(time))
        assertEquals(
            Medication.Status.MISSED,
            medication.statusAt(time + Medication.WINDOW_MILLIS)
        )
    }

    @Test
    fun takenMedicationStaysTaken() {
        val medication = Medication(
            id = 1,
            name = "Aspirin",
            dosage = "500mg",
            hour = 10,
            minute = 30,
            taken = true
        )

        assertEquals(Medication.Status.TAKEN, medication.statusAt())
    }
}
