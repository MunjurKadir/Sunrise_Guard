package com.example.sunrise_guard.model;

import java.time.ZoneId;

public class Location {
    private String country;
    private String city;
    private ZoneId zoneId;
    private double latitude;
    private double longitude;

    public Location(String country, String city, ZoneId zoneId, double latitude, double longitude) {
        this.country = country;
        this.city = city;
        this.zoneId = zoneId;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public ZoneId getZoneId() {
        return zoneId;
    }

    public void setZoneId(ZoneId zoneId) {
        this.zoneId = zoneId;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    @Override
    public String toString() {
        return city + ", " + country + " (" + zoneId.getId() + ")";
    }
}
