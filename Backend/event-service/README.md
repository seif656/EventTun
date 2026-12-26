# Event Service — espace de travail

Ce dossier est réservé au projet Spring Boot `event-service`. Il **ne contient pas encore une application exécutable** : le responsable doit la générer puis committer le code sur sa propre branche.

Consulter le plan collectif pour les entités, endpoints, Swagger et diagramme attendus.
## Dockerisation du microservice (M2)

### Prérequis

- Java 17
- Maven
- Docker Desktop et Docker Compose

### Génération du JAR

```bash
mvn clean package -DskipTests
```

La compilation peut également être réalisée avec Maven
depuis IntelliJ IDEA.

### Configuration locale sous PowerShell

```powershell
$env:M2_MYSQL_PASSWORD = "mot_de_passe_local"
$env:M2_MYSQL_ROOT_PASSWORD = "mot_de_passe_root_local"
```

Utiliser les mêmes identifiants si le volume existe déjà.
Ne pas versionner les mots de passe réels.

### Démarrage

```bash
docker volume create eventtun-m2-mysql-data
docker compose -f compose.m2.yaml up -d --build
```

### Vérification

- Healthcheck : http://localhost:8082/actuator/health
- Swagger UI : http://localhost:8082/swagger-ui/index.html
- API REST : http://localhost:8082/api/events

### Arrêt

```bash
docker compose -f compose.m2.yaml down
```

Les données MySQL sont conservées dans le volume externe.

### Périmètre

Cette configuration permet de tester Event Service
indépendamment avec sa propre base MySQL.

Eureka est désactivé uniquement pour ce test individuel.
La découverte de services, la Gateway et Keycloak seront
utilisés dans la configuration globale d'EventTun.

Ne pas exécuter simultanément deux instances MySQL
utilisant le même volume.
