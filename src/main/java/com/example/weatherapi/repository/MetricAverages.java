package com.example.weatherapi.repository;

public interface MetricAverages {
    String getSensorId();

    Double getTemperature();

    Double getHumidity();

    Double getWindSpeed();
}
