# eureka-server (service discovery)

Annuaire des microservices d'EventTun. Chaque service s'y **enregistre** au demarrage
avec son nom (`spring.application.name`) et envoie un signal (heartbeat) toutes les 30 secondes.

| | |
|---|---|
| Port | 8761 |
| Tableau de bord | http://localhost:8761 |
| Stack | Java 17, Spring Boot 3.3.5, Spring Cloud 2023.0.4 (Netflix Eureka Server) |

## Lancer
```bash
cd Backend/eureka-server
mvn spring-boot:run
```
Demarrer **Eureka en premier**, puis les microservices. Un service peut mettre jusqu'a 30 secondes
a apparaitre dans le tableau de bord.

## Enregistrer un microservice (client)
1. Dans son `pom.xml` : ajouter `spring-cloud-starter-netflix-eureka-client` et la gestion de version
   Spring Cloud compatible avec sa version de Spring Boot (Boot 3.3.x -> Spring Cloud 2023.0.x).
2. Dans son `application.properties` :
```properties
spring.application.name=<nom-du-service>
eureka.client.service-url.defaultZone=http://localhost:8761/eureka
eureka.client.register-with-eureka=true
eureka.client.fetch-registry=true
```

## Services inscrits
| Service | Nom dans Eureka | Port | Responsable |
|---|---|---|---|
| Ticket Service | TICKET-SERVICE | 8085 | M5 |
