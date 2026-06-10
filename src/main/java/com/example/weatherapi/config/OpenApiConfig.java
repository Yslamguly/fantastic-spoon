package com.example.weatherapi.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI weatherApiOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("Weather Sensor API")
                .version("v1")
                .description("Register weather sensors, ingest metric readings "
                        + "(temperature, humidity, wind speed) and query per-sensor averages."));
    }
}
