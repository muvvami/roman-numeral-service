# --- Build stage ---
# Use the official Maven image to guarantee a known-good Maven version,
# avoiding the flakiness of `apk add maven` on Alpine.
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

# Copy the POM first so that dependency resolution is a separate layer.
# As long as pom.xml does not change, `mvn dependency:go-offline` is cached
# and a code-only change skips straight to the compile step.
COPY pom.xml .
RUN mvn dependency:go-offline -B

COPY src ./src
RUN mvn package -DskipTests -B

# --- Runtime stage ---
# Use the slim JRE image (no compiler, no Maven) to keep the final image small
# and reduce the attack surface.
FROM eclipse-temurin:17-jre-jammy
WORKDIR /app

# Run as a non-root user — required for production deployments.
RUN groupadd -r appgroup && useradd -r -g appgroup appuser
USER appuser

COPY --from=build /app/target/roman-numeral-service-1.0.0.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", \
  "-XX:+UseContainerSupport", \
  "-XX:MaxRAMPercentage=75.0", \
  "-jar", "app.jar"]
