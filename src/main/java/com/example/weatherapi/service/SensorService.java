package com.example.weatherapi.service;

import com.example.weatherapi.exception.ConflictException;
import com.example.weatherapi.exception.NotFoundException;
import com.example.weatherapi.model.Sensor;
import com.example.weatherapi.repository.SensorRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SensorService {
    private final SensorRepository sensorRepository;
    public Sensor save(Sensor sensor){
        if(sensorRepository.existsById(sensor.getId())){
            throw new ConflictException("Sensor with id " + sensor.getId() + " already exists");
        }
        return sensorRepository.save(sensor);
    }

    public Sensor getById(String id){
        return sensorRepository.findById(id).orElseThrow(() -> new NotFoundException("Sensor is not found"));
    }

    public List<Sensor> getAll(){
        return sensorRepository.findAll();
    }
}
