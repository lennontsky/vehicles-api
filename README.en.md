# Vehicles API — Resilient Spring Boot 3 REST Service

[🇧🇷 Português (BR)](README.md) | **🇺🇸 English**

A production-oriented Spring Boot 3 REST API for vehicle inventory management featuring layered architecture, database schema versioning with Flyway, soft deletes, brand aggregation reports, OpenAPI/Swagger documentation, and real-time USD/BRL currency conversion with automatic provider fallback.

## Highlights

- **Resilient Currency Conversion:** Queries AwesomeAPI for real-time USD/BRL exchange rates and automatically falls back to the Frankfurter API on errors or empty responses.
- **Security Hardening:** All credentials and API keys are externalized via environment variables (no hardcoded secrets, `.env.example` template provided, structured SLF4J logging without exposing query tokens).
- **Clean Containerization:** Multi-stage Docker build producing a minimal JRE 17 Alpine image running as a non-root user with `/actuator/health` healthchecks.
- **CI Automation:** GitHub Actions workflow running tests and packaging on every push and pull request with least-privilege permissions (`contents: read`).
- **Isolated Testing:** Automated test suite runs offline using an in-memory H2 database (`MODE=MySQL`).

## Architecture

```mermaid
flowchart LR
    Client["HTTP Client / Swagger UI"] --> Controller["VeiculosController"]
    Controller --> Processor["VeiculoProcessor"]
    Processor --> Repository["VeiculoRepository"]
    Processor --> Service["ConversorMoedaService"]
    Controller -.-> Handler["VeiculosHandler (@RestControllerAdvice)"]
    Repository --> DB[("MySQL 8.0 (Flyway)")]

    Service -->|"Primary (USD-BRL)"| AwesomeAPI["AwesomeAPI"]
    AwesomeAPI -.->|"Error / empty bid fallback"| Frankfurter["Frankfurter API"]
```

## Tech Stack

- **Language & Runtime:** Java 17 (Eclipse Temurin)
- **Framework:** Spring Boot 3.5.8 (`spring-boot-starter-web`, `spring-boot-starter-data-jpa`, `spring-boot-starter-validation`, `spring-boot-starter-actuator`)
- **Database & Migrations:** MySQL 8.0 (`mysql-connector-j`), Flyway (`flyway-core`, `flyway-mysql`)
- **Testing:** JUnit 5, Mockito, Spring Boot Test (`spring-boot-starter-test`), H2 2.3.232 (`test` scope)
- **API Documentation:** SpringDoc OpenAPI Starter WebMVC UI `2.8.14` (OpenAPI 3.1 + custom dark theme CSS)
- **Developer Tooling:** Maven Wrapper (Maven 3.9.11), Lombok
- **Containers & CI:** Docker (multi-stage Alpine, non-root), Docker Compose, GitHub Actions

## Environment Variables

Copy `.env.example` to `.env` and set your own local values before running the application:

```bash
cp .env.example .env
```

| Variable | Description | Default |
|---|---|---|
| `MYSQL_DATABASE` | MySQL database name | `vehicles_api` |
| `MYSQL_ROOT_PASSWORD` | MySQL root password (Docker Compose) | *(required for Compose)* |
| `DB_URL` | JDBC connection URL | `jdbc:mysql://localhost:3306/vehicles_api` |
| `DB_USER` | Database username | `root` |
| `DB_PASSWORD` | Database password | *(empty)* |
| `AWESOME_API_KEY` | Optional AwesomeAPI token (falls back to Frankfurter if unset/unavailable) | *(empty)* |
| `APP_PORT` | Host port mapped to container port `8080` (Docker Compose) | `8080` |
| `JPA_SHOW_SQL` | Enable SQL logging (`true`/`false`) | `false` |

## Running Locally

### Option 1: Docker Compose (Recommended)

Starts both MySQL 8.0 and the API with healthchecks and automatic Flyway migrations:

```bash
cp .env.example .env
# Edit .env with your local credentials
docker compose up --build
```

Stop and remove containers:

```bash
docker compose down
```

### Option 2: Maven Wrapper

Ensure a MySQL 8.0 server is running and export your environment variables:

```bash
export DB_URL=jdbc:mysql://localhost:3306/vehicles_api
export DB_USER=vehicles_user
export DB_PASSWORD=your_local_password
export AWESOME_API_KEY=your_optional_token

./mvnw spring-boot:run
```

On Windows PowerShell:

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/vehicles_api"
$env:DB_USER = "vehicles_user"
$env:DB_PASSWORD = "your_local_password"
.\mvnw.cmd spring-boot:run
```

## API Endpoints

Once running, the service is available at `http://localhost:8080`:

- **Swagger UI:** `http://localhost:8080/swagger-ui/index.html`
- **OpenAPI Spec:** `http://localhost:8080/v3/api-docs`
- **Health Check:** `http://localhost:8080/actuator/health`

| Method | Path | Description |
|---|---|---|
| `GET` | `/veiculos` | List vehicles with pagination and optional `valorMinimo` / `valorMaximo` filters |
| `GET` | `/veiculos/{id}` | Retrieve vehicle details by ID (`404` if not found) |
| `GET` | `/veiculos/relatorios/por-marca` | Aggregated count of vehicles grouped by brand |
| `POST` | `/veiculos` | Create a new vehicle (`201 Created` with `Location: /veiculos/{id}`) |
| `PUT` | `/veiculos/{id}` | Fully update an existing vehicle by path ID |
| `PATCH` | `/veiculos` | Partially update mileage, status, price, and currency |
| `DELETE` | `/veiculos/{id}` | Soft-delete a vehicle (`ativo = false`, `204 No Content`) |

### Example Request (`POST /veiculos`)

```bash
curl -i -X POST http://localhost:8080/veiculos \
  -H "Content-Type: application/json" \
  -d '{
    "placa": "ABC1D23",
    "chassi": "9BWZZZ377VT004251",
    "modelo": "Civic",
    "marca": "Honda",
    "ano": 2024,
    "kilometragem": 15000,
    "tipo": "CARRO",
    "preco": 120000.00,
    "moeda": "BRL"
  }'
```

## Running Tests

Tests run completely offline using an embedded H2 database (`MODE=MySQL`) configured in `src/test/resources/application.properties`:

```bash
./mvnw test
```

Package the application JAR:

```bash
./mvnw package -DskipTests
```

## Planned / Future Enhancements

- Role-Based Access Control (RBAC — `ADMIN` / `USER`) using Spring Security and JWT.
- Extended query filtering by color, brand, and manufacturing year.
- In-memory caching and circuit breaking (e.g., Resilience4j) for exchange-rate lookups.
- Dedicated integration test suite against MySQL using Testcontainers.
