# syntax=docker/dockerfile:1

# Étape 1 : compilation du jar
FROM eclipse-temurin:25-jdk-alpine AS build
WORKDIR /src
COPY . .
RUN --mount=type=cache,target=/root/.m2 sh mvnw -q package -DskipTests

# Étape 2 : image finale, avec Java et l'application seulement
FROM eclipse-temurin:25-jre-alpine
RUN addgroup -S app && adduser -S -D -H -G app app
WORKDIR /app
COPY --from=build /src/target/*.jar app.jar
USER app
EXPOSE 8080
HEALTHCHECK --interval=10s --timeout=3s --start-period=60s --retries=3 \
    CMD wget -q -O /dev/null http://localhost:8080/actuator/health || exit 1
ENTRYPOINT ["java", "-jar", "app.jar"]
