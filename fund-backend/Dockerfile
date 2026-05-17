# Multi-stage build for Spring Boot backend

# Build stage
FROM maven:3.9-eclipse-temurin-17 AS build

WORKDIR /workspace

# Copy backend source
COPY . .

# Package application (skip tests for faster builds)
RUN mvn -q -f pom.xml -DskipTests package

# Runtime stage
FROM eclipse-temurin:17-jre

WORKDIR /app

# Install curl for health checks
RUN apt-get update \
    && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/*

# Copy the Spring Boot fat jar from build stage
COPY --from=build /workspace/app-boot/target/app-boot-*.jar /app/app.jar

EXPOSE 8080

# Default to prod profile; can be overridden by container env
ENV SPRING_PROFILES_ACTIVE=prod \
    JAVA_OPTS=""

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
