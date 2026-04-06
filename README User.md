# FactuInjaz User Service

Microservice responsible for **user management, authentication, and authorization** within the FactuInjaz ERP platform.

---

## Tech Stack

| Layer          | Technology                          |
|----------------|-------------------------------------|
| Language       | Java 25                             |
| Framework      | Spring Boot 4.0.0                   |
| Security       | Spring Security 7 + JWT (stateless) |
| Persistence    | Spring Data JPA / Hibernate         |
| Database       | PostgreSQL 15                       |
| Build          | Maven                               |
| Documentation  | SpringDoc OpenAPI (Swagger)         |
| Utilities      | Lombok                              |

---

## Project Structure

```
src/main/java/com/factuinjaz/user/
├── FactuInjazUserApplication.java        # Application entry point
│
├── config/
│   ├── DataSeeder.java                   # Seeds default roles & permissions on startup
│   ├── JwtConfig.java                    # JWT configuration properties (secret, expiration)
│   └── SecurityConfig.java              # Spring Security filter chain, CORS, password encoder
│
├── controller/
│   ├── AuthController.java               # Authentication endpoints (register, login, refresh)
│   └── UserController.java              # User management endpoints (CRUD, roles)
│
├── dto/
│   ├── request/
│   │   ├── LoginRequest.java             # Email + password
│   │   ├── RegisterRequest.java          # First name, last name, email, password
│   │   └── UpdateUserRequest.java        # First name, last name, email (all optional)
│   └── response/
│       ├── AuthResponse.java             # Access token, refresh token, expiresIn, tokenType
│       └── UserResponse.java            # User profile (id, email, name, roles, timestamps)
│
├── entity/
│   ├── Permission.java                   # JPA entity — id, name
│   ├── Role.java                         # JPA entity — id, name, permissions (ManyToMany)
│   └── User.java                        # JPA entity — UUID id, email, password, roles, timestamps
│
├── exception/
│   ├── BadRequestException.java          # 400 — invalid input
│   ├── ResourceNotFoundException.java    # 404 — entity not found
│   ├── UnauthorizedException.java        # 401 — authentication failure
│   └── GlobalExceptionHandler.java      # Centralized @RestControllerAdvice error handling
│
├── mapper/
│   └── UserMapper.java                  # Entity ↔ DTO conversion
│
├── repository/
│   ├── PermissionRepository.java         # Spring Data JPA repository
│   ├── RoleRepository.java              # Spring Data JPA repository
│   └── UserRepository.java             # Spring Data JPA repository
│
├── security/
│   ├── CustomUserDetailsService.java     # Loads user from DB for Spring Security
│   ├── JwtAuthenticationFilter.java      # OncePerRequestFilter — extracts & validates JWT
│   ├── JwtTokenProvider.java            # Generates & parses JWT tokens (HMAC-SHA)
│   └── UserSecurity.java               # Custom SpEL bean for @PreAuthorize ownership checks
│
└── service/
    ├── AuthService.java                  # Register, login, refresh token logic
    └── UserService.java                 # CRUD, role assignment, enable/disable
```

---

## Database Schema

### Tables

**`users`**
| Column       | Type          | Constraints                    |
|--------------|---------------|--------------------------------|
| id           | UUID          | PK, auto-generated             |
| email        | VARCHAR       | UNIQUE, NOT NULL                |
| password     | VARCHAR       | NOT NULL (BCrypt hashed)        |
| first_name   | VARCHAR       | NOT NULL                        |
| last_name    | VARCHAR       | NOT NULL                        |
| enabled      | BOOLEAN       | NOT NULL, default `true`        |
| created_at   | TIMESTAMP     | Auto-set on creation            |
| updated_at   | TIMESTAMP     | Auto-set on update              |

**`roles`**
| Column | Type    | Constraints        |
|--------|---------|--------------------|
| id     | BIGINT  | PK, auto-generated |
| name   | VARCHAR | UNIQUE, NOT NULL   |

**`permissions`**
| Column | Type    | Constraints        |
|--------|---------|--------------------|
| id     | BIGINT  | PK, auto-generated |
| name   | VARCHAR | UNIQUE, NOT NULL   |

### Join Tables

- **`user_roles`** — `user_id` (FK → users) ↔ `role_id` (FK → roles)
- **`role_permissions`** — `role_id` (FK → roles) ↔ `permission_id` (FK → permissions)

### Seeded Data (on first startup)

| Roles          | Permissions                                  |
|----------------|----------------------------------------------|
| `ROLE_USER`    | `USER_READ`                                  |
| `ROLE_MANAGER` | `USER_READ`, `USER_WRITE`                    |
| `ROLE_ADMIN`   | `USER_READ`, `USER_WRITE`, `USER_DELETE`, `ROLE_MANAGE` |

---

## API Reference

**Base URL:** `http://localhost:8081`

### Authentication — `/api/v1/auth`

All auth endpoints are **public** (no token required).

#### `POST /api/v1/auth/register`

Register a new user. The user is automatically assigned `ROLE_USER`.

**Request Body:**
```json
{
  "firstName": "John",
  "lastName": "Doe",
  "email": "john.doe@example.com",
  "password": "password123"
}
```

| Field      | Type   | Validation                         |
|------------|--------|------------------------------------|
| firstName  | String | Required                           |
| lastName   | String | Required                           |
| email      | String | Required, valid email format       |
| password   | String | Required, min 8 characters         |

**Response:** `201 Created`
```json
{
  "accessToken": "eyJhbGciOiJIUzM4NC...",
  "refreshToken": "eyJhbGciOiJIUzM4NC...",
  "expiresIn": 900000,
  "tokenType": "Bearer"
}
```

---

#### `POST /api/v1/auth/login`

Authenticate with email and password.

**Request Body:**
```json
{
  "email": "john.doe@example.com",
  "password": "password123"
}
```

| Field    | Type   | Validation                   |
|----------|--------|------------------------------|
| email    | String | Required, valid email format |
| password | String | Required                     |

**Response:** `200 OK`
```json
{
  "accessToken": "eyJhbGciOiJIUzM4NC...",
  "refreshToken": "eyJhbGciOiJIUzM4NC...",
  "expiresIn": 900000,
  "tokenType": "Bearer"
}
```

---

#### `POST /api/v1/auth/refresh`

Exchange a valid refresh token for a new token pair.

**Request Body:**
```json
{
  "refreshToken": "eyJhbGciOiJIUzM4NC..."
}
```

**Response:** `200 OK`
```json
{
  "accessToken": "eyJhbGciOiJIUzM4NC...",
  "refreshToken": "eyJhbGciOiJIUzM4NC...",
  "expiresIn": 900000,
  "tokenType": "Bearer"
}
```

---

### User Management — `/api/v1/users`

All endpoints require a valid JWT in the `Authorization` header:
```
Authorization: Bearer <accessToken>
```

#### `GET /api/v1/users/me`

Get the current authenticated user's profile.

**Access:** Any authenticated user

**Response:** `200 OK`
```json
{
  "id": "a1b2c3d4-...",
  "email": "john.doe@example.com",
  "firstName": "John",
  "lastName": "Doe",
  "enabled": true,
  "roles": ["ROLE_USER"],
  "createdAt": "2026-04-05T22:12:22Z",
  "updatedAt": "2026-04-05T22:12:22Z"
}
```

---

#### `GET /api/v1/users`

List all users (paginated).

**Access:** `ROLE_ADMIN` only

**Query Parameters:**
| Param  | Type | Default | Description            |
|--------|------|---------|------------------------|
| page   | int  | 0       | Page number (0-indexed) |
| size   | int  | 20      | Page size               |
| sort   | str  | —       | Sort field (e.g. `email,asc`) |

**Response:** `200 OK` — Spring `Page<UserResponse>`
```json
{
  "content": [ { ... }, { ... } ],
  "totalElements": 42,
  "totalPages": 3,
  "number": 0,
  "size": 20
}
```

---

#### `GET /api/v1/users/{id}`

Get a user by UUID.

**Access:** `ROLE_ADMIN` or the user themselves (ownership check)

**Response:** `200 OK` — `UserResponse`

---

#### `PUT /api/v1/users/{id}`

Update a user's profile. All fields are optional.

**Access:** `ROLE_ADMIN` or the user themselves (ownership check)

**Request Body:**
```json
{
  "firstName": "Jane",
  "lastName": "Doe",
  "email": "jane.doe@example.com"
}
```

| Field     | Type   | Validation             |
|-----------|--------|------------------------|
| firstName | String | Optional               |
| lastName  | String | Optional               |
| email     | String | Optional, valid email  |

**Response:** `200 OK` — `UserResponse`

---

#### `DELETE /api/v1/users/{id}`

Delete a user.

**Access:** `ROLE_ADMIN` only

**Response:** `204 No Content`

---

#### `PUT /api/v1/users/{id}/roles`

Assign roles to a user. Replaces all existing roles.

**Access:** `ROLE_ADMIN` only

**Request Body:**
```json
["ROLE_USER", "ROLE_MANAGER"]
```

**Response:** `200 OK` — `UserResponse`

---

### Swagger / OpenAPI

| Resource    | URL                                      |
|-------------|------------------------------------------|
| Swagger UI  | `http://localhost:8081/swagger-ui.html`  |
| OpenAPI JSON| `http://localhost:8081/api-docs`          |

---

## Error Responses

All error responses follow a consistent format:

```json
{
  "timestamp": "2026-04-05T22:15:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Email is already registered"
}
```

| HTTP Status | Exception                    | When                                  |
|-------------|------------------------------|---------------------------------------|
| 400         | `BadRequestException`        | Invalid input, duplicate email, etc.  |
| 401         | `UnauthorizedException`      | Invalid credentials or expired token  |
| 404         | `ResourceNotFoundException`  | User or role not found                |
| 403         | Access Denied                | Insufficient permissions              |

---

## Security Architecture

```
Client Request
     │
     ▼
┌─────────────────────────┐
│  JwtAuthenticationFilter │  ← Extracts token from Authorization header
│                         │  ← Validates token signature & expiration
│                         │  ← Sets SecurityContext with UserDetails
└────────────┬────────────┘
             │
             ▼
┌─────────────────────────┐
│  SecurityFilterChain     │  ← /api/v1/auth/** → permitAll
│                         │  ← /swagger-ui/** → permitAll
│                         │  ← everything else → authenticated
└────────────┬────────────┘
             │
             ▼
┌─────────────────────────┐
│  @PreAuthorize           │  ← hasRole('ADMIN')
│  Method Security         │  ← @userSecurity.isOwner(auth, id)
└─────────────────────────┘
```

**JWT Details:**
- Algorithm: HMAC-SHA384
- Access token lifetime: **15 minutes** (900,000 ms)
- Refresh token lifetime: **7 days** (604,800,000 ms)
- Token type: `Bearer`
- Password encoding: BCrypt

---

## Getting Started

### Prerequisites

- **Java 25** — `JAVA_HOME` must point to JDK 25
- **Maven 3.9+**
- **PostgreSQL 15+** (native or Docker)

### 1. Start PostgreSQL

```bash
# Using Docker
docker run -d --name postgres -e POSTGRES_PASSWORD=postgres -p 5432:5432 postgres:15

# Create the database
docker exec postgres psql -U postgres -c "CREATE DATABASE factuinjaz_user;"
```

### 2. Build & Run

```bash
# Compile
mvn compile

# Run
mvn spring-boot:run
```

The service starts on **http://localhost:8081**.

### 3. Quick Test

```bash
# Register a user
curl -X POST http://localhost:8081/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{"firstName":"Admin","lastName":"User","email":"admin@factuinjaz.com","password":"password123"}'

# Login
curl -X POST http://localhost:8081/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@factuinjaz.com","password":"password123"}'

# Get current user (replace <TOKEN> with the accessToken from login response)
curl http://localhost:8081/api/v1/users/me \
  -H "Authorization: Bearer <TOKEN>"
```

---

## Configuration

All configuration is in `src/main/resources/application.yml`:

| Property                              | Default                  | Description                  |
|---------------------------------------|--------------------------|------------------------------|
| `server.port`                         | `8081`                   | HTTP server port             |
| `spring.datasource.url`              | `jdbc:postgresql://localhost:5432/factuinjaz_user` | DB connection URL |
| `spring.datasource.username`         | `postgres`               | DB username                  |
| `spring.datasource.password`         | `postgres`               | DB password                  |
| `spring.jpa.hibernate.ddl-auto`      | `update`                 | Schema auto-update strategy  |
| `app.jwt.secret`                     | (base64 key)             | HMAC signing key             |
| `app.jwt.access-token-expiration-ms` | `900000`                 | Access token TTL (ms)        |
| `app.jwt.refresh-token-expiration-ms`| `604800000`              | Refresh token TTL (ms)       |

### CORS

Allowed origin: `http://localhost:4200` (Angular dev server).
Configured in `SecurityConfig.java`.

---

## Testing

A test profile using **H2 in-memory database** is available:

```bash
mvn test -Dspring.profiles.active=test
```

Test configuration: `src/test/resources/application-test.yml`
