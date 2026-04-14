# ConciAIrge Backend

Spring Boot backend for apartment listings, booking, payments, AI features, notifications, admin tools, and scraping.

## New Device Setup (End-to-End)

### 1. Install prerequisites
- Java 21
- Maven 3.9+
- Docker Desktop (or Docker Engine + Compose)
- Git

### 2. Clone and open
```bash
git clone <your-repo-url>
cd ConciAIrge
```

### 3. Start required services
```bash
docker compose up -d postgres rabbitmq mailhog
```

Optional check:
```bash
docker compose ps
```

### 4. Configure local profile
Edit `src/main/resources/application-local.yml` if needed:
- PostgreSQL host/port/user/password
- RabbitMQ host/port/user/password
- JWT secret
- OAuth/PayPal/Mail/OpenAI keys (optional for local API smoke tests)

Notes:
- Run with profile `local`.
- Liquibase migrations execute automatically at startup.

### 5. Build
```bash
mvn clean compile
```

### 6. Run application
```bash
mvn spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=local"
```

App URLs:
- `http://localhost:8080`
- Swagger UI: `http://localhost:8080/swagger-ui.html`

### 7. Validate quickly
1. Open Swagger UI.
2. Run `POST /api/v1/auth/register` and `POST /api/v1/auth/login`.
3. Run Postman collection `postman/ConciAIrge.postman_collection.json` with local env.

## Troubleshooting (short)

- Port already in use:
  - Stop process using `8080`, `5432`, `5672`, or `8025`.

- Database migration issues:
  - Check services: `docker compose ps`
  - Restart DB: `docker compose restart postgres`
  - Restart app.

- RabbitMQ auth/health warnings:
  - Verify local profile credentials match Docker compose credentials.

- Scraper SSL with demo URL:
  - `example.com` now uses fallback demo import data for local testing.

## Common Commands
```bash
# Build
mvn clean compile

# Tests
mvn test

# Stop infra
docker compose down

# Full reset (remove volumes/data)
docker compose down -v
```
