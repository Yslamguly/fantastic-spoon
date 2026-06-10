package com.example.weatherapi.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class SensorMetricControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void ingestsReadingsAndReturnsPerSensorAverages() throws Exception {
        registerSensor("{\"id\":\"s1\"}");
        ingest("s1", "{\"temperature\":10,\"humidity\":50}");
        ingest("s1", "{\"temperature\":20,\"humidity\":70}");

        mockMvc.perform(get("/api/v1/metrics")
                        .param("sensorIds", "s1")
                        .param("metrics", "temperature,humidity"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.results[0].sensorId").value("s1"))
                .andExpect(jsonPath("$.results[0].averages.temperature").value(15.0))
                .andExpect(jsonPath("$.results[0].averages.humidity").value(60.0));
    }

    @Test
    void ignoresUnknownMetricNamesInAQuery() throws Exception {
        registerSensor("{\"id\":\"s1\"}");
        ingest("s1", "{\"temperature\":10}");

        mockMvc.perform(get("/api/v1/metrics")
                        .param("metrics", "temperature,pressure"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.results[0].averages.temperature").value(10.0))
                .andExpect(jsonPath("$.results[0].averages.pressure").doesNotExist());
    }

    @Test
    void rejectsADateRangeLongerThanAMonthWith400() throws Exception {
        mockMvc.perform(get("/api/v1/metrics")
                        .param("from", "2026-01-01T00:00:00Z")
                        .param("to", "2026-06-01T00:00:00Z"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void ingestingToAnUnknownSensorReturns404() throws Exception {
        mockMvc.perform(post("/api/v1/sensors/nope/metrics")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"temperature\":1}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void ingestingAReadingWithNoMetricsReturns400() throws Exception {
        registerSensor("{\"id\":\"s1\"}");

        mockMvc.perform(post("/api/v1/sensors/s1/metrics")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    private void registerSensor(String json) throws Exception {
        mockMvc.perform(post("/api/v1/sensors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated());
    }

    private void ingest(String sensorId, String json) throws Exception {
        mockMvc.perform(post("/api/v1/sensors/" + sensorId + "/metrics")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated());
    }
}
