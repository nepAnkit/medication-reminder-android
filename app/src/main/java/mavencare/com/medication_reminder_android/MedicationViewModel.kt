package mavencare.com.medication_reminder_android

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MedicationUi(
    val medication: Medication,
    val status: Medication.Status
)

class MedicationViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = MedicationRepository(application)
    private val context: Context get() = getApplication()

    private val ticker = flow {
        while (true) {
            emit(System.currentTimeMillis())
            delay(REFRESH_INTERVAL_MILLIS)
        }
    }

    init {
        viewModelScope.launch {
            repository.medications.first().forEach { medication ->
                AlarmScheduler.schedule(context, medication)
            }
        }
    }

    val uiState: StateFlow<List<MedicationUi>> = combine(
        repository.medications,
        ticker
    ) { medications, now ->
        medications
            .map { medication -> MedicationUi(medication, medication.statusAt(now)) }
            .sortedBy { item -> item.medication.hour * 60 + item.medication.minute }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    fun addMedication(name: String, dosage: String, hour: Int, minute: Int) {
        viewModelScope.launch {
            val medication = Medication(
                id = System.currentTimeMillis(),
                name = name,
                dosage = dosage,
                hour = hour,
                minute = minute
            )
            repository.add(medication)
            AlarmScheduler.schedule(context, medication)
        }
    }

    fun markTaken(medication: Medication) {
        viewModelScope.launch {
            repository.setTaken(medication.id, taken = true)
            AlarmScheduler.cancel(context, medication)
        }
    }

    companion object {
        private const val REFRESH_INTERVAL_MILLIS = 30_000L
    }
}
