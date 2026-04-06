# Factu-Injaz — Society Service

Microservice for managing **Society configuration**, **Clients**, and **Suppliers** as part of the Factu-Injaz ERP platform for small and medium enterprises.

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Language | Java 21 |
| Framework | Spring Boot 3.4 |
| Database | PostgreSQL 17 |
| ORM | Spring Data JPA / Hibernate |
| Migrations | Flyway |
| Mapping | MapStruct |
| Docs | SpringDoc OpenAPI (Swagger) |
| Build | Maven |
| Container | Docker / Docker Compose |

## Prerequisites

- **Java 21+** (or later)
- **Maven 3.9+**
- **Docker** & **Docker Compose** (for containerized run)
- **PostgreSQL 17** (if running locally without Docker)

## Getting Started

### Run with Docker Compose (recommended)

```bash
docker-compose up --build
```

The API will be available at `http://localhost:8080`.

### Run Locally with Maven

1. Start a PostgreSQL instance (default config: `localhost:5432`, db `factuinjaz_society`, user/pass `postgres/postgres`).

2. Run the application:
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

## API Documentation

Once the application is running, Swagger UI is available at:

- **Swagger UI**: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- **OpenAPI JSON**: [http://localhost:8080/api-docs](http://localhost:8080/api-docs)

## API Endpoints

### Society

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/v1/society` | Get society information |
| PUT | `/api/v1/society` | Create or update society |

### Clients

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/v1/clients` | List clients (paginated, `?search=`) |
| GET | `/api/v1/clients/{id}` | Get client by ID |
| POST | `/api/v1/clients` | Create a client |
| PUT | `/api/v1/clients/{id}` | Update a client |
| DELETE | `/api/v1/clients/{id}` | Soft-delete a client |

### Suppliers

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/v1/suppliers` | List suppliers (paginated, `?search=`) |
| GET | `/api/v1/suppliers/{id}` | Get supplier by ID |
| POST | `/api/v1/suppliers` | Create a supplier |
| PUT | `/api/v1/suppliers/{id}` | Update a supplier |
| DELETE | `/api/v1/suppliers/{id}` | Soft-delete a supplier |

## Multi-Tenancy

This service uses **schema-per-tenant** multi-tenancy. Pass the tenant identifier via the `X-Tenant-ID` HTTP header. If omitted, the `public` schema is used by default.

## Project Structure

```
src/main/java/com/factuinjaz/society/
├── config/          # CORS, OpenAPI, Web config
├── controller/      # REST controllers
├── dto/             # Request/Response DTOs
├── entity/          # JPA entities
├── exception/       # Global exception handler
├── mapper/          # MapStruct mappers
├── repository/      # Spring Data JPA repositories
├── service/         # Business logic
└── tenant/          # Multi-tenancy infrastructure
```

## Environment Variables

| Variable | Default | Description |
|----------|---------|-------------|
| `DB_HOST` | `localhost` | PostgreSQL host |
| `DB_PORT` | `5432` | PostgreSQL port |
| `DB_NAME` | `factuinjaz_society` | Database name |
| `DB_USERNAME` | `postgres` | Database user |
| `DB_PASSWORD` | `postgres` | Database password |
| `SERVER_PORT` | `8080` | Application port |
| `SPRING_PROFILES_ACTIVE` | — | Active Spring profile (`dev`, `prod`) |
