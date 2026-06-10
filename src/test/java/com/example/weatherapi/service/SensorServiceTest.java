package com.example.weatherapi.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.weatherapi.exception.ConflictException;
import com.example.weatherapi.exception.NotFoundException;
import com.example.weatherapi.model.Sensor;
import com.example.weatherapi.repository.SensorRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SensorServiceTest {

    private static final String SENSOR_1 = "sensor-1";
    private static final String SENSOR_2 = "sensor-2";

    @Mock
    private SensorRepository sensorRepository;

    @InjectMocks
    private SensorService sensorService;

    @Test
    void shouldSaveSensor() {
        Sensor sensor = new Sensor(SENSOR_1, "Hungary", "Budapest");
        when(sensorRepository.existsById(SENSOR_1)).thenReturn(false);
        when(sensorRepository.save(sensor)).thenReturn(sensor);

        Sensor result = sensorService.save(sensor);

        assertThat(result).isEqualTo(sensor);
        verify(sensorRepository).save(sensor);
    }

    @Test
    void shouldThrowConflictExceptionWhenSensorExists() {
        Sensor sensor = new Sensor(SENSOR_1, "Hungary", "Budapest");
        when(sensorRepository.existsById(SENSOR_1)).thenReturn(true);

        assertThatThrownBy(() -> sensorService.save(sensor))
                .isInstanceOf(ConflictException.class);

        verify(sensorRepository, never()).save(any());
    }

    @Test
    void shouldReturnSensorById() {
        Sensor sensor = new Sensor(SENSOR_1, "Hungary", "Budapest");
        when(sensorRepository.findById(SENSOR_1)).thenReturn(Optional.of(sensor));

        assertThat(sensorService.getById(SENSOR_1)).isEqualTo(sensor);
    }

    @Test
    void shouldThrowNotFoundExceptionWhenMissing() {
        when(sensorRepository.findById(SENSOR_2)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> sensorService.getById(SENSOR_2))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void shouldReturnAllSensors() {
        List<Sensor> sensors = List.of(
                new Sensor(SENSOR_1, "Hungary", "Budapest"),
                new Sensor(SENSOR_2, "Ireland", "Galway"));
        when(sensorRepository.findAll()).thenReturn(sensors);

        assertThat(sensorService.getAll()).containsExactlyElementsOf(sensors);
    }
}
