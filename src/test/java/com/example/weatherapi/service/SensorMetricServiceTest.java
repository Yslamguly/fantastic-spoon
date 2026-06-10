package com.example.weatherapi.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.when;

import com.example.weatherapi.dto.MetricQueryResponse;
import com.example.weatherapi.dto.SensorMetricRequest;
import com.example.weatherapi.exception.BadRequestException;
import com.example.weatherapi.model.Sensor;
import com.example.weatherapi.repository.MetricAverages;
import com.example.weatherapi.repository.SensorMetricRepository;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SensorMetricServiceTest {

    private static final String SENSOR_1 = "sensor-1";
    private static final String SENSOR_2 = "sensor-2";
    private static final String TEMPERATURE = "temperature";
    private static final String HUMIDITY = "humidity";
    private static final String WIND_SPEED = "windSpeed";

    @Mock
    private SensorMetricRepository metricRepository;

    @Mock
    private SensorService sensorService;

    @InjectMocks
    private SensorMetricService service;

    private final Instant now = Instant.now();

    @Test
    void shouldThrowExceptionWhenNoMetricValuesProvided() {
        when(sensorService.getById(SENSOR_1)).thenReturn(new Sensor(SENSOR_1, "Hungary", "Budapest"));

        assertThatThrownBy(() -> service.ingest(SENSOR_1, new SensorMetricRequest(null, null, null, null)))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void shouldReturnResultsWithOnlyRequestedCaseInsensitiveMetrics() {
        when(metricRepository.findAverages(any(), any(), isNull()))
                .thenReturn(List.of(
                        averages(SENSOR_1, 15.0, 60.0, 5.0),
                        averages(SENSOR_2, 30.0, 90.0, 2.0)));

        MetricQueryResponse response = service.query(null, List.of(TEMPERATURE),
                now.minus(7, ChronoUnit.DAYS), now);

        assertThat(response.results()).hasSize(2);
        assertThat(response.results().getFirst().sensorId()).isEqualTo(SENSOR_1);
        assertThat(response.results().getFirst().averages()).containsOnlyKeys(TEMPERATURE);
        assertThat(response.results().getFirst().averages().get(TEMPERATURE)).isEqualTo(15.0);
        assertThat(response.results().get(1).sensorId()).isEqualTo(SENSOR_2);
        assertThat(response.results().get(1).averages().get(TEMPERATURE)).isEqualTo(30.0);
    }

    @Test
    void shouldIgnoreUnknownMetricNames() {
        when(metricRepository.findAverages(any(), any(), isNull()))
                .thenReturn(List.of(averages(SENSOR_1, 15.0, 60.0, 5.0)));

        MetricQueryResponse response = service.query(null, List.of("pressure", TEMPERATURE),
                now.minus(7, ChronoUnit.DAYS), now);

        assertThat(response.results().getFirst().averages()).containsOnlyKeys(TEMPERATURE);
    }

    @Test
    void shouldRejectRangeLongerThanAMonth() {
        assertThatThrownBy(() -> service.query(null, null,
                now.minus(40, ChronoUnit.DAYS), now))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void shouldDefaultToTheMostRecentDayWhenNoRangeGiven() {
        when(metricRepository.findAverages(any(), any(), eq(List.of(SENSOR_1))))
                .thenReturn(List.of(averages(SENSOR_1, 20.0, 70.0, 3.0)));

        MetricQueryResponse response = service.query(List.of(SENSOR_1), null, null, null);

        assertThat(response.from()).isCloseTo(response.to().minus(1, ChronoUnit.DAYS),
                within(2));
        assertThat(response.results()).hasSize(1);
        assertThat(response.results().getFirst().averages())
                .containsKeys(TEMPERATURE, HUMIDITY, WIND_SPEED);
    }

    private static org.assertj.core.data.TemporalUnitOffset within(long seconds) {
        return new org.assertj.core.data.TemporalUnitWithinOffset(seconds, ChronoUnit.SECONDS);
    }

    private MetricAverages averages(String sensorId, Double temperature, Double humidity, Double windSpeed) {
        return new MetricAverages() {
            public String getSensorId() { return sensorId; }
            public Double getTemperature() { return temperature; }
            public Double getHumidity() { return humidity; }
            public Double getWindSpeed() { return windSpeed; }
        };
    }
}
