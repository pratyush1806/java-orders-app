# ==========================================
# Stage 1: Build the application with Maven
# ==========================================
FROM maven:3.9.9-eclipse-temurin-17 AS build

WORKDIR /app

# Copy pom.xml first and download dependencies to leverage Docker layer caching
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copy the source code and build the executable JAR
COPY src ./src
RUN mvn clean package -DskipTests -B

# ==========================================
# Stage 2: Create a minimal runtime image
# ==========================================
FROM eclipse-temurin:17-jre

WORKDIR /app

# Create a non-root user and group for security
RUN groupadd --system spring && useradd --system --gid spring spring
USER spring:spring

# Copy only the built JAR from the build stage
COPY --from=build --chown=spring:spring /app/target/*.jar app.jar

# Expose the default Spring Boot port
EXPOSE 8181

# Run the application with container-aware JVM flags
ENTRYPOINT ["java", "-XX:+UseContainerSupport", "-XX:MaxRAMPercentage=75.0", "-jar", "app.jar"]