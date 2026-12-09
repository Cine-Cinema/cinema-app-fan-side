# ==========================================
# STAGE 1: BUILD SPRING BOOT APPLICATION
# ==========================================

FROM gradle:8.14-jdk21 AS build

WORKDIR /app

# Copy Gradle configuration
COPY build.gradle settings.gradle* ./

# Copy application source code
COPY src ./src

# Build application
RUN gradle clean bootJar --no-daemon -x test


# ==========================================
# STAGE 2: RUN SPRING BOOT APPLICATION
# ==========================================

FROM eclipse-temurin:21-jre

WORKDIR /app

# Copy generated JAR from build stage
COPY --from=build /app/build/libs/*.jar app.jar

# Expose Spring Boot port
EXPOSE 8080

# Start application
ENTRYPOINT ["java", "-jar", "app.jar"]