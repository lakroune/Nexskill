FROM maven:3.9-eclipse-temurin-17 AS builder

WORKDIR /workspace

COPY pom.xml .
RUN mvn --batch-mode --no-transfer-progress dependency:go-offline

COPY src ./src
RUN mvn --batch-mode --no-transfer-progress package -DskipTests

# Run the packaged application 
FROM eclipse-temurin:17-jre

WORKDIR /app

COPY --from=builder /workspace/target/*.war app.war

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/app.war"]
