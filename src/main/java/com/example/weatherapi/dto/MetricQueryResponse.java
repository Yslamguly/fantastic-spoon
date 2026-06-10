package com.example.weatherapi.dto;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public record MetricQueryResponse(Instant from, Instant to, List<SensorAverages> results) {

    public record SensorAverages(String sensorId, Map<String, Double> averages) { }
}
