# pet-service

Microservice that owns the **Pet** aggregate inside the **PetsHub** platform.
Built with **Java 21**, **Micronaut 4**, **MongoDB**, and **Apache Kafka**.

## Responsibilities

- CRUD of pets and their owners.
- Source of truth for the pet catalog.
- Publishes domain events to Kafka (`pet.events` topic):
  - `pet.created.v1`

## Stack

| Concern        | Choice                                   |
| -------------- | ---------------------------------------- |
| Language       | Java 21                                  |
| Framework      | Micronaut 4.x                            |
| Build          | Gradle (Kotlin DSL)                      |
| Storage        | MongoDB 7 (sync driver)                  |
| Messaging      | Apache Kafka (KRaft mode)                |
| Serialization  | Micronaut Serde (Jackson backend)        |
| Validation     | Jakarta Bean Validation                  |
| Tests          | JUnit 5 + Micronaut Test + Testcontainers |
| API docs       | OpenAPI + Swagger UI                     |

## Project layout

```
src/main/java/com/petshub/pet/
├── Application.java
├── api/
│   ├── PetController.java
│   └── dto/
│       ├── CreatePetRequest.java
│       └── PetResponse.java
├── domain/
│   ├── Pet.java
│   └── Species.java
├── events/
│   ├── PetCreatedEvent.java
│   └── PetEventProducer.java
└── repository/
    └── PetRepository.java
```

## Prerequisites

- JDK 21
- Docker Desktop (for MongoDB + Kafka)
- The `petshub-infra` stack running locally (see [petshub-infra repo](../local-infra))

```powershell
cd ..\local-infra
docker compose up -d
```

## Running

The first time you'll need a Gradle wrapper. From a shell where you have Gradle 8.10+ installed:

```powershell
gradle wrapper --gradle-version 8.10
```

After that, always use the wrapper:

```powershell
.\gradlew run
```

The service starts on http://localhost:8080.

## API quick reference

| Method | Path         | Description           |
| ------ | ------------ | --------------------- |
| POST   | `/pets`      | Create a pet          |
| GET    | `/pets`      | List pets (paginated) |
| GET    | `/pets/{id}` | Get one pet           |
| DELETE | `/pets/{id}` | Delete a pet          |
| GET    | `/health`    | Health check          |
| GET    | `/swagger-ui`| Interactive API docs  |

### Example: create a pet

**Linux / macOS (bash):**

```bash
curl -i -X POST http://localhost:8080/pets \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Firulais",
    "species": "DOG",
    "breed": "Mestizo",
    "birthDate": "2021-06-15",
    "ownerEmail": "owner@example.com"
  }'
```

**Windows (PowerShell) — use `curl.exe`, not `curl` (which is an alias for `Invoke-WebRequest`):**

```powershell
curl.exe -i -X POST http://localhost:8080/pets `
  -H "Content-Type: application/json" `
  -d '{"name":"Firulais","species":"DOG","breed":"Mestizo","birthDate":"2021-06-15","ownerEmail":"owner@example.com"}'
```

**Windows (PowerShell) — native style with `Invoke-RestMethod`:**

```powershell
$body = @{
    name       = "Firulais"
    species    = "DOG"
    breed      = "Mestizo"
    birthDate  = "2021-06-15"
    ownerEmail = "owner@example.com"
} | ConvertTo-Json

Invoke-RestMethod -Uri http://localhost:8080/pets `
                  -Method Post `
                  -ContentType "application/json" `
                  -Body $body
```

You should see a `201 Created` plus a `Location: /pets/<uuid>` header, and the event
`pet.created.v1` appearing in Kafka — verify in Kafka UI at http://localhost:8085.

## Events published

### `pet.created.v1` (topic `pet.events`)

```json
{
  "eventId": "9c8d7a1c-...",
  "occurredAt": "2026-05-18T15:30:00Z",
  "petId": "f1a3...",
  "name": "Firulais",
  "species": "DOG",
  "breed": "Mestizo",
  "birthDate": "2021-06-15",
  "ownerEmail": "owner@example.com"
}
```

The Kafka message uses `petId` as **key** (preserves ordering per pet) and ships
a `schema` header so consumers can route by version.

## Tests

```powershell
.\gradlew test
```

Tests use **Micronaut Test Resources**, which automatically provisions ephemeral
MongoDB and Kafka containers via Testcontainers — no need for a manually running
stack to run the test suite.

## Configuration

Configuration is in `src/main/resources/application.yml`. Overridable env vars:

| Variable                  | Default                                                   |
| ------------------------- | --------------------------------------------------------- |
| `MONGO_URI`               | `mongodb://admin:admin123@localhost:27017/?authSource=admin` |
| `MONGO_DATABASE`          | `petshub`                                                 |
| `KAFKA_BOOTSTRAP_SERVERS` | `localhost:9092`                                          |

When running inside Docker (same network as `petshub-infra`) set
`KAFKA_BOOTSTRAP_SERVERS=kafka:29092` and `MONGO_URI=mongodb://admin:admin123@mongodb:27017/?authSource=admin`.

## Publishing to GitHub

The remote repo is empty. From this folder:

```powershell
git init
git add .
git commit -m "feat: initial Micronaut pet-service with Mongo and Kafka"
git branch -M main
git remote add origin https://github.com/csierramejia/pet-service.git
git push -u origin main
```

## Roadmap (next iterations)

- [ ] Idempotency key on POST `/pets`
- [ ] Outbox pattern (write event row in Mongo in the same op, separate publisher)
- [ ] PATCH `/pets/{id}` + `pet.updated.v1` event
- [ ] PUT `/pets/{id}/owner` + `pet.owner-changed.v1` event
- [ ] Health indicators for Mongo and Kafka
- [ ] Containerization (Dockerfile + native image via GraalVM)
- [ ] Kubernetes manifests in `petshub-infra`
