FROM gradle:8.6-jdk17 AS builder
WORKDIR /app
COPY build.gradle.kts ./
COPY src ./src
COPY settings.gradle.kts ./
COPY gradle ./gradle

RUN gradle shadowJar --no-daemon

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=builder /app/build/libs/*.jar app.jar

RUN mkdir /data

ENTRYPOINT ["java", "-jar", "app.jar"]
