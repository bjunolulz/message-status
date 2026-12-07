# message-status

A small Spring Boot project that tracks the status of messages and delivers them to a simulated partner in the background.

## Tech stack

- Java 21, Spring Boot 4
- Spring Web MVC, Spring Data JPA, Bean Validation, Actuator
- PostgreSQL with Flyway migrations
- Spring Security with JWT (OAuth2 resource server)
- Testcontainers for tests

## Features

- REST API to create, read, update the status of and delete messages
- Async delivery after commit (`@TransactionalEventListener` + `@Async`) with a simulated partner gateway
- Scheduled job that fails messages stuck in `RECEIVED`
- Status transition rules and optimistic locking (`@Version`)
- JWT login with `USER` and `ADMIN` roles
- Errors returned as `ProblemDetail` (RFC 9457)

## Running

Start PostgreSQL:

```bash
docker compose up -d
```

Start the app:

```bash
./mvnw spring-boot:run
```

The app runs on `http://localhost:8080`.

## Usage

Log in (demo users: `user`/`user`, `admin`/`admin`):

```bash
TOKEN=$(curl -s -X POST localhost:8080/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"username":"admin","password":"admin"}' | jq -r .token)
```

Create a message:

```bash
curl -X POST localhost:8080/messages \
  -H "Authorization: Bearer $TOKEN" \
  -H 'Content-Type: application/json' \
  -d '{"sender":"ACME_GMBH","receiver":"RETAIL_AG","docType":"INVOICE","message":"UNH+1+INVOIC:D:96A:UN"}'
```

| Method | Path | Role |
|---|---|---|
| POST | `/auth/login` | public |
| GET | `/messages?status=` | any user |
| GET | `/messages/{id}` | any user |
| POST | `/messages` | any user |
| PATCH | `/messages/{id}/status` | ADMIN |
| DELETE | `/messages/{id}` | ADMIN |

## Tests

Requires Docker (Testcontainers starts PostgreSQL):

```bash
./mvnw test
```
