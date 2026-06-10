package com.example.weatherapi.controller;

import com.example.weatherapi.dto.MetricQueryResponse;
import com.example.weatherapi.dto.SensorMetricRequest;
import com.example.weatherapi.dto.SensorMetricResponse;
import com.example.weatherapi.service.SensorMetricService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.time.Instant;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Metrics", description = "Ingest sensor readings and query their averages")
public class SensorMetricController {
    private final SensorMetricService sensorMetricService;

    @PostMapping("/sensors/{sensorId}/metrics")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Ingest a reading",
            description = "Records a reading for a registered sensor. At least one metric value is "
                    + "required; timestamp defaults to now. Returns 404 if the sensor is unknown.")
    public SensorMetricResponse ingest(@PathVariable String sensorId,
                                       @Valid @RequestBody SensorMetricRequest request) {
        return SensorMetricResponse.from(sensorMetricService.ingest(sensorId, request));
    }

    @GetMapping("/metrics")
    @Operation(summary = "Query average metrics per sensor",
            description = "Averages the requested metrics per sensor over a time window. "
                    + "The window must be between 1 day and 1 month; unknown metric names are ignored.")
    public MetricQueryResponse query(
            @Parameter(description = "Sensor ids to include")
            @RequestParam(required = false) List<String> sensorIds,
            @Parameter(description = "Metrics to average: temperature, humidity, windSpeed "
                    + "(case-insensitive).")
            @RequestParam(required = false) List<String> metrics,
            @Parameter(description = "Start of the window (ISO-8601)")
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @Parameter(description = "End of the window (ISO-8601).")
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to) {
        return sensorMetricService.query(sensorIds, metrics, from, to);
    }
}
