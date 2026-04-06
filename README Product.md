# FactuInjaz Product & Services Microservice

Product and Services microservice for the FactuInjaz ERP SaaS platform. Manages products, services, prestations, sales, and a dynamic parametrization engine (custom fields per tenant/industry).

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 25 |
| Framework | Spring Boot 4, Spring Data JPA |
| Database | PostgreSQL (schema-per-tenant) |
| Migration | Flyway |
| Build | Maven |
| API docs | SpringDoc OpenAPI 3 (Swagger UI) |
| Testing | JUnit 5 |

## Project Structure

```
FactuInjaz-product/
├── src/main/java/com/factuinjaz/product/
│   ├── config/           # Multi-tenant config, WebMvcConfigurer
│   ├── controller/       # REST controllers
│   ├── dto/              # Data Transfer Objects
│   ├── entity/           # JPA entities
│   ├── enums/            # Enums (ItemType, ItemStatus, etc.)
│   ├── exception/        # Global exception handler
│   ├── repository/       # Spring Data JPA repositories
│   ├── service/          # Business logic services
│   └── ProductServiceApplication.java
├── src/main/resources/
│   ├── application.yml
│   └── db/migration/     # Flyway SQL migrations
├── docker-compose.yml
├── Dockerfile
└── pom.xml
```

## Prerequisites

- **Java 25** (or compatible JDK)
- **Maven 3.9+**
- **PostgreSQL 17+** (or use Docker Compose)
- **Docker** (optional, for containerized setup)

## Quick Start

### 1. Start PostgreSQL with Docker Compose

```bash
docker-compose up -d postgres
```

### 2. Build the project

```bash
mvn clean install -DskipTests
```

### 3. Run the application

```bash
mvn spring-boot:run
```

The service starts on **http://localhost:8082**.

### 4. Access Swagger UI

Open **http://localhost:8082/swagger-ui.html** to explore the API.

## Full Docker Setup

```bash
docker-compose up --build
```

## Multi-Tenancy

The microservice uses **schema-per-tenant** isolation. Pass the tenant identifier via HTTP header:

```
X-Tenant-ID: tenant_abc
```

If omitted, defaults to the `public` schema.

## API Endpoints

| Resource | Base Path | Operations |
|---|---|---|
| Products | `/api/v1/products` | CRUD, search, filter by status |
| Services | `/api/v1/services` | CRUD, search |
| Categories | `/api/v1/categories` | CRUD, tree view |
| Prestations | `/api/v1/prestations` | CRUD, status transitions |
| Sale Orders | `/api/v1/sale-orders` | CRUD, status transitions |
| Field Definitions | `/api/v1/field-definitions` | CRUD, filter by entity type |

## Parametrization Engine

Each tenant can define custom fields for any entity type (PRODUCT, SERVICE, PRESTATION, SALE_ORDER) via the Field Definitions API. Custom field values are stored using an EAV (Entity-Attribute-Value) pattern with typed columns.

**Supported data types:** STRING, NUMBER, BOOLEAN, DATE, ENUM

### Example: Define a custom field

```json
POST /api/v1/field-definitions
{
  "entityType": "PRODUCT",
  "fieldKey": "origin_country",
  "label": "Country of Origin",
  "dataType": "STRING",
  "required": false,
  "placeholder": "e.g. Morocco"
}
```

### Example: Use custom fields when creating a product

```json
POST /api/v1/products
{
  "code": "PRD-001",
  "name": "Olive Oil 1L",
  "basePrice": 45.00,
  "customFields": {
    "origin_country": "Morocco"
  }
}
```

## Configuration

Key properties in `product-web/src/main/resources/application.yml`:

| Property | Default | Description |
|---|---|---|
| `server.port` | 8082 | HTTP port |
| `spring.datasource.url` | `jdbc:postgresql://localhost:5432/factuinjaz_product` | DB URL |
| `spring.datasource.username` | factuinjaz | DB user |
| `spring.datasource.password` | factuinjaz | DB password |
