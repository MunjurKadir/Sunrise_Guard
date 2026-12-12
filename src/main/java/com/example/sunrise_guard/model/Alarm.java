package com.example.sunrise_guard.model;

import java.time.LocalTime;

public abstract class Alarm {
    private String label;
    private boolean enabled;
    private int snoozeMinutes;

    public Alarm(String label, boolean enabled, int snoozeMinutes) {
        this.label = label;
        this.enabled = enabled;
        this.snoozeMinutes = Math.max(1, snoozeMinutes);
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public int getSnoozeMinutes() {
        return snoozeMinutes;
    }

    public void setSnoozeMinutes(int snoozeMinutes) {
        if (snoozeMinutes > 0) {
            this.snoozeMinutes = snoozeMinutes;
        }
    }

    public abstract LocalTime getScheduledTime();

    public abstract String getAlarmCategory();

    public String getSummary() {
        String status = enabled ? "ON" : "OFF";
        return "[" + getAlarmCategory() + "] " + label + " - " + getScheduledTime() + " (" + status + ")";
    }
}
