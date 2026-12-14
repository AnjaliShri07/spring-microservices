# Stage 1: Build the application
FROM maven:3.9-eclipse-temurin-26 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
#RUN mvn clean package -DskipTests -X

# Stage 2: Run the application
FROM eclipse-temurin:26-jdk
WORKDIR /app
COPY target/docker-beginner-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 5000
ENTRYPOINT ["java", "-jar", "app.jar"]