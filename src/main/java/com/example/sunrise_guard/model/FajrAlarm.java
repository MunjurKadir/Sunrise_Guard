package com.example.sunrise_guard.model;

import java.time.LocalTime;

public class FajrAlarm extends Alarm {
    private Location location;
    private LocalTime sunriseTime;
    private int leadMinutesBeforeSunrise; // 40, 45, or 50

    public FajrAlarm(String label, boolean enabled, int snoozeMinutes,
                     Location location, LocalTime sunriseTime, int leadMinutesBeforeSunrise) {
        super(label, enabled, snoozeMinutes);
        this.location = location;
        this.sunriseTime = sunriseTime;
        setLeadMinutesBeforeSunrise(leadMinutesBeforeSunrise);
    }

    public Location getLocation() {
        return location;
    }

    public void setLocation(Location location) {
        this.location = location;
    }

    public LocalTime getSunriseTime() {
        return sunriseTime;
    }

    public void setSunriseTime(LocalTime sunriseTime) {
        this.sunriseTime = sunriseTime;
    }

    public int getLeadMinutesBeforeSunrise() {
        return leadMinutesBeforeSunrise;
    }

    public void setLeadMinutesBeforeSunrise(int leadMinutesBeforeSunrise) {
        if (leadMinutesBeforeSunrise == 40 || leadMinutesBeforeSunrise == 45 || leadMinutesBeforeSunrise == 50) {
            this.leadMinutesBeforeSunrise = leadMinutesBeforeSunrise;
        } else {
            this.leadMinutesBeforeSunrise = 45; // default 45 minutes
        }
    }

    @Override
    public LocalTime getScheduledTime() {
        return sunriseTime.minusMinutes(leadMinutesBeforeSunrise);
    }

    @Override
    public String getAlarmCategory() {
        return "Fajr Auto";
    }
}
