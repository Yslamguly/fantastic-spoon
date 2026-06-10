package com.example.weatherapi.service;

import com.example.weatherapi.dto.MetricQueryResponse;
import com.example.weatherapi.dto.SensorMetricRequest;
import com.example.weatherapi.exception.BadRequestException;
import com.example.weatherapi.model.MetricType;
import com.example.weatherapi.model.Sensor;
import com.example.weatherapi.model.SensorMetric;
import com.example.weatherapi.repository.MetricAverages;
import com.example.weatherapi.repository.SensorMetricRepository;
import java.time.Duration;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SensorMetricService {

    private static final Duration DEFAULT_WINDOW = Duration.ofDays(1);
    private static final Duration MIN_RANGE = Duration.ofDays(1);
    private static final Duration MAX_RANGE = Duration.ofDays(31);

    private final SensorMetricRepository metricRepository;
    private final SensorService sensorService;

    public SensorMetric ingest(String sensorId, SensorMetricRequest request) {
        Sensor sensor = sensorService.getById(sensorId);

        if (request.temperature() == null && request.humidity() == null && request.windSpeed() == null) {
            throw new BadRequestException("At least one metric value must be provided");
        }

        Instant timestamp = request.timestamp() != null ? request.timestamp() : Instant.now();
        SensorMetric metric = SensorMetric.builder().sensor(sensor).temperature(request.temperature()).humidity(
                request.humidity()).windSpeed(request.windSpeed()).timestamp(timestamp).build();

        return metricRepository.save(metric);
    }

    public MetricQueryResponse query(List<String> sensorIds, List<String> metrics,
                                       Instant from, Instant to) {

        Instant resolvedTo = (to != null) ? to : Instant.now();
        Instant resolvedFrom = (from != null) ? from : resolvedTo.minus(DEFAULT_WINDOW);

        validateRange(resolvedFrom, resolvedTo);

        List<String> sensors = isEmpty(sensorIds) ? null : sensorIds;
        List<MetricType> requestedMetrics = isEmpty(metrics)
                ? List.of(MetricType.values())
                : metrics.stream().map(MetricType::fromFieldName).flatMap(Optional::stream).distinct().toList();

        List<MetricAverages> rows =
                metricRepository.findAverages(resolvedFrom, resolvedTo, sensors);

        List<MetricQueryResponse.SensorAverages> results = rows.stream()
                .map(row -> {
                    Map<String, Double> averages = new LinkedHashMap<>();
                    for (MetricType type : requestedMetrics) {
                        averages.put(type.getFieldName(), averageOf(type, row));
                    }
                    return new MetricQueryResponse.SensorAverages(row.getSensorId(), averages);
                })
                .toList();

        return new MetricQueryResponse(resolvedFrom, resolvedTo, results);
    }

    private Double averageOf(MetricType type, MetricAverages result) {
        return switch (type) {
            case TEMPERATURE -> result.getTemperature();
            case HUMIDITY -> result.getHumidity();
            case WIND_SPEED -> result.getWindSpeed();
        };
    }

    private void validateRange(Instant from, Instant to) {
        if (!from.isBefore(to)) {
            throw new BadRequestException("'from' must be before 'to'.");
        }
        Duration range = Duration.between(from, to);
        if (range.compareTo(MIN_RANGE) < 0) {
            throw new BadRequestException("Date range must be at least 1 day.");
        }
        if (range.compareTo(MAX_RANGE) > 0) {
            throw new BadRequestException("Date range must not exceed 1 month (31 days).");
        }
    }

    private boolean isEmpty(List<?> list) {
        return list == null || list.isEmpty();
    }
}

