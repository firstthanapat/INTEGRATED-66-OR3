FROM maven:3.8.3-openjdk-17 AS build
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

FROM openjdk:17-jdk-alpine AS run
COPY --from=build target/*.jar app.jar
COPY src/main/resources/gcp-credentials.json /app/gcp-credentials.json
CMD ["java", "-jar", "app.jar"]