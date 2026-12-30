# Spring Boot Starter Demo

Reference consumer for [API Starter](https://github.com/Gurpreets11/springboot-api-starter) and [Auth Starter](https://github.com/Gurpreets11/springboot-auth-starter), both 2.0.0 (pre-release validation). Java 17, Spring Boot 4.2.0, Maven, PostgreSQL 17, Flyway, Springdoc and Testcontainers.

## Architecture

Feature-first user and product packages; consumer-owned entities and migrations. Starters provide JWT, refresh rotation/revocation, password reset, rate limiting, exception handling and response contracts. No default users. Hibernate validates the Flyway schema.

## Local setup (PowerShell)

Install API Starter then Auth Starter from their matching source revisions with `mvn clean install` in each repository. Use the same revisions in CI. Start Docker Desktop.

In the demo root:

```powershell
$env:DB_USERNAME = 'starter_demo'
$env:DB_PASSWORD = 'YOUR_EXISTING_DATABASE_PASSWORD'
$bytes = New-Object byte[] 32
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($bytes)
$rng.Dispose()
$env:JWT_SECRET = [Convert]::ToBase64String($bytes)
$env:DB_URL = 'jdbc:postgresql://localhost:15432/starter_demo'
docker compose up -d --wait
mvn clean verify -Pdatabase-it
mvn spring-boot:run "-Dspring-boot.run.profiles=local"
```

For a new database choose a strong password; for an existing volume keep its actual password. Keep JWT secret stable across restarts when tokens must remain valid. Never commit secrets. Compose reads `.env` but a locally launched Spring Boot process does not automatically load it.

## Full Docker demo

Stop the locally running Java application first. With the same environment variables:

```powershell
mvn clean package -DskipTests
docker compose -f compose.yml -f compose.app.yml up -d --build --wait
docker compose -f compose.yml -f compose.app.yml logs -f app
```

The image uses the locally packaged executable JAR and runs as a non-root user. Repackage and rebuild after code changes. Compose uses the local profile intentionally; this is a development stack, not a production deployment. Check health at http://localhost:8080/actuator/health (UP); Compose wait alone does not prove app readiness. Swagger: http://localhost:8080/swagger-ui/index.html; OpenAPI: http://localhost:8080/v3/api-docs; Mailpit: http://localhost:8025. PostgreSQL host port 15432. All published ports are loopback-only.

Stop without deleting data:

```powershell
docker compose -f compose.yml -f compose.app.yml down
```

## API walkthrough

| Method | Endpoint | Access |
|---|---|---|
| POST | /api/auth/register | Public |
| POST | /api/auth/login | Public |
| POST | /api/auth/refresh | Refresh token |
| POST | /api/auth/logout | JWT + refresh token |
| POST | /api/auth/forgot-password | Public |
| POST | /api/auth/reset-password | Reset token |
| GET | /api/users/me | JWT |
| GET | /api/users | Admin |
| GET | /api/products, /api/products/{id} | JWT |
| POST | /api/products | Admin |
| PUT, DELETE | /api/products/{id} | Admin |

Register with username, email and password; login with username and password. Copy data.accessToken into Swagger Authorize (without the Bearer prefix). Register creates ROLE_USER. For local testing only, promote an existing account using SQL:

```sql
INSERT INTO user_roles(user_id, role_id)
SELECT u.id, r.id FROM users u CROSS JOIN roles r
WHERE u.username = 'demoadmin' AND r.name = 'ROLE_ADMIN'
ON CONFLICT DO NOTHING;
```

Log in again to obtain admin claims. Example product: `{"sku":"PRD001","name":"Keyboard","price":1499.00,"stock":50}`. List: `/api/products?page=0&size=10&sort=id&direction=asc&search=Keyboard`. Password reset email is captured by Mailpit; the reset link points to a placeholder frontend, so use the token with the reset API. Strict auth requests share a five-token bucket per IP; allow refill time during manual testing.

## CI and verification

`mvn clean verify` runs unit tests; `mvn clean verify -Pdatabase-it` also runs real PostgreSQL HTTP and persistence tests. GitHub Actions installs both starters from source, verifies demo and builds runtime image. Configure repository variables `API_STARTER_REF` and `AUTH_STARTER_REF` with the tested commit SHAs (default assumes both remote refactor-foundation branches exist). Repositories must be publicly readable for the supplied workflow. Private repositories need separately configured read credentials. Download the executable JAR from the workflow artifact. No publishing or tagging in Phase 8F.

## Deployment boundaries

Default profile disables Swagger and email. Real deployment needs TLS, external secret management, production SMTP/reset URL, database backups, monitoring and trusted proxy configuration. Rate limiting is in-memory per instance. JWT access tokens remain valid until expiry. Mailpit is development-only. Product updates are last-write-wins. Docker base image and dependencies should be pinned/reviewed for releases. No production deployment or registry push is performed by CI.
