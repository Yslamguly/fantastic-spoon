package com.example.weatherapi.controller;

import com.example.weatherapi.dto.SensorRequest;
import com.example.weatherapi.dto.SensorResponse;
import com.example.weatherapi.model.Sensor;
import com.example.weatherapi.service.SensorService;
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
@RequestMapping("/v1/api/sensors")
@RequiredArgsConstructor
public class SensorController {
    private final SensorService sensorService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SensorResponse register(@Valid @RequestBody SensorRequest request) {
        Sensor newSensor = sensorService.save(new Sensor(request.id(), request.country(), request.city()));
        return SensorResponse.from(newSensor);
    }

    @GetMapping
    public List<SensorResponse> getAll() {
        return sensorService.getAll().stream()
                .map(SensorResponse::from)
                .toList();
    }

    @GetMapping("/{id}")
    public SensorResponse getById(@PathVariable String id) {
        return SensorResponse.from(sensorService.getById(id));
    }
}
