package com.example.weatherapi.repository;

import com.example.weatherapi.model.SensorMetric;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface SensorMetricRepository extends JpaRepository<SensorMetric, UUID> {

    @Query("""
        SELECT m.sensor.id        AS sensorId,
               AVG(m.temperature) AS temperature,
               AVG(m.humidity)    AS humidity,
               AVG(m.windSpeed)   AS windSpeed
        FROM SensorMetric m
        WHERE m.timestamp BETWEEN :from AND :to
          AND (:sensorIds IS NULL OR m.sensor.id IN :sensorIds)
        GROUP BY m.sensor.id
        ORDER BY m.sensor.id
        """)
    List<MetricAverages> findAverages(@Param("from") Instant from,
                                      @Param("to") Instant to,
                                      @Param("sensorIds") List<String> sensorIds);
}
