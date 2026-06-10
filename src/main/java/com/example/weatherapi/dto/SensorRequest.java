package com.example.weatherapi.dto;

import jakarta.validation.constraints.NotBlank;

public record SensorRequest(@NotBlank String id, String country, String city) { }
