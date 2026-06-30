package com.example.weatherapp;

public class ForecastModel {
    private final String date;
    private final String temp;
    private final String description;

    public ForecastModel(String date, String temp, String description) {
        this.date = date;
        this.temp = temp;
        this.description = description;
    }

    public String getDate() { return date; }
    public String getTemp() { return temp; }
    public String getDescription() { return description; }
}