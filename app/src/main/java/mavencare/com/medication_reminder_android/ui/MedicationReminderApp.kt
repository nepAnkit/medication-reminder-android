package mavencare.com.medication_reminder_android.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import mavencare.com.medication_reminder_android.Medication
import mavencare.com.medication_reminder_android.MedicationUi

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicationReminderApp(
    medications: List<MedicationUi>,
    canScheduleExactAlarms: Boolean,
    onOpenExactAlarmSettings: () -> Unit,
    onAddMedication: (String, String, Int, Int) -> Unit,
    onMarkTaken: (Medication) -> Unit
) {
    var showAddDialog by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Medication Reminder") })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Text("Add")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            if (!canScheduleExactAlarms) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Exact alarms are off. Reminders may be delayed.",
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = onOpenExactAlarmSettings) {
                            Text("Open settings")
                        }
                    }
                }
            }

            if (medications.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No medications for today. Tap Add to get started.")
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(medications, key = { item -> item.medication.id }) { item ->
                        MedicationCard(
                            item = item,
                            onMarkTaken = onMarkTaken
                        )
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddMedicationDialog(
            onDismiss = { showAddDialog = false },
            onSave = { name, dosage, hour, minute ->
                onAddMedication(name, dosage, hour, minute)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun MedicationCard(
    item: MedicationUi,
    onMarkTaken: (Medication) -> Unit
) {
    val medication = item.medication
    val statusColor = when (item.status) {
        Medication.Status.UPCOMING -> Color(0xFF757575)
        Medication.Status.READY -> Color(0xFF2E7D32)
        Medication.Status.TAKEN -> Color(0xFF1565C0)
        Medication.Status.MISSED -> Color(0xFFC62828)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = statusColor.copy(alpha = 0.12f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = String.format("%02d:%02d", medication.hour, medication.minute),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (medication.dosage.isBlank()) {
                        medication.name
                    } else {
                        "${medication.name} (${medication.dosage})"
                    },
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    text = statusLabel(item.status),
                    color = statusColor,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            Button(
                onClick = { onMarkTaken(medication) },
                enabled = item.status == Medication.Status.READY
            ) {
                Text(if (item.status == Medication.Status.TAKEN) "Taken ✓" else "Taken")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddMedicationDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, Int, Int) -> Unit
) {
    var name by rememberSaveable { mutableStateOf("") }
    var dosage by rememberSaveable { mutableStateOf("") }
    val timePickerState = rememberTimePickerState()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add medication") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Medication name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = dosage,
                    onValueChange = { dosage = it },
                    label = { Text("Dosage (e.g. 500mg)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                TimePicker(
                    state = timePickerState,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onSave(
                        name.trim(),
                        dosage.trim(),
                        timePickerState.hour,
                        timePickerState.minute
                    )
                },
                enabled = name.isNotBlank()
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

private fun statusLabel(status: Medication.Status): String = when (status) {
    Medication.Status.UPCOMING -> "Upcoming"
    Medication.Status.READY -> "Due now"
    Medication.Status.TAKEN -> "Taken"
    Medication.Status.MISSED -> "Missed"
}
