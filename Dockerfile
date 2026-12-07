# ========================================================
# Stage 1: Build Mail Cron Service (Spring Boot + Java 21)
# ========================================================
FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline -B
COPY src ./src
RUN mvn clean package -DskipTests

# ========================================================
# Stage 2: Production Runtime
# ========================================================
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

RUN addgroup -S appgroup && adduser -S appuser -G appgroup
COPY --from=build /app/target/mail-cron-service-1.0.0.jar app.jar
RUN chown appuser:appgroup app.jar

USER appuser

EXPOSE 8070

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
