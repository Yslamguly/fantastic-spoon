package com.example.weatherapi.controller;

import com.example.weatherapi.dto.MetricQueryResponse;
import com.example.weatherapi.dto.SensorMetricRequest;
import com.example.weatherapi.dto.SensorMetricResponse;
import com.example.weatherapi.service.SensorMetricService;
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
public class SensorMetricController {
    private final SensorMetricService sensorMetricService;

    @PostMapping("/sensors/{sensorId}/metrics")
    @ResponseStatus(HttpStatus.CREATED)
    public SensorMetricResponse ingest(@PathVariable String sensorId,
                                       @Valid @RequestBody SensorMetricRequest request) {
        return SensorMetricResponse.from(sensorMetricService.ingest(sensorId, request));
    }

    @GetMapping("/metrics")
    public MetricQueryResponse query(
            @RequestParam(required = false) List<String> sensorIds,
            @RequestParam(required = false) List<String> metrics,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to) {
        return sensorMetricService.query(sensorIds, metrics, from, to);
    }
}
