package com.example.weatherapi.dto;

import java.time.Instant;

public record SensorMetricRequest(Double temperature, Double humidity, Double windSpeed, Instant timestamp) { }
