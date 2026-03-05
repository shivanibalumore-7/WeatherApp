package com.example.weather;   // <-- apna package name check kar lena

import java.util.List;

public class WeatherResponse {

    public String name;        // City name
    public Main main;          // Temperature & humidity
    public Wind wind;          // Wind speed
    public List<Weather> weather;  // Weather condition list

    // 🌡 Temperature & Humidity
    public class Main {
        public double temp;
        public int humidity;
    }

    // 🌬 Wind
    public class Wind {
        public double speed;
    }

    // 🌤 Weather Description & Icon
    public class Weather {
        public String description;
        public String icon;
    }
}