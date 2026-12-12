package com.example.sunrise_guard.model;

import java.time.LocalTime;

public class CustomAlarm extends Alarm {
    private LocalTime customTime;

    public CustomAlarm(String label, LocalTime customTime, boolean enabled, int snoozeMinutes) {
        super(label, enabled, snoozeMinutes);
        this.customTime = customTime;
    }

    public LocalTime getCustomTime() {
        return customTime;
    }

    public void setCustomTime(LocalTime customTime) {
        this.customTime = customTime;
    }

    @Override
    public LocalTime getScheduledTime() {
        return customTime;
    }

    @Override
    public String getAlarmCategory() {
        return "Custom";
    }
}
