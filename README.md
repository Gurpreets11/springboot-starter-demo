# Spring Boot Starter Demo — Phase 8A

Java 17, Spring Boot 4.2.0, both starter libraries 2.0.0. Consumer-owned PostgreSQL schema. No default users or credentials.

## Setup (PowerShell)

Install the updated API starter and then Auth starter from their respective project roots using `mvn clean install`. No publishing required.

In this demo root:

```powershell
$env:DB_USERNAME = "starter_demo"
$env:DB_PASSWORD = [guid]::NewGuid().ToString("N")
$env:JWT_SECRET = [guid]::NewGuid().ToString("N") + [guid]::NewGuid().ToString("N")
$env:DB_URL = "jdbc:postgresql://localhost:5432/starter_demo"
docker compose up -d --wait
mvn clean verify
mvn clean verify -Pdatabase-it
mvn spring-boot:run "-Dspring-boot.run.profiles=local"
```

Keep the database password consistent across restarts. Alternatively create an empty PostgreSQL database and set matching environment variables. `.env.example` is documentation; Spring Boot does not automatically load `.env`.

Open http://localhost:8080/actuator/health (expect UP), http://localhost:8080/swagger-ui/index.html and http://localhost:8080/v3/api-docs. Swagger is local-profile only. Auth starter registers login/refresh/logout automatically; logout requires authentication. No successful login until users are created in 8B. Password reset is opt-in and deferred to 8C.

## Verification

`mvn clean verify` compiles/packages; `mvn clean verify -Pdatabase-it` additionally runs PostgreSQL Testcontainers startup/schema smoke test (Docker required). No build was executed in the generation environment because Maven is unavailable. The integration test is not yet verified.

## Decisions

Single module, explicit direct starter dependencies, PostgreSQL 17, Hibernate validate, no baseline-on-migrate, role-only seed, no duplicated starter logic. Compose currently includes only PostgreSQL; Mailpit and CI are deferred. No changes to either starter. Do not tag or publish until demo validation is complete.

Commit after successful verification: `feat: initialize demo application with API and auth starter integration`.
