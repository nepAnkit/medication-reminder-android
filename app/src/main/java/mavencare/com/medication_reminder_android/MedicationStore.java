package mavencare.com.medication_reminder_android;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class MedicationStore {
    private static final String PREFS_NAME = "medication_store";
    private static final String KEY_MEDICATIONS = "medications";

    private final SharedPreferences prefs;

    public MedicationStore(Context context) {
        this.prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public List<Medication> load() {
        List<Medication> result = new ArrayList<>();
        String json = prefs.getString(KEY_MEDICATIONS, "[]");
        try {
            JSONArray array = new JSONArray(json);
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);
                Medication medication = new Medication(
                        obj.getLong("id"),
                        obj.getString("name"),
                        obj.getString("dosage"),
                        obj.getInt("hour"),
                        obj.getInt("minute"));
                medication.setTaken(obj.getBoolean("taken"));
                result.add(medication);
            }
        } catch (JSONException ignored) {
        }
        return result;
    }

    public void save(List<Medication> medications) {
        JSONArray array = new JSONArray();
        for (Medication medication : medications) {
            JSONObject obj = new JSONObject();
            try {
                obj.put("id", medication.getId());
                obj.put("name", medication.getName());
                obj.put("dosage", medication.getDosage());
                obj.put("hour", medication.getHour());
                obj.put("minute", medication.getMinute());
                obj.put("taken", medication.isTaken());
                array.put(obj);
            } catch (JSONException ignored) {
            }
        }
        prefs.edit().putString(KEY_MEDICATIONS, array.toString()).apply();
    }

    public void add(Medication medication) {
        List<Medication> medications = load();
        medications.add(medication);
        save(medications);
    }

    public Medication find(long id) {
        for (Medication medication : load()) {
            if (medication.getId() == id) {
                return medication;
            }
        }
        return null;
    }

    public long nextId() {
        long max = 0;
        for (Medication medication : load()) {
            max = Math.max(max, medication.getId());
        }
        return max + 1;
    }
}
