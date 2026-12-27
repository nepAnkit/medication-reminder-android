package mavencare.com.medication_reminder_android;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.TextView;

import java.util.List;

public class MedicationAdapter extends BaseAdapter {

    public interface OnTakenClickListener {
        void onTakenClick(Medication medication);
    }

    private final Context context;
    private final List<Medication> medications;
    private final OnTakenClickListener listener;

    public MedicationAdapter(Context context, List<Medication> medications,
                             OnTakenClickListener listener) {
        this.context = context;
        this.medications = medications;
        this.listener = listener;
    }

    @Override
    public int getCount() {
        return medications.size();
    }

    @Override
    public Medication getItem(int position) {
        return medications.get(position);
    }

    @Override
    public long getItemId(int position) {
        return medications.get(position).getId();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_medication, parent, false);
            holder = new ViewHolder(convertView);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        final Medication medication = getItem(position);
        Medication.Status status = medication.getStatus();

        holder.timeView.setText(medication.getTimeLabel());
        holder.nameView.setText(context.getString(R.string.medication_name_dosage,
                medication.getName(), medication.getDosage()));
        holder.statusView.setText(statusLabel(status));
        holder.itemView.setBackgroundColor(backgroundColor(status));

        boolean canTake = status == Medication.Status.READY;
        holder.takenButton.setEnabled(canTake);
        holder.takenButton.setText(status == Medication.Status.TAKEN
                ? R.string.medication_taken : R.string.medication_mark_taken);
        holder.takenButton.setOnClickListener(canTake ? new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                listener.onTakenClick(medication);
            }
        } : null);

        return convertView;
    }

    private String statusLabel(Medication.Status status) {
        switch (status) {
            case READY:
                return context.getString(R.string.status_ready);
            case TAKEN:
                return context.getString(R.string.status_taken);
            case MISSED:
                return context.getString(R.string.status_missed);
            default:
                return context.getString(R.string.status_upcoming);
        }
    }

    private int backgroundColor(Medication.Status status) {
        switch (status) {
            case READY:
                return context.getResources().getColor(R.color.status_ready);
            case TAKEN:
                return context.getResources().getColor(R.color.status_taken);
            case MISSED:
                return context.getResources().getColor(R.color.status_missed);
            default:
                return context.getResources().getColor(R.color.status_upcoming);
        }
    }

    private static class ViewHolder {
        final View itemView;
        final TextView timeView;
        final TextView nameView;
        final TextView statusView;
        final Button takenButton;

        ViewHolder(View view) {
            itemView = view;
            timeView = (TextView) view.findViewById(R.id.medication_time);
            nameView = (TextView) view.findViewById(R.id.medication_name);
            statusView = (TextView) view.findViewById(R.id.medication_status);
            takenButton = (Button) view.findViewById(R.id.medication_taken_button);
        }
    }
}
