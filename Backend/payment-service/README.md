# Payment Service (M4)

Paiements **simulés** et remboursements pour EventTun. Aucun paiement bancaire réel.

| | |
|---|---|
| Port | 8084 |
| Base | `payments_db` (MySQL) — les tests utilisent H2 en mémoire |
| Entités | `Payment`, `Refund` |
| Enregistrement | Eureka (`discovery-service`, port 8761) sous le nom `payment-service` |
| Appelé par | Order Service (synchrone, REST/OpenFeign) |
| Appelle | Aucun service |

## Lancement

Prérequis : Java 17, MySQL démarré (XAMPP), `discovery-service` lancé.

```bash
mvn spring-boot:run
```

- Swagger UI : http://localhost:8084/swagger-ui.html
- Santé : http://localhost:8084/actuator/health
- Via la Gateway : http://localhost:8090/api/payments

## Endpoints

| Méthode | URI | Codes |
|---|---|---|
| POST | `/api/payments` | 201, 200 (rejeu identique), 400, 409 |
| GET | `/api/payments/{id}` | 200, 404 |
| GET | `/api/payments?orderId=` | 200 |
| POST | `/api/payments/{id}/refunds` | 201, 200 (rejeu identique), 400, 404, 409 |
| GET | `/api/payments/{id}/refunds` | 200, 404 |

## Règles métier

- Simulation : montant ≤ `payment.simulation.max-amount` (500 par défaut) → `SUCCESS`, sinon `FAILED`.
- Paiement idempotent par `orderId` : rejeu identique → 200 avec le paiement existant ; contenu différent → 409.
- Paiement refusé → enregistré `FAILED`, réponse 409 (Problem Details).
- Remboursement : seulement un paiement `SUCCESS`, montant ≤ montant payé (sinon 400), un seul par paiement (rejeu identique → 200). Le paiement passe à `REFUNDED`.

## Tests

```bash
mvn test
```

`PaymentApiTests` : 9 scénarios (paiement accepté, rejeu, refus, conflit, remboursement, remboursement excessif, paiement refusé non remboursable, 404, requête invalide). Résultat : 10/10 réussis.

Test d'intégration de bout en bout réalisé via la Gateway : une commande Order déclenche le paiement puis, en cas d'échec de la Saga, le remboursement (paiement `REFUNDED`, remboursement « Échec de la Saga EventTun »).

## État

- Développé et testé : les 5 endpoints, simulation, idempotence, remboursement, MySQL, Eureka.
- À venir : sécurisation JWT (Keycloak), conteneurisation Docker.
