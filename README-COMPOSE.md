# EventTun - Docker Compose global

## Objectif

Orchestration locale de l'architecture microservices EventTun avec Docker Compose.

La configuration comprend 16 composants : 8 applications Spring Boot,
6 bases de données, Eureka et Gateway étant comptés parmi les applications,
ainsi que Keycloak et RabbitMQ.

## Prérequis

- Docker Desktop avec Docker Compose
- Git
- Dockerfiles et configurations des microservices disponibles

## Configuration

Depuis la racine du projet :

```powershell
Copy-Item docker-compose.env.example .env
notepad .env
```

Renseigner les mots de passe et secrets avec des valeurs locales distinctes.
Utiliser des valeurs alphanumériques pour les identifiants de base de données.
Ne jamais versionner le fichier .env.

Les variables MAIL_USERNAME et MAIL_PASSWORD sont facultatives pour
le démarrage, mais nécessaires pour tester l'envoi réel des emails.

## Validation

```powershell
docker compose config --quiet
docker compose config --services
```

## Démarrage partiel validé

```powershell
docker compose up -d --build discovery-service api-gateway event-service user-service
docker compose ps
```

Les bases MySQL et Keycloak sont démarrés automatiquement.

## Démarrage complet

Après finalisation des Dockerfiles et des configurations des autres services :

```powershell
docker compose up -d --build
docker compose ps
```

Le Dockerfile actuel d'Order Service nécessite son JAR Maven dans target.
Les Dockerfiles Ticket Service et Notification Service restent à finaliser.

## Accès aux services

| Service | Adresse locale |
|---|---|
| Eureka | http://localhost:8761 |
| API Gateway | http://localhost:8090 |
| Keycloak | http://localhost:8080 |
| User Service | http://localhost:8081 |
| Event Service | http://localhost:8082 |
| Order Service | http://localhost:8083 |
| Payment Service | http://localhost:8084 |
| Ticket Service | http://localhost:8085 |
| Notification Service | http://localhost:8086 |
| RabbitMQ Management | http://localhost:15672 |

En cas de conflit du port Keycloak, modifier KEYCLOAK_HOST_PORT dans .env.
Le port interne reste 8080.

## Architecture et isolation

- Réseau Docker dédié au projet eventtun-global.
- Base de données indépendante et volume persistant par service métier.
- Communications internes via les noms DNS Docker et Eureka.
- RabbitMQ pour la communication asynchrone.
- Keycloak avec import du realm EventTun de M1.
- Ports des bases de données non publiés.
- Ports HTTP publiés uniquement sur localhost.
- Dockerfiles multi-stage pour Eureka, Gateway et Event Service.

## État de validation

Validé :
- Construction des images Eureka, Gateway, Event Service et User Service.
- Démarrage de ces applications dans Docker Compose.
- MySQL Event et MySQL User healthy.
- Actuator Eureka, Gateway, Event Service et User Service UP.
- Routage Gateway vers Event Service : HTTP 200.
- Démarrage de Keycloak et vérification de son issuer.

À finaliser collectivement :
- Dockerisation et intégration des services restants.
- Authentification interservices Order vers User avec client_credentials.
- Validation du parcours complet réservation, paiement, ticket et notification.
- Validation des rôles et de la sécurité globale de l'architecture.

Cette configuration est destinée au développement et aux tests locaux,
pas à la production. Le frontend n'est pas inclus.

## Arrêt

```powershell
docker compose down
```

Ne pas utiliser down -v sauf suppression volontaire des données
d'intégration. Les volumes du test individuel M2 restent indépendants.
