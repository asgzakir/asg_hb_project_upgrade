# Multi-stage build for Spring Boot application
# Stage 1: Build
FROM maven:3.9.9-eclipse-temurin-21 AS builder
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

# Stage 2: Run
FROM eclipse-temurin:21-jre-jammy
WORKDIR /app

# Create directory for file uploads
RUN mkdir -p /app/uploads/customer-images

# Copy the built jar
COPY --from=builder /app/target/*.jar app.jar

# Expose the application port
EXPOSE 8081

# Set environment variables for database connection
ENV SPRING_DATASOURCE_URL=jdbc:postgresql://host.docker.internal:5432/hb
ENV SPRING_DATASOURCE_USERNAME=postgres
ENV SPRING_DATASOURCE_PASSWORD=123

# Run the application
ENTRYPOINT ["java", "-jar", "app.jar"]
