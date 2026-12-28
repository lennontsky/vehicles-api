# Vehicles API

[🇧🇷 Português (BR)](./README.md) | 🇺🇸 English

A Java 17 / Spring Boot 3 REST API for registering, querying, and updating vehicles. Includes Flyway database migrations, soft deletes, a brand summary report, OpenAPI/Swagger docs, and real-time USD/BRL price conversion with automatic fallback.

## How it works

- **Architecture & stack:** Java 17, Spring Boot 3.5, Spring Data JPA, MySQL 8, Flyway, and SpringDoc OpenAPI (Swagger) structured in layers (`Controller → Processor → Repository / Service`) with global error handling via `@RestControllerAdvice` and structured SLF4J logging.
- **Currency fallback:** fetches USD/BRL exchange rates from **AwesomeAPI** and automatically falls back to the **Frankfurter API** on errors or empty responses.
- **Security & container:** all credentials live in environment variables (see [`.env.example`](.env.example)), paired with a multi-stage JRE 17 Alpine `Dockerfile` running as a non-root user and a `/actuator/health` healthcheck.
- **Offline tests:** JUnit 5 + Mockito suite runs without a local MySQL instance using in-memory H2 (`MODE=MySQL`).

## Running locally

**With Docker Compose (recommended)** — starts MySQL 8 and the API together:

```bash
git clone https://github.com/lennontsky/vehicles-api.git
cd vehicles-api
cp .env.example .env    # set your local credentials
docker compose up --build
```

**With Maven Wrapper** — with MySQL 8 running and environment variables set (`DB_URL`, `DB_USER`, `DB_PASSWORD`, and optionally `AWESOME_API_KEY`):

```bash
./mvnw spring-boot:run
```

Once running on `:8080`:
- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- Health check: `http://localhost:8080/actuator/health`
- Automated tests: `./mvnw test`

## Endpoints

| Method | Route | Description |
| :--- | :--- | :--- |
| `GET` | `/veiculos` | List vehicles with pagination and optional `valorMinimo` / `valorMaximo` filters |
| `GET` | `/veiculos/{id}` | Get vehicle details by ID |
| `GET` | `/veiculos/relatorios/por-marca` | Vehicle count grouped by brand |
| `POST` | `/veiculos` | Create a vehicle (`201 Created` with `Location: /veiculos/{id}`) |
| `PUT` | `/veiculos/{id}` | Replace all fields of an existing vehicle |
| `PATCH` | `/veiculos` | Partially update mileage, status, price, and currency |
| `DELETE` | `/veiculos/{id}` | Soft-delete a vehicle (`ativo = false`, `204 No Content`) |

Example request:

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

## Planned enhancements

- Role-based access control (RBAC) with Spring Security and JWT.
- Additional listing filters by color, brand, and manufacturing year.
- Caching and circuit breaking for exchange-rate lookups.
- Integration tests against MySQL using Testcontainers.
