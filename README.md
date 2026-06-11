# Roman Numeral Service

A Spring Boot HTTP service that converts integers to Roman numerals. Covers all three extensions from the Adobe AEM Engineering assessment: expanded range 1–3999 (Extension 1), parallel range queries (Extension 2), and Docker with observability (Extension 3).

---

## How to Build and Run

### Prerequisites

- Java 17+
- Maven 3.6+
- Docker 20+ (optional)

### Run locally

```bash
mvn spring-boot:run
```

Service starts on `http://localhost:8080`.

### Build the JAR and run

```bash
mvn package
java -jar target/roman-numeral-service-1.0.0.jar
```

### Docker

```bash
docker build -t roman-numeral-service .
docker run -p 8080:8080 roman-numeral-service
```

Or pull the published image directly without building:

```bash
docker run -p 8080:8080 muvvami0605/roman-numeral-service:latest
```

### Docker Compose

```bash
docker-compose up --build
```

Builds the image, starts the service on port 8080, and wires up a health check.

---

## API

### Single conversion

```
GET /romannumeral?query={integer}
```

`{integer}` must be in **1–3999**.

**Success (200)**
```json
{ "input": "14", "output": "XIV" }
```

**Error (400)** — plain text describing what went wrong (out of range, non-integer, missing param).

---

### Range conversion (Extension 2)

```
GET /romannumeral?min={integer}&max={integer}
```

Both `min` and `max` must be in **1–3999** and `min` must be strictly less than `max`. Values are computed in parallel and returned in ascending order.

**Success (200)**
```json
{
  "conversions": [
    { "input": "1", "output": "I" },
    { "input": "2", "output": "II" },
    { "input": "3", "output": "III" }
  ]
}
```

---

## Engineering & Testing Methodology

### Conversion algorithm

The implementation follows the standard Roman numeral specification on [Wikipedia](https://en.wikipedia.org/wiki/Roman_numerals).

The converter uses a greedy subtraction approach with a 13-entry lookup table (M, CM, D, CD, C, XC, L, XL, X, IX, V, IV, I) ordered highest to lowest. For each symbol, the algorithm repeatedly subtracts its value and appends the symbol until the remainder is smaller than the value. The 13 entries — as opposed to the 7 base symbols — are needed to cover all six subtractive combinations without any special-casing. No external libraries are used for the conversion itself.

### Parallel range processing

The range endpoint spawns one `CompletableFuture` per integer using `CompletableFuture.supplyAsync()`, backed by the common fork-join pool. The futures are created via `IntStream.rangeClosed` (already in ascending order) and then joined in that same order. This guarantees ascending output regardless of the order futures actually complete, without a secondary sort step.

### Testing

Unit tests (`RomanNumeralConverterTest`) cover 20 known conversions including every subtractive form, both boundary values (1 and 3999), and out-of-range cases (0, 4000, -1).

Integration tests (`RomanNumeralControllerTest`) use Spring's `MockMvc` to exercise both endpoints end-to-end across happy paths, boundary values, non-integer input, float input, missing parameters, and all error conditions.

```bash
mvn test
```

---

## Packaging Layout

```
roman-numeral-service/
├── Dockerfile
├── docker-compose.yml
├── explain.md
├── README.md
├── pom.xml
└── src/
    ├── main/
    │   ├── java/com/adobe/romannumeral/
    │   │   ├── RomanNumeralApplication.java
    │   │   ├── controller/
    │   │   │   └── RomanNumeralController.java
    │   │   ├── converter/
    │   │   │   └── RomanNumeralConverter.java
    │   │   ├── dto/
    │   │   │   ├── SingleConversionResponse.java
    │   │   │   └── RangeConversionResponse.java
    │   │   └── exception/
    │   │       └── GlobalExceptionHandler.java
    │   └── resources/
    │       └── application.properties
    └── test/
        └── java/com/adobe/romannumeral/
            ├── converter/
            │   └── RomanNumeralConverterTest.java
            └── controller/
                └── RomanNumeralControllerTest.java
```

---

## DevOps (Extension 3)

### Logging

Structured JSON logging is enabled via Spring Boot 3.4's native ECS format (`logging.structured.format.console=ecs`). Every request and conversion writes a structured log line with timestamp, level, logger name, and message — ready to be consumed by any log aggregator that understands ECS (ELK, Datadog, etc.).

### Health & metrics

Spring Boot Actuator exposes:

| Endpoint | Purpose |
|----------|---------|
| `GET /actuator/health` | Liveness / readiness probe |
| `GET /actuator/metrics` | JVM, HTTP, and thread metrics |
| `GET /actuator/prometheus` | Prometheus scrape endpoint |

### Docker

The `Dockerfile` is a two-stage build. The build stage uses `maven:3.9-eclipse-temurin-17` to compile and package the JAR — `mvn dependency:go-offline` runs as its own layer before source files are copied, so a code-only change doesn't re-download dependencies. The runtime stage copies only the JAR into `eclipse-temurin:17-jre-jammy` (JRE only, no compiler or Maven), keeping the final image lean. The service runs as a non-root user, and the JVM flags `-XX:+UseContainerSupport` and `-XX:MaxRAMPercentage=75.0` ensure the JVM respects the container's cgroup memory limits rather than reading host RAM.

---

## Dependencies

| Dependency | Purpose |
|------------|---------|
| Spring Boot 3.4.5 | HTTP server, dependency injection, auto-configuration |
| Spring Boot Actuator | Health, metrics, and info endpoints |
| Micrometer Prometheus registry | Prometheus scrape endpoint (`/actuator/prometheus`) |
| springdoc-openapi 2.8.6 | Swagger UI at `/swagger-ui.html` |
| JUnit 5 (via Spring Boot Test) | Unit and integration testing |
