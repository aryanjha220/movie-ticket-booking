# ---- 1. build the React app ----
FROM node:22-alpine AS web
WORKDIR /web
COPY frontend/package*.json ./
RUN npm ci
COPY frontend/ ./
ENV VITE_API_URL=/api
RUN npm run build

# ---- 2. build the Spring Boot jar, with the React build inside static/ ----
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
COPY --from=web /web/dist ./src/main/resources/static
RUN mvn -B -q -Dmaven.test.skip=true package

# ---- 3. run it ----
FROM eclipse-temurin:21-jre
WORKDIR /app
ENV TZ=Asia/Kolkata
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-Duser.timezone=Asia/Kolkata", "-jar", "/app/app.jar"]
