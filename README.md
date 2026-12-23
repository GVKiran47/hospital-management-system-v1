# Hospital Management System

Spring Boot REST API for managing doctors, patients, departments, insurance policies, and appointments with PostgreSQL and stateless JWT authentication.

## Tech Stack

- Java 17+ (Docker image runs on Temurin 21)
- Spring Boot 4.0.1 (`webmvc`, `data-jpa`, `security`)
- PostgreSQL
- JJWT (`0.12.6`)
- ModelMapper (`3.2.2`) & Lombok

## Project Structure

```text
src/main/java/com/project/hospitalmanagementsystem/
├── config/       # ModelMapper, PasswordEncoder, AuthenticationManager
├── controller/   # REST controllers (auth, public, patient, doctor, admin)
├── dto/          # Request/response DTOs
├── entity/       # JPA entities (User, Patient, Doctor, Department, Insurance, Appointment)
│   └── type/     # Enums (RoleType, PermissionType, BloodGroupType, AuthProviderType)
├── error/        # ApiError & GlobalExceptionHandler
├── repository/   # Spring Data JPA repositories
├── security/     # JWT filter, AuthService, AuthUtil, CustomUserDetailsService, WebSecurityConfig
└── service/      # Business logic layer
```

## Configuration

Copy `.env.example` or set these environment variables before starting the application:

| Variable | Required | Default | Description |
| --- | --- | --- | --- |
| `DB_URL` | No | `jdbc:postgresql://localhost:5432/hospitalDB` | PostgreSQL JDBC URL |
| `DB_USERNAME` | No | `postgres` | Database username |
| `DB_PASSWORD` | Yes | — | Database password |
| `JWT_SECRET_KEY` | Yes | — | HMAC signing secret (at least 32 characters) |
| `JPA_DDL_AUTO` | No | `update` | Hibernate schema management mode |
| `JPA_SHOW_SQL` | No | `false` | Log SQL statements |
| `SQL_INIT_MODE` | No | `never` | Set to `always` to load sample seed data from `data.sql` |

> `data.sql` contains placeholder sample accounts (`admin`, `rahul`, `ananya`, `vikram`, `priya`, `kiran`) using idempotent inserts (no `TRUNCATE`). Replace the password hashes before any non-local use.

## Run Locally

```bash
# PowerShell
$env:DB_PASSWORD="your-postgres-password"
$env:JWT_SECRET_KEY="replace-with-a-strong-secret-at-least-32-chars"
.\mvnw.cmd spring-boot:run
```

```bash
# macOS / Linux
export DB_PASSWORD="your-postgres-password"
export JWT_SECRET_KEY="replace-with-a-strong-secret-at-least-32-chars"
./mvnw spring-boot:run
```

## Run Tests

Unit tests run without PostgreSQL:

```bash
./mvnw test
```

The Spring context load test (`HospitalManagementSystemApplicationTests`) runs automatically when `DB_URL` is set in the environment.

## Build & Run with Docker

The `Dockerfile` uses a multi-stage build (no pre-built JAR required):

```bash
docker build -t hospital-management-system .
docker run -p 8080:8080 \
  -e DB_URL="jdbc:postgresql://host.docker.internal:5432/hospitalDB" \
  -e DB_USERNAME="postgres" \
  -e DB_PASSWORD="your-postgres-password" \
  -e JWT_SECRET_KEY="replace-with-a-strong-secret-at-least-32-chars" \
  hospital-management-system
```

## API Endpoints & Access Control

| Method | Endpoint | Access | Description |
| --- | --- | --- | --- |
| `POST` | `/auth/signup` | Public | Register a new user (`ROLE_PATIENT`) |
| `POST` | `/auth/login` | Public | Authenticate and receive a JWT (10 min expiry) |
| `GET` | `/public/doctors` | Public | List all doctors |
| `GET` | `/patients/profile` | `PATIENT`, `ADMIN` | Get the authenticated patient's profile |
| `POST` | `/patients/appointments` | `PATIENT`, `ADMIN` | Create a new appointment |
| `GET` | `/doctors/appointments` | `DOCTOR`, `ADMIN` | Get appointments for the authenticated doctor |
| `GET` | `/admin/patients` | `ADMIN` | Paginated list of patients (`page`, `size`) |
| `POST` | `/admin/onBoardNewDoctor` | `ADMIN` | Promote an existing user to `DOCTOR` |

Send the JWT in the `Authorization` header for protected routes:

```http
Authorization: Bearer <token>
```

> Note: `POST /auth/signup` creates the `app_user` account with `ROLE_PATIENT`. Creating the linked `patient` profile record is not yet exposed as an endpoint.
