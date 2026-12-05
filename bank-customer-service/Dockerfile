FROM maven:3.9.9-eclipse-temurin-21 AS builder
WORKDIR /app
COPY . .
WORKDIR /app/bank-customer-service
RUN mvn clean package -DskipTests
FROM eclipse-temurin:21-jre-jammy
WORKDIR /app
COPY --from=builder /app/bank-customer-service/target/*.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]
