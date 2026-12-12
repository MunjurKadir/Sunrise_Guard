package com.example.sunrise_guard.service;

import com.example.sunrise_guard.model.Location;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;

public class SunriseService {
    private final List<Location> availableLocations;

    public SunriseService() {
        this.availableLocations = new ArrayList<>();
        loadDefaultLocations();
    }

    private void loadDefaultLocations() {
        // Bangladesh (Asia/Dhaka) - All 8 Divisions
        availableLocations.add(new Location("Bangladesh", "Dhaka", ZoneId.of("Asia/Dhaka"), 23.8103, 90.4125));
        availableLocations.add(new Location("Bangladesh", "Sylhet", ZoneId.of("Asia/Dhaka"), 24.8949, 91.8687));
        availableLocations.add(new Location("Bangladesh", "Rangpur", ZoneId.of("Asia/Dhaka"), 25.7439, 89.2752));
        availableLocations.add(new Location("Bangladesh", "Rajshahi", ZoneId.of("Asia/Dhaka"), 24.3745, 88.6042));
        availableLocations.add(new Location("Bangladesh", "Mymensingh", ZoneId.of("Asia/Dhaka"), 24.7471, 90.4203));
        availableLocations.add(new Location("Bangladesh", "Barisal", ZoneId.of("Asia/Dhaka"), 22.7010, 90.3535));
        availableLocations.add(new Location("Bangladesh", "Chittagong", ZoneId.of("Asia/Dhaka"), 22.3569, 91.7832));
        availableLocations.add(new Location("Bangladesh", "Khulna", ZoneId.of("Asia/Dhaka"), 22.8456, 89.5403));

        // India (Asia/Kolkata) - Major Cities & Regions
        availableLocations.add(new Location("India", "Kolkata", ZoneId.of("Asia/Kolkata"), 22.5726, 88.3639));
        availableLocations.add(new Location("India", "New Delhi", ZoneId.of("Asia/Kolkata"), 28.6139, 77.2090));
        availableLocations.add(new Location("India", "Mumbai", ZoneId.of("Asia/Kolkata"), 19.0760, 72.8777));
        availableLocations.add(new Location("India", "Bengaluru", ZoneId.of("Asia/Kolkata"), 12.9716, 77.5946));
        availableLocations.add(new Location("India", "Chennai", ZoneId.of("Asia/Kolkata"), 13.0827, 80.2707));
        availableLocations.add(new Location("India", "Jaipur (Rajasthan)", ZoneId.of("Asia/Kolkata"), 26.9124, 75.7873));
        availableLocations.add(new Location("India", "Ahmedabad (Gujarat)", ZoneId.of("Asia/Kolkata"), 23.0225, 72.5714));
        availableLocations.add(new Location("India", "Amritsar (Punjab)", ZoneId.of("Asia/Kolkata"), 31.6340, 74.8723));
        availableLocations.add(new Location("India", "Hyderabad", ZoneId.of("Asia/Kolkata"), 17.3850, 78.4867));

        // Pakistan (Asia/Karachi) - Major Cities
        availableLocations.add(new Location("Pakistan", "Karachi", ZoneId.of("Asia/Karachi"), 24.8607, 67.0011));
        availableLocations.add(new Location("Pakistan", "Lahore", ZoneId.of("Asia/Karachi"), 31.5204, 74.3587));
        availableLocations.add(new Location("Pakistan", "Islamabad", ZoneId.of("Asia/Karachi"), 33.6844, 73.0479));
        availableLocations.add(new Location("Pakistan", "Hyderabad", ZoneId.of("Asia/Karachi"), 25.3960, 68.3578));
        availableLocations.add(new Location("Pakistan", "Peshawar", ZoneId.of("Asia/Karachi"), 34.0151, 71.5249));
        availableLocations.add(new Location("Pakistan", "Quetta", ZoneId.of("Asia/Karachi"), 30.1798, 66.9750));
        availableLocations.add(new Location("Pakistan", "Multan", ZoneId.of("Asia/Karachi"), 30.1575, 71.5249));
        availableLocations.add(new Location("Pakistan", "Faisalabad", ZoneId.of("Asia/Karachi"), 31.4504, 73.1350));
    }

    public List<String> getCountries() {
        List<String> countries = new ArrayList<>();
        for (Location loc : availableLocations) {
            if (!countries.contains(loc.getCountry())) {
                countries.add(loc.getCountry());
            }
        }
        return countries;
    }

    public List<Location> getCitiesByCountry(String country) {
        List<Location> cities = new ArrayList<>();
        for (Location loc : availableLocations) {
            if (loc.getCountry().equalsIgnoreCase(country)) {
                cities.add(loc);
            }
        }
        return cities;
    }

    public Location findLocation(String country, String city) {
        for (Location loc : availableLocations) {
            if (loc.getCountry().equalsIgnoreCase(country) && loc.getCity().equalsIgnoreCase(city)) {
                return loc;
            }
        }
        return availableLocations.get(0);
    }

    /**
     * Calculates sunrise time for a given city, date, and ZoneId using latitude/longitude
     * and seasonal day-of-year variation so northern/eastern vs southern/western cities differ realistically.
     */
    public LocalTime calculateSunriseTime(Location location, LocalDate date) {
        double latRad = Math.toRadians(location.getLatitude());
        int dayOfYear = date.getDayOfYear();
        int daysInYear = date.lengthOfYear();

        double gamma = (2.0 * Math.PI / daysInYear) * (dayOfYear - 1);

        double eqTime = 229.18 * (
                0.000075
                        + 0.001868 * Math.cos(gamma)
                        - 0.032077 * Math.sin(gamma)
                        - 0.014615 * Math.cos(2.0 * gamma)
                        - 0.040849 * Math.sin(2.0 * gamma)
        );

        double decl = 0.006918
                - 0.399912 * Math.cos(gamma)
                + 0.070257 * Math.sin(gamma)
                - 0.006758 * Math.cos(2.0 * gamma)
                + 0.000907 * Math.sin(2.0 * gamma)
                - 0.002697 * Math.cos(3.0 * gamma)
                + 0.001480 * Math.sin(3.0 * gamma);

        double zenithRad = Math.toRadians(90.833);
        double cosHourAngle = (Math.cos(zenithRad) / (Math.cos(latRad) * Math.cos(decl)))
                - (Math.tan(latRad) * Math.tan(decl));

        // Clamp for extreme high latitudes
        cosHourAngle = Math.max(-1.0, Math.min(1.0, cosHourAngle));
        double hourAngleDeg = Math.toDegrees(Math.acos(cosHourAngle));

        double solarNoonUtcMin = 720.0 - 4.0 * location.getLongitude() - eqTime;
        double sunriseUtcMin = solarNoonUtcMin - 4.0 * hourAngleDeg;

        ZoneId zoneId = location.getZoneId();
        int offsetMinutes = zoneId.getRules().getOffset(date.atStartOfDay(zoneId).toInstant()).getTotalSeconds() / 60;

        int localMinutes = (int) Math.round(sunriseUtcMin + offsetMinutes);
        int minutesInDay = 24 * 60;
        localMinutes = ((localMinutes % minutesInDay) + minutesInDay) % minutesInDay;

        int hour = localMinutes / 60;
        int minute = localMinutes % 60;
        return LocalTime.of(hour, minute);
    }

    public LocalTime calculateFajrAlarmTime(Location location, LocalDate date, int leadMinutesBeforeSunrise) {
        LocalTime sunrise = calculateSunriseTime(location, date);
        int validLead = (leadMinutesBeforeSunrise == 40 || leadMinutesBeforeSunrise == 45 || leadMinutesBeforeSunrise == 50)
                ? leadMinutesBeforeSunrise
                : 45;
        return sunrise.minusMinutes(validLead);
    }

    public String formatCountdownToNextOccurrence(LocalTime targetTime, ZoneId zoneId) {
        ZonedDateTime now = ZonedDateTime.now(zoneId);
        ZonedDateTime target = now.with(targetTime);
        if (!target.isAfter(now)) {
            target = target.plusDays(1);
        }
        Duration diff = Duration.between(now, target);
        long hours = diff.toHours();
        long minutes = diff.toMinutesPart();
        long seconds = diff.toSecondsPart();
        return String.format("%02d:%02d:%02d", hours, minutes, seconds);
    }
}
