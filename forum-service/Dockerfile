# ---------- build ----------
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -q -B dependency:go-offline
COPY src ./src
RUN mvn -q -B -DskipTests package

# ---------- runtime ----------
FROM eclipse-temurin:21-jre
WORKDIR /app
RUN useradd -r -u 1001 forum && mkdir -p /app/data && chown forum /app/data
COPY --from=build /app/target/forum-service-*.jar app.jar
USER forum
EXPOSE 8081
# Health check: GET /actuator/health (liveness: /actuator/health/liveness, readiness: /actuator/health/readiness)
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
