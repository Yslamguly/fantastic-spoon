package com.example.weatherapi.dto;

import com.example.weatherapi.model.SensorMetric;
import java.time.Instant;
import java.util.UUID;

public record SensorMetricResponse(UUID id, String sensorId, Double temperature, Double humidity, Double windSpeed,
                                   Instant timestamp) {
    public static SensorMetricResponse from(SensorMetric metric) {
        return new SensorMetricResponse(
                metric.getId(),
                metric.getSensor().getId(),
                metric.getTemperature(),
                metric.getHumidity(),
                metric.getWindSpeed(),
                metric.getTimestamp());
    }
}
