# Factu-Injaz — Society Service

Microservice for managing **Society configuration**, **Clients**, and **Suppliers** as part of the Factu-Injaz ERP platform for small and medium enterprises.

---

## Tech Stack

| Layer          | Technology                          |
|----------------|-------------------------------------|
| Language       | Java 25                             |
| Framework      | Spring Boot 3.4.4, Spring Data JPA  |
| Database       | PostgreSQL 17                       |
| ORM            | Spring Data JPA / Hibernate         |
| Migrations     | Flyway                              |
| Mapping        | MapStruct                           |
| Documentation  | SpringDoc OpenAPI (Swagger)         |
| Build          | Maven                               |
| Container      | Docker / Docker Compose             |
| Testing        | JUnit 5                             |

---

## Project Structure

```
src/main/java/com/factuinjaz/society/
├── SocietyServiceApplication.java    # Application entry point
│
├── config/
│   ├── OpenApiConfig.java            # Swagger / OpenAPI metadata
│   └── WebConfig.java                # CORS, tenant interceptor registration
│
├── controller/
│   ├── SocietyController.java        # Society configuration endpoints
│   ├── ClientController.java         # Client management endpoints
│   └── SupplierController.java       # Supplier management endpoints
│
├── dto/
│   ├── SocietyRequest.java           # Society create/update payload
│   ├── SocietyResponse.java          # Society response payload
│   ├── ClientRequest.java            # Client create/update payload
│   ├── ClientResponse.java           # Client response payload
│   ├── SupplierRequest.java          # Supplier create/update payload
│   └── SupplierResponse.java         # Supplier response payload
│
├── entity/
│   ├── Society.java                  # JPA entity — UUID id, Moroccan business fields
│   ├── Client.java                   # JPA entity — UUID id, contact, bank info, soft-delete
│   └── Supplier.java                 # JPA entity — UUID id, contact, bank info, soft-delete
│
├── exception/
│   ├── BadRequestException.java      # 400 — invalid input
│   ├── ResourceNotFoundException.java # 404 — entity not found
│   ├── ErrorResponse.java            # Standardized error DTO
│   └── GlobalExceptionHandler.java   # Centralized @RestControllerAdvice error handling
│
├── mapper/
│   ├── SocietyMapper.java            # MapStruct: Society ↔ DTO
│   ├── ClientMapper.java             # MapStruct: Client ↔ DTO
│   └── SupplierMapper.java           # MapStruct: Supplier ↔ DTO
│
├── repository/
│   ├── SocietyRepository.java        # Spring Data JPA repository
│   ├── ClientRepository.java         # Spring Data JPA repository (search, active filter)
│   └── SupplierRepository.java       # Spring Data JPA repository (search, active filter)
│
├── service/
│   ├── SocietyService.java           # Society CRUD logic
│   ├── ClientService.java            # Client CRUD + soft-delete logic
│   └── SupplierService.java          # Supplier CRUD + soft-delete logic
│
└── tenant/
    ├── TenantContext.java             # ThreadLocal tenant holder
    ├── TenantInterceptor.java         # Extracts X-Tenant-ID from request header
    ├── TenantIdentifierResolver.java  # Hibernate tenant identifier resolver
    └── TenantConnectionProvider.java  # Hibernate multi-tenant connection provider
```

---

## Database Schema

### Tables

**`society`**
| Column             | Type           | Constraints                    |
|--------------------|----------------|--------------------------------|
| id                 | UUID           | PK, auto-generated             |
| name               | VARCHAR(255)   | NOT NULL                       |
| address            | VARCHAR(500)   |                                |
| city               | VARCHAR(100)   |                                |
| postal_code        | VARCHAR(20)    |                                |
| country            | VARCHAR(100)   |                                |
| phone              | VARCHAR(50)    |                                |
| fax                | VARCHAR(50)    |                                |
| email              | VARCHAR(255)   |                                |
| website            | VARCHAR(255)   |                                |
| ice                | VARCHAR(50)    | UNIQUE                         |
| identifiant_fiscal | VARCHAR(50)    |                                |
| registre_commerce  | VARCHAR(50)    |                                |
| cnss               | VARCHAR(50)    |                                |
| patente            | VARCHAR(50)    |                                |
| capital_social     | NUMERIC(15,2)  |                                |
| forme_juridique    | VARCHAR(50)    |                                |
| logo_url           | VARCHAR(500)   |                                |
| created_at         | TIMESTAMPTZ    | Auto-set on creation           |
| updated_at         | TIMESTAMPTZ    | Auto-set on update             |

**`client`**
| Column             | Type           | Constraints                    |
|--------------------|----------------|--------------------------------|
| id                 | UUID           | PK, auto-generated             |
| name               | VARCHAR(255)   | NOT NULL                       |
| address            | VARCHAR(500)   |                                |
| city               | VARCHAR(100)   |                                |
| postal_code        | VARCHAR(20)    |                                |
| country            | VARCHAR(100)   |                                |
| phone              | VARCHAR(50)    |                                |
| fax                | VARCHAR(50)    |                                |
| email              | VARCHAR(255)   |                                |
| ice                | VARCHAR(50)    |                                |
| identifiant_fiscal | VARCHAR(50)    |                                |
| registre_commerce  | VARCHAR(50)    |                                |
| contact_person     | VARCHAR(255)   |                                |
| contact_phone      | VARCHAR(50)    |                                |
| bank_name          | VARCHAR(255)   |                                |
| rib                | VARCHAR(50)    |                                |
| notes              | TEXT           |                                |
| active             | BOOLEAN        | NOT NULL, default `true`       |
| created_at         | TIMESTAMPTZ    | Auto-set on creation           |
| updated_at         | TIMESTAMPTZ    | Auto-set on update             |

**`supplier`** — Same schema as `client`.

---

## Prerequisites

- **Java 25** — `JAVA_HOME` must point to JDK 25
- **Maven 3.9+**
- **Docker** & **Docker Compose** (for containerized run)
- **PostgreSQL 17+** (if running locally without Docker)

---

## Getting Started

### Run with Docker Compose (recommended)

```bash
docker-compose up --build
```

The API will be available at `http://localhost:8083`.

### Run Locally with Maven

1. Start a PostgreSQL instance (default config: `localhost:5432`, db `factuinjaz_society`, user/pass `postgres/postgres`).

2. Build the project:
```bash
mvn clean install -DskipTests
```

3. Run the application:
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

The service starts on **http://localhost:8083**.

### Quick Test

```bash
# Create or update society
curl -X PUT http://localhost:8083/api/v1/society \
  -H "Content-Type: application/json" \
  -H "X-Tenant-ID: public" \
  -d '{"name":"My Company SARL","ice":"001234567890123","email":"contact@mycompany.ma"}'

# Get society info
curl http://localhost:8083/api/v1/society \
  -H "X-Tenant-ID: public"

# Create a client
curl -X POST http://localhost:8083/api/v1/clients \
  -H "Content-Type: application/json" \
  -H "X-Tenant-ID: public" \
  -d '{"name":"Client ABC","email":"abc@client.ma","city":"Casablanca"}'

# List clients (paginated)
curl "http://localhost:8083/api/v1/clients?page=0&size=20" \
  -H "X-Tenant-ID: public"

# Create a supplier
curl -X POST http://localhost:8083/api/v1/suppliers \
  -H "Content-Type: application/json" \
  -H "X-Tenant-ID: public" \
  -d '{"name":"Supplier XYZ","email":"xyz@supplier.ma","city":"Rabat"}'
```

---

## API Documentation

### Swagger / OpenAPI

| Resource     | URL                                     |
|--------------|-----------------------------------------|
| Swagger UI   | `http://localhost:8083/swagger-ui.html` |
| OpenAPI JSON | `http://localhost:8083/api-docs`        |

---

## API Endpoints

### Society — `/api/v1/society`

| Method | Endpoint          | Description                |
|--------|-------------------|----------------------------|
| GET    | `/api/v1/society` | Get society information    |
| PUT    | `/api/v1/society` | Create or update society   |

### Clients — `/api/v1/clients`

| Method | Endpoint               | Description                              |
|--------|------------------------|------------------------------------------|
| GET    | `/api/v1/clients`      | List clients (paginated, `?search=`)     |
| GET    | `/api/v1/clients/{id}` | Get client by ID                         |
| POST   | `/api/v1/clients`      | Create a client                          |
| PUT    | `/api/v1/clients/{id}` | Update a client                          |
| DELETE | `/api/v1/clients/{id}` | Soft-delete a client                     |

**Query Parameters (GET list):**
| Param  | Type | Default | Description               |
|--------|------|---------|---------------------------|
| search | str  | —       | Filter by name (contains) |
| page   | int  | 0       | Page number (0-indexed)   |
| size   | int  | 20      | Page size                 |
| sort   | str  | —       | Sort field (e.g. `name,asc`) |

### Suppliers — `/api/v1/suppliers`

| Method | Endpoint                  | Description                              |
|--------|---------------------------|------------------------------------------|
| GET    | `/api/v1/suppliers`       | List suppliers (paginated, `?search=`)   |
| GET    | `/api/v1/suppliers/{id}`  | Get supplier by ID                       |
| POST   | `/api/v1/suppliers`       | Create a supplier                        |
| PUT    | `/api/v1/suppliers/{id}`  | Update a supplier                        |
| DELETE | `/api/v1/suppliers/{id}`  | Soft-delete a supplier                   |

**Query Parameters (GET list):** Same as Clients.

---

## Error Responses

All error responses follow a consistent format (shared across all Factu-Injaz microservices):

```json
{
  "timestamp": "2026-04-06T10:15:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "errors": {
    "name": "Client name is required"
  }
}
```

| HTTP Status | Exception                    | When                                  |
|-------------|------------------------------|---------------------------------------|
| 400         | `BadRequestException`        | Invalid input, business rule violation|
| 400         | Validation Error             | Bean validation failure (field errors)|
| 404         | `ResourceNotFoundException`  | Entity not found by ID                |
| 500         | Internal Server Error        | Unexpected server error               |

---

## Multi-Tenancy

This service uses **schema-per-tenant** multi-tenancy. Pass the tenant identifier via the `X-Tenant-ID` HTTP header:

```
X-Tenant-ID: tenant_abc
```

If omitted, defaults to the `public` schema.

Each tenant's data is isolated in its own PostgreSQL schema. Flyway migrations run against the default schema; tenant schemas must be provisioned separately.

---

## Configuration

All configuration is in `src/main/resources/application.yml`:

| Property                              | Default                  | Description                  |
|---------------------------------------|--------------------------|------------------------------|
| `server.port`                         | `8083`                   | HTTP server port             |
| `spring.datasource.url`              | `jdbc:postgresql://localhost:5432/factuinjaz_society` | DB connection URL |
| `spring.datasource.username`         | `postgres`               | DB username                  |
| `spring.datasource.password`         | `postgres`               | DB password                  |
| `spring.jpa.hibernate.ddl-auto`      | `validate`               | Schema validation (Flyway manages DDL) |

### Environment Variables

| Variable                 | Default              | Description                                       |
|--------------------------|----------------------|---------------------------------------------------|
| `DB_HOST`                | `localhost`          | PostgreSQL host                                   |
| `DB_PORT`                | `5432`               | PostgreSQL port                                   |
| `DB_NAME`                | `factuinjaz_society`  | Database name                                     |
| `DB_USERNAME`            | `postgres`           | Database user                                     |
| `DB_PASSWORD`            | `postgres`           | Database password                                 |
| `SERVER_PORT`            | `8083`               | Application port                                  |
| `SPRING_PROFILES_ACTIVE` | —                    | Active Spring profile (`dev`, `prod`)             |

### CORS

Allowed origin: `http://localhost:4200` (Angular dev server).
Configured in `WebConfig.java`.

---

## Testing

```bash
mvn test
```

---

## Related Microservices

| Service          | Port | Repository                |
|------------------|------|---------------------------|
| **Society**      | 8083 | *(this repo)*             |
| **User**         | 8081 | FactuInjaz-User           |
| **Product**      | 8082 | FactuInjaz-Product        |
