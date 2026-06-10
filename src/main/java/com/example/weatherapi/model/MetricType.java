package com.example.weatherapi.model;

import java.util.Optional;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum MetricType {
    TEMPERATURE("temperature"),
    HUMIDITY("humidity"),
    WIND_SPEED("windSpeed");

    private final String fieldName;

    public static Optional<MetricType> fromFieldName(String name) {
        for (MetricType type : values()) {
            if (type.fieldName.equalsIgnoreCase(name)) {
                return Optional.of(type);
            }
        }
        return Optional.empty();
    }
}
