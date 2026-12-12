package com.example.sunrise_guard.service;

import com.example.sunrise_guard.model.Alarm;
import com.example.sunrise_guard.model.CustomAlarm;
import com.example.sunrise_guard.model.FajrAlarm;
import com.example.sunrise_guard.model.Location;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class AlarmService {
    public static final int MAX_CUSTOM_ALARMS = 5;

    private final ArrayList<Alarm> alarms = new ArrayList<>();
    private final SunriseService sunriseService;

    public AlarmService(SunriseService sunriseService) {
        this.sunriseService = sunriseService;
        initializeDefaultFajrAlarm();
    }

    private void initializeDefaultFajrAlarm() {
        Location defaultLocation = sunriseService.findLocation("Bangladesh", "Dhaka");
        LocalDate today = LocalDate.now(defaultLocation.getZoneId());
        LocalTime sunrise = sunriseService.calculateSunriseTime(defaultLocation, today);

        FajrAlarm fajrAlarm = new FajrAlarm(
                "Fajr Wake-Up",
                true,
                5,
                defaultLocation,
                sunrise,
                45
        );
        alarms.add(fajrAlarm);
    }

    public FajrAlarm getFajrAlarm() {
        for (Alarm alarm : alarms) {
            if (alarm instanceof FajrAlarm) {
                return (FajrAlarm) alarm;
            }
        }
        initializeDefaultFajrAlarm();
        return getFajrAlarm();
    }

    public void updateFajrSettings(Location location, int leadMinutesBeforeSunrise, boolean enabled) {
        FajrAlarm fajrAlarm = getFajrAlarm();
        LocalDate today = LocalDate.now(location.getZoneId());
        LocalTime sunrise = sunriseService.calculateSunriseTime(location, today);

        fajrAlarm.setLocation(location);
        fajrAlarm.setSunriseTime(sunrise);
        fajrAlarm.setLeadMinutesBeforeSunrise(leadMinutesBeforeSunrise);
        fajrAlarm.setEnabled(enabled);
    }

    public List<CustomAlarm> getCustomAlarms() {
        List<CustomAlarm> customList = new ArrayList<>();
        for (Alarm alarm : alarms) {
            if (alarm instanceof CustomAlarm) {
                customList.add((CustomAlarm) alarm);
            }
        }
        return customList;
    }

    public boolean addCustomAlarm(String label, LocalTime time, boolean enabled, int snoozeMinutes) {
        if (getCustomAlarms().size() >= MAX_CUSTOM_ALARMS) {
            return false;
        }
        String cleanLabel = (label == null || label.isBlank()) ? "Custom Alarm" : label.trim();
        alarms.add(new CustomAlarm(cleanLabel, time, enabled, snoozeMinutes));
        return true;
    }

    public boolean removeCustomAlarm(CustomAlarm target) {
        return alarms.remove(target);
    }

    public void snoozeAlarm(Alarm alarm) {
        if (alarm == null) {
            return;
        }
        LocalTime snoozedTime = LocalTime.now().plusMinutes(alarm.getSnoozeMinutes());
        if (alarm instanceof CustomAlarm customAlarm) {
            customAlarm.setCustomTime(snoozedTime);
            customAlarm.setEnabled(true);
        } else if (alarm instanceof FajrAlarm fajrAlarm) {
            // Shift sunrise reference forward so getScheduledTime() reflects snooze cleanly
            fajrAlarm.setSunriseTime(snoozedTime.plusMinutes(fajrAlarm.getLeadMinutesBeforeSunrise()));
            fajrAlarm.setEnabled(true);
        }
    }

    public ArrayList<Alarm> getAllAlarms() {
        return alarms;
    }
}
