# syntax=docker/dockerfile:1

# ----------------------------------------------------------------------------
# Stage 1: build the executable jar with Maven (JDK 8)
# ----------------------------------------------------------------------------
FROM maven:3.8-eclipse-temurin-8 AS build
WORKDIR /build

# Resolve dependencies first to leverage Docker layer caching.
COPY pom.xml .
COPY src ./src

# Build the 'prod' profile artifact. Tests run in CI, not in the image build.
RUN mvn -B -Pprod clean package -DskipTests

# ----------------------------------------------------------------------------
# Stage 2: lightweight JRE runtime
# ----------------------------------------------------------------------------
FROM eclipse-temurin:8-jre-jammy
WORKDIR /app

# Run as a non-root user.
RUN groupadd -r appuser && useradd -r -g appuser appuser

COPY --from=build /build/target/todo-management-spring-boot.jar app.jar
RUN chown appuser:appuser /app/app.jar
USER appuser

# Default runtime profile (overridable at run time). DB connection details
# are supplied via environment variables (see docker-compose.yml / .env).
ENV SPRING_PROFILES_ACTIVE=prod \
    JAVA_OPTS=""

EXPOSE 8080

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /app/app.jar"]
