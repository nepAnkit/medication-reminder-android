package mavencare.com.medication_reminder_android;

import android.os.Bundle;
import android.support.v7.app.AppCompatActivity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TimePicker;
import android.widget.Toast;

import butterknife.Bind;
import butterknife.ButterKnife;

public class AddMedicationActivity extends AppCompatActivity {

    @Bind(R.id.medication_name_input)
    EditText nameInput;
    @Bind(R.id.medication_dosage_input)
    EditText dosageInput;
    @Bind(R.id.medication_time_picker)
    TimePicker timePicker;
    @Bind(R.id.save_medication_button)
    Button saveButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_medication);
        ButterKnife.bind(this);

        saveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveMedication();
            }
        });
    }

    private void saveMedication() {
        String name = nameInput.getText().toString().trim();
        String dosage = dosageInput.getText().toString().trim();
        if (name.isEmpty()) {
            nameInput.setError(getString(R.string.error_name_required));
            return;
        }
        MedicationStore store = new MedicationStore(this);
        int hour = timePicker.getCurrentHour();
        int minute = timePicker.getCurrentMinute();
        Medication medication = new Medication(store.nextId(), name, dosage, hour, minute);
        store.add(medication);
        AlarmScheduler.schedule(this, medication);
        Toast.makeText(this, R.string.medication_saved, Toast.LENGTH_SHORT).show();
        finish();
    }
}
