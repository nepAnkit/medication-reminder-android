package mavencare.com.medication_reminder_android;

import java.util.Calendar;

public class Medication {
    public static final long WINDOW_MILLIS = 5 * 60 * 1000L;

    public enum Status { UPCOMING, READY, TAKEN, MISSED }

    private long id;
    private String name;
    private String dosage;
    private int hour;
    private int minute;
    private boolean taken;

    public Medication(long id, String name, String dosage, int hour, int minute) {
        this.id = id;
        this.name = name;
        this.dosage = dosage;
        this.hour = hour;
        this.minute = minute;
        this.taken = false;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDosage() {
        return dosage;
    }

    public void setDosage(String dosage) {
        this.dosage = dosage;
    }

    public int getHour() {
        return hour;
    }

    public void setHour(int hour) {
        this.hour = hour;
    }

    public int getMinute() {
        return minute;
    }

    public void setMinute(int minute) {
        this.minute = minute;
    }

    public boolean isTaken() {
        return taken;
    }

    public void setTaken(boolean taken) {
        this.taken = taken;
    }

    public Calendar getTimeCalendar() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, hour);
        cal.set(Calendar.MINUTE, minute);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal;
    }

    public long getTimeMillis() {
        return getTimeCalendar().getTimeInMillis();
    }

    public String getTimeLabel() {
        return String.format("%02d:%02d", hour, minute);
    }

    public Status getStatus() {
        if (taken) {
            return Status.TAKEN;
        }
        long now = System.currentTimeMillis();
        long time = getTimeMillis();
        if (now > time + WINDOW_MILLIS) {
            return Status.MISSED;
        }
        if (now >= time - WINDOW_MILLIS) {
            return Status.READY;
        }
        return Status.UPCOMING;
    }
}
