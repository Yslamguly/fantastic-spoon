package com.example.weatherapi.controller;

import com.example.weatherapi.dto.SensorRequest;
import com.example.weatherapi.dto.SensorResponse;
import com.example.weatherapi.model.Sensor;
import com.example.weatherapi.service.SensorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/sensors")
@RequiredArgsConstructor
@Tag(name = "Sensors", description = "Register and look up weather sensors")
public class SensorController {
    private final SensorService sensorService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Register a sensor",
            description = "Registers a sensor by id, optionally with country and city. "
                    + "Returns 409 if the id already exists.")
    public SensorResponse register(@Valid @RequestBody SensorRequest request) {
        Sensor newSensor = sensorService.save(new Sensor(request.id(), request.country(), request.city()));
        return SensorResponse.from(newSensor);
    }

    @GetMapping
    @Operation(summary = "List all sensors")
    public List<SensorResponse> getAll() {
        return sensorService.getAll().stream()
                .map(SensorResponse::from)
                .toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a sensor by id", description = "Returns 404 if the sensor is not found.")
    public SensorResponse getById(@PathVariable String id) {
        return SensorResponse.from(sensorService.getById(id));
    }
}
