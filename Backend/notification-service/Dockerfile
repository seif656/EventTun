
FROM eclipse-temurin:17-jre

WORKDIR /app

COPY target/notification-service-*.jar app.jar

EXPOSE 8086

ENTRYPOINT ["java", "-jar", "app.jar", "--spring.profiles.active=docker"]
