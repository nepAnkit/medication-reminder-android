package mavencare.com.medication_reminder_android

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.medicationDataStore by preferencesDataStore(name = "medication_preferences")
private val keyMedications = stringPreferencesKey("medications_json")
private val json = Json { ignoreUnknownKeys = true }

class MedicationRepository(context: Context) {
    private val dataStore = context.applicationContext.medicationDataStore

    val medications: Flow<List<Medication>> = dataStore.data.map { preferences ->
        val value = preferences[keyMedications] ?: "[]"
        json.decodeFromString<List<Medication>>(value)
    }

    suspend fun add(medication: Medication) {
        update { current -> current + medication }
    }

    suspend fun setTaken(id: Long, taken: Boolean) {
        update { current ->
            current.map { medication ->
                if (medication.id == id) medication.copy(taken = taken) else medication
            }
        }
    }

    suspend fun find(id: Long): Medication? =
        medications.first().firstOrNull { medication -> medication.id == id }

    private suspend fun update(transform: (List<Medication>) -> List<Medication>) {
        val current = medications.first()
        dataStore.edit { preferences ->
            preferences[keyMedications] = json.encodeToString(transform(current))
        }
    }
}
