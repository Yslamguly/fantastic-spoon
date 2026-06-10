package com.example.weatherapi.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.weatherapi.model.Sensor;
import com.example.weatherapi.model.SensorMetric;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

@DataJpaTest
class SensorMetricRepositoryTest {

    @Autowired
    private SensorRepository sensorRepository;

    @Autowired
    private SensorMetricRepository metricRepository;

    private final Instant now = Instant.now();

    @BeforeEach
    void seed() {
        Sensor s1 = sensorRepository.save(new Sensor("s1", "Hungary", "Budapest"));
        Sensor s2 = sensorRepository.save(new Sensor("s2", "Ireland", "Galway"));

        metricRepository.save(reading(s1, 10.0, 50.0, now));
        metricRepository.save(reading(s1, 20.0, 70.0, now.minus(1, ChronoUnit.HOURS)));
        metricRepository.save(reading(s2, 30.0, 90.0, now));
    }

    @Test
    void averagesAreGroupedPerSensorWhenFilterIsNull() {
        List<MetricAverages> rows = metricRepository.findAverages(
                now.minus(1, ChronoUnit.DAYS), now.plusSeconds(1), null);

        assertThat(rows).hasSize(2);

        MetricAverages s1 = rows.getFirst(); // ordered by sensor id
        assertThat(s1.getSensorId()).isEqualTo("s1");
        assertThat(s1.getTemperature()).isEqualTo(15.0);
        assertThat(s1.getHumidity()).isEqualTo(60.0);

        MetricAverages s2 = rows.get(1);
        assertThat(s2.getSensorId()).isEqualTo("s2");
        assertThat(s2.getTemperature()).isEqualTo(30.0);
    }

    @Test
    void averagesAreScopedToTheRequestedSensors() {
        List<MetricAverages> rows = metricRepository.findAverages(
                now.minus(1, ChronoUnit.DAYS), now.plusSeconds(1), List.of("s1"));

        assertThat(rows).hasSize(1);
        assertThat(rows.getFirst().getSensorId()).isEqualTo("s1");
        assertThat(rows.getFirst().getTemperature()).isEqualTo(15.0);
    }

    @Test
    void returnsNoRowsWhenNothingMatchesTheWindow() {
        List<MetricAverages> rows = metricRepository.findAverages(
                now.minus(10, ChronoUnit.DAYS), now.minus(9, ChronoUnit.DAYS), null);

        assertThat(rows).isEmpty();
    }

    private SensorMetric reading(Sensor sensor, double temp, double humidity, Instant timestamp) {
        return SensorMetric.builder()
                .sensor(sensor)
                .temperature(temp)
                .humidity(humidity)
                .timestamp(timestamp)
                .build();
    }
}
