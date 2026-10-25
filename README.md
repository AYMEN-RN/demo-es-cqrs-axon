# Activité Pratique N°4 — CQRS & Event Sourcing avec Axon et Spring Cloud

Application Spring Boot de gestion de comptes bancaires illustrant les patterns **CQRS** (Command Query Responsibility Segregation) et **Event Sourcing** avec **Axon Framework**. Les opérations d'écriture (création, crédit, débit, activation, suspension, blocage) passent par un `CommandGateway` et un agrégat `AccountAggregate` qui vérifie les règles métier et émet des événements persistés dans l'Event Store. Le côté lecture projette ces événements dans des entités JPA (`Account`, `AccountOperation`) exposées via un `QueryGateway`, avec un suivi temps réel des opérations en **Server-Sent Events (SSE)**.

## Stack technique

- **Java 21**
- **Spring Boot 3.4.3** (Web, Data JPA, Validation, Actuator)
- **Axon Framework 4.10.3** (CQRS, Event Sourcing, Axon Server 4.6.10 en mode distribué)
- **PostgreSQL 16** (via Docker Compose), **H2** en mode local
- **springdoc-openapi 2.8.13** (Swagger UI)
- **Project Reactor** (flux SSE), **Lombok**
- Maven 3.9 (wrapper `mvnw` / `mvnw.cmd` inclus)

## Structure du projet

```text
demo-es-cqrs-axon/
├── compose.yaml                 # PostgreSQL, pgAdmin et Axon Server
├── Dockerfile                   # Image runtime de l'application
├── .env.example                 # Variables d'environnement (modèle)
├── scripts/                     # start.ps1, stop.ps1
├── postman/tp4-collection.json  # Collection Postman des endpoints
└── src/main
    ├── java/com/aymen/tp4cqrs
    │   ├── Tp4CqrsEventApplication.java
    │   ├── commands/
    │   │   ├── aggregates/      # AccountAggregate (règles métier)
    │   │   ├── commands/        # Commandes (@TargetAggregateIdentifier)
    │   │   ├── controllers/     # AccountCommandController
    │   │   └── dto/             # DTOs de requête
    │   ├── events/              # Événements (Created, Credited, Debited...)
    │   ├── queries/
    │   │   ├── controllers/     # AccountQueryController (+ flux SSE)
    │   │   ├── dto/             # AccountStatementDTO
    │   │   ├── entities/        # Vues JPA Account / AccountOperation
    │   │   ├── handlers/        # AccountEventHandler, AccountQueryHandler
    │   │   ├── queries/         # Get...Query, WatchAccountQuery
    │   │   ├── repositories/    # Spring Data JPA
    │   │   └── services/        # ReplayEventsService, TokenStoreCleaner
    │   └── common/              # Enums, exceptions métier, gestion d'erreurs
    └── resources/application.yml
```

## Prérequis

- JDK 21 (`JAVA_HOME` configuré)
- Docker Desktop (pour les modes PostgreSQL et Axon Server)
- Maven 3.9+ ou le wrapper fourni

## Build et exécution

```powershell
# Compiler et packager
.\mvnw.cmd clean package

# Mode local (défaut) : Event Store et projections H2 en mémoire, sans Docker
.\mvnw.cmd spring-boot:run

# Mode PostgreSQL : projections et Event Store JDBC
docker compose up -d postgres pgadmin
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=postgres"

# Mode Axon Server : Event Store et bus sur Axon Server (gRPC) + PostgreSQL
docker compose up -d
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=axonserver"
```

Sous Linux/macOS, remplacer `.\mvnw.cmd` par `./mvnw`. Les scripts `.\scripts\start.ps1 -Mode local|postgres|axonserver` et `.\scripts\stop.ps1` automatisent ces étapes.

L'application écoute sur `http://localhost:8066` :

| Interface | URL |
|---|---|
| Swagger UI | `http://localhost:8066/swagger-ui.html` |
| Health | `http://localhost:8066/actuator/health` |
| pgAdmin | `http://localhost:8088` |
| Axon Server | `http://localhost:8024` |

## Endpoints principaux

| Méthode | URL | Description |
|---|---|---|
| POST | `/commands/accounts` | Créer un compte (`initialBalance`, `currency`) |
| POST | `/commands/accounts/{id}/credit` | Créditer le compte |
| POST | `/commands/accounts/{id}/debit` | Débiter le compte |
| POST | `/commands/accounts/{id}/activate` | Activer le compte |
| POST | `/commands/accounts/{id}/suspend` | Suspendre le compte |
| POST | `/commands/accounts/{id}/block` | Bloquer le compte |
| GET | `/commands/events/{id}` | Événements du compte lus dans l'Event Store |
| GET | `/query/accounts` | Liste des comptes (projection) |
| GET | `/query/accounts/{id}` | Détail d'un compte |
| GET | `/query/accounts/{id}/statement` | Relevé du compte et de ses opérations |
| GET | `/query/accounts/{id}/watch` | Flux SSE des nouvelles opérations en temps réel |

## Auteur

**Riani Aymen — GLSID** (`AYMEN-RN - GLSID`)
