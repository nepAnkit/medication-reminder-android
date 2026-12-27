package mavencare.com.medication_reminder_android;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.support.v7.app.AppCompatActivity;
import android.view.View;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import butterknife.Bind;
import butterknife.ButterKnife;

public class MainActivity extends AppCompatActivity implements MedicationAdapter.OnTakenClickListener {
    private static final long REFRESH_INTERVAL_MILLIS = 30 * 1000L;

    @Bind(R.id.medication_list)
    ListView listView;
    @Bind(R.id.empty_view)
    TextView emptyView;
    @Bind(R.id.add_medication_button)
    Button addButton;

    private final Handler handler = new Handler();
    private MedicationStore store;
    private List<Medication> medications;
    private MedicationAdapter adapter;

    private final Runnable refreshRunnable = new Runnable() {
        @Override
        public void run() {
            if (adapter != null) {
                adapter.notifyDataSetChanged();
            }
            handler.postDelayed(this, REFRESH_INTERVAL_MILLIS);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        ButterKnife.bind(this);

        store = new MedicationStore(this);
        addButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, AddMedicationActivity.class));
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        reloadMedications();
        handler.postDelayed(refreshRunnable, REFRESH_INTERVAL_MILLIS);
    }

    @Override
    protected void onPause() {
        handler.removeCallbacks(refreshRunnable);
        super.onPause();
    }

    @Override
    public void onTakenClick(Medication medication) {
        medication.setTaken(true);
        store.save(medications);
        AlarmScheduler.cancel(this, medication);
        adapter.notifyDataSetChanged();
    }

    private void reloadMedications() {
        medications = store.load();
        Collections.sort(medications, new Comparator<Medication>() {
            @Override
            public int compare(Medication left, Medication right) {
                return Long.compare(left.getTimeMillis(), right.getTimeMillis());
            }
        });
        adapter = new MedicationAdapter(this, medications, this);
        listView.setAdapter(adapter);
        listView.setEmptyView(emptyView);
        AlarmScheduler.scheduleAll(this, medications);
    }
}
