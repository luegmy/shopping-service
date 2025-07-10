FROM eclipse-temurin:17-jdk-alpine
WORKDIR /app
COPY target/shopping-service-1.0.0.jar app-shopping.jar
EXPOSE 8085
CMD ["java", "-Dserver.port=8085", "-Dspring.profiles.active=docker", "-jar", "app-shopping.jar"]
