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
class SensorControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldRegisterASensorAndListsIt() throws Exception {
        registerSensor("{\"id\":\"s1\",\"country\":\"Hungary\",\"city\":\"Budapest\"}");

        mockMvc.perform(get("/api/v1/sensors"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value("s1"))
                .andExpect(jsonPath("$[0].city").value("Budapest"));
    }

    @Test
    void shouldFetchASingleSensorById() throws Exception {
        registerSensor("{\"id\":\"s1\",\"country\":\"Hungary\",\"city\":\"Budapest\"}");

        mockMvc.perform(get("/api/v1/sensors/s1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.country").value("Hungary"));
    }

    @Test
    void shouldReject404ForAnUnknownSensor() throws Exception {
        mockMvc.perform(get("/api/v1/sensors/nope"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldRejectADuplicateSensorWith409() throws Exception {
        registerSensor("{\"id\":\"s1\"}");

        mockMvc.perform(post("/api/v1/sensors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":\"s1\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void shouldRejectASensorWithoutAnIdWith400() throws Exception {
        mockMvc.perform(post("/api/v1/sensors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"country\":\"Hungary\"}"))
                .andExpect(status().isBadRequest());
    }

    private void registerSensor(String json) throws Exception {
        mockMvc.perform(post("/api/v1/sensors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated());
    }
}
