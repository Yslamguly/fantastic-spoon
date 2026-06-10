package com.example.weatherapi.dto;

import com.example.weatherapi.model.Sensor;

public record SensorResponse(String id, String country, String city) {
    public static SensorResponse from(Sensor sensor) {
        return new SensorResponse(sensor.getId(), sensor.getCountry(), sensor.getCity());
    }
}
