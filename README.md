# Weather Sensor API

A small REST service that registers weather sensors, ingests metric readings
(temperature, humidity, wind speed) and answers averaging queries over a time
window. Built as a proof of concept for the coding challenge.

## Tech stack

- Java 21
- Spring Boot 3.5 (Web, Data JPA, Validation)
- H2 (file-based, so data survives restarts)
- Maven

## Running

```bash
./mvnw spring-boot:run
```

The API starts on `http://localhost:8080`.

To build and run the jar instead:

```bash
./mvnw clean package
java -jar target/weather-api-0.0.1-SNAPSHOT.jar
```

Run the tests:

```bash
./mvnw test
```

The H2 console is available at `http://localhost:8080/h2-console`
(JDBC URL `jdbc:h2:file:./data/weatherdb`, user `sa`, no password).

## API documentation (Swagger / OpenAPI)

Interactive docs are generated automatically with springdoc-openapi:

- **Swagger UI:** http://localhost:8080/swagger-ui.html
- **OpenAPI JSON:** http://localhost:8080/v3/api-docs

You can try every endpoint directly from the Swagger UI.
