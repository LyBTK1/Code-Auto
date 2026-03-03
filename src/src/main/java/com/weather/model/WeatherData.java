package com.weather.model;

public class WeatherData {
    public String date;
    public String time;
    public String city;
    public String temperature;
    public String condition;

    public WeatherData(String date, String time, String city, String temperature, String condition) {
        this.date = date;
        this.time = time;
        this.city = city;
        this.temperature = temperature;
        this.condition = condition;
    }

    @Override
    public String toString() {
        return String.format("[%s %s] %s: %s, %s", date, time, city, temperature, condition);
    }
}