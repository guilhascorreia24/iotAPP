# Stage 1: Build the JAR (if you want to build inside Docker)
FROM maven:3.8.3-openjdk-17-slim AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

# Stage 2: Run the app
FROM openjdk:17-jdk-slim
WORKDIR /app
COPY --from=build app/target/*.jar app.jar
EXPOSE 5683/udp
ENTRYPOINT ["java","-jar","app.jar"]
