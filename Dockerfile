# Root Dockerfile (builds the Spring Boot backend from ./backend)
# Deploy ./frontend separately as a Static Site (Build: npm install && npm run build, Publish: dist)
FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY backend/pom.xml ./pom.xml
RUN mvn dependency:go-offline -B
COPY backend/src ./src
RUN mvn clean package -DskipTests -B

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=build /app/target/vidyaguide-backend-1.0.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-Djava.net.preferIPv4Stack=true", "-Xmx384m", "-jar", "app.jar"]
