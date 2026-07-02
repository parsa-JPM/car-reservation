# 🚗 Car Reservation Service

A small, production-minded REST API for reserving cars from a shared pool — built to show clean layering, correct concurrency, and a tidy validation/error story rather than just CRUD.

<p>
  <img alt="Java" src="https://img.shields.io/badge/Java-21-orange?logo=openjdk&logoColor=white">
  <img alt="Spring Boot" src="https://img.shields.io/badge/Spring%20Boot-4.1-6DB33F?logo=springboot&logoColor=white">
  <img alt="Maven" src="https://img.shields.io/badge/Maven-wrapper-C71A36?logo=apachemaven&logoColor=white">
  <img alt="Tests" src="https://img.shields.io/badge/tests-10%20passing-brightgreen">
</p>

---

## What it does

Clients reserve a car **type** (SEDAN, SUV, VAN) for a date window. The service confirms a booking only if a car of that type is free for the *entire* requested window, and never lets a pool be oversold — even under concurrent requests for the same type.

Inventory is seeded on startup:

| Type  | Cars |
|-------|:----:|
| SEDAN |  5   |
| SUV   |  3   |
| VAN   |  2   |

## Highlights

- **Overlap-aware availability** — a booking is granted only when the count of overlapping reservations for that type is below the pool size.
- **Correct under concurrency** — a **pessimistic write lock** on the car-type row (`SELECT … FOR UPDATE`) serializes same-type bookings to prevent oversell, while different types proceed in parallel.
- **Clean boundaries** — request/response **DTOs** keep JPA entities out of the API surface.
- **Declarative validation** — Jakarta Bean Validation plus a custom `@ValidCarType` constraint backed by the live inventory.
- **Consistent error contract** — a global handler returns structured `400` (validation) and `409` (no availability) bodies.

## API

### Create a reservation

```http
POST /api/v1/reservations
Content-Type: application/json
```

```json
{
  "userName": "alice",
  "carType": "SEDAN",
  "startDateTime": "2026-09-10T09:00:00+02:00",
  "days": 3
}
```

**`201 Created`**

```json
{
  "userName": "alice",
  "carType": "SEDAN",
  "startDateTime": "2026-09-10T07:00:00Z",
  "endDateTime": "2026-09-13T07:00:00Z"
}
```

**`400 Bad Request`** — validation failed (unknown car type, blank user, past date, non-positive days):

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Validation Failed",
  "errors": [
    { "field": "carType", "message": "must be one of: SEDAN, SUV, VAN" }
  ]
}
```

**`409 Conflict`** — no car of that type is free for the window:

```json
{
  "status": 409,
  "error": "Conflict",
  "message": "Currently we don't have an available car for this type: VAN"
}
```

## Getting started

**Prerequisites:** JDK 21+. (Maven is bundled via the wrapper.)

```bash
# run
./mvnw spring-boot:run

# test
./mvnw test

# package
./mvnw clean package
```

The app starts on `http://localhost:8080`. Quick smoke test:

```bash
curl -s -X POST http://localhost:8080/api/v1/reservations \
  -H 'Content-Type: application/json' \
  -d '{"userName":"alice","carType":"SEDAN","startDateTime":"2026-09-10T09:00:00+02:00","days":3}'
```

## Tech stack

Java 21 · Spring Boot 4.1 (Web MVC, Data JPA, Validation) · H2 (in-memory) · Lombok · JUnit 5 + MockMvc

> H2 keeps the project zero-setup. The persistence layer is standard JPA, so moving to PostgreSQL is a driver + config change.

## Project layout

```
controllers/   REST endpoints + global exception handler
services/      reservation logic (availability check, locking)
repositories/  Spring Data JPA repositories
models/        JPA entities (Reservation, CarInventory)
dtos/          request/response payloads
validation/    @ValidCarType constraint + validator
bootstrap/     startup inventory seeding
```

## Testing

Ten integration tests (`MockMvc`, full Spring context) cover the happy path, every validation branch, and the availability rules — pool exhaustion, independent pools per type, and freeing up on non-overlapping windows.

```bash
./mvnw test
```
