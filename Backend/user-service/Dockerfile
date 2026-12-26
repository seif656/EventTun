FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -B -DskipTests package

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/user-service-*.jar app.jar
ENV SPRING_PROFILES_ACTIVE=keycloak
USER 10001
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]
