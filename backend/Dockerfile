FROM maven:3.9.11-eclipse-temurin-17 AS build
WORKDIR /build
COPY . .
RUN mvn -B verify
FROM eclipse-temurin:21-jre-alpine
ARG SERVICE
WORKDIR /app
RUN addgroup -S campus && adduser -S campus -G campus
COPY --from=build /build/${SERVICE}/target/${SERVICE}-1.0.0.jar /app/app.jar
USER campus
ENTRYPOINT ["java","-jar","/app/app.jar"]
