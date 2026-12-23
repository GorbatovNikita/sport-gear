# SportGear Booking

REST API service for booking physical sports equipment, built with Kotlin, Spring Boot, and PostgreSQL.

## Tech Stack

- Kotlin, Java 21
- Spring Boot
- PostgreSQL 16
- Spring JDBC (`JdbcClient`)
- Flyway
- Gradle
- Docker Compose
- JUnit 5

## Features

- Create and retrieve bookings.
- List bookings with pagination and status filtering.
- Cancel bookings without deleting their history.
- Allow new bookings after cancellation.
- Idempotent booking creation using `Idempotency-Key`.
- Prevent multiple active bookings for the same equipment.
- Consistent error responses using `application/problem+json`.

## API

Base URL: `http://localhost:8080/api/v1`

| Method | Endpoint | Description |
|---|---|---|
| POST | `/bookings` | Create a booking |
| GET | `/bookings/{id}` | Get a booking |
| GET | `/bookings` | List bookings |
| POST | `/bookings/{id}/cancellations` | Cancel a booking |

List parameters:

- `page` — page number, default `0`.
- `size` — page size, default `10`, maximum `100`.
- `status` — optional `ACTIVE` or `CANCELLED` filter.

Booking creation requires an `Idempotency-Key` header.

## Database and Concurrency

The database contains two main tables: `equipment` and `bookings`.

Flyway manages database migrations using SQL scripts.

A partial unique index guarantees that each equipment item can have at most one active booking:

```sql
CREATE UNIQUE INDEX uq_bookings_active_equipment
ON bookings (equipment_id)
WHERE status = 'ACTIVE';
```

Idempotency keys and request fingerprints are stored in PostgreSQL, ensuring that idempotency is preserved across application restarts.

## Getting Started

### Requirements

- Java 21
- Docker
- Docker Compose

### 1. Configure environment variables

Create `.env` in the project root:

```dotenv
DB_NAME=sportgear
DB_USERNAME=sportgear
DB_PASSWORD=sportgear_dev
DB_PORT=15432
```

### 2. Start PostgreSQL

```bash
docker compose up -d
```

### 3. Run the application

```bash
./gradlew bootRun
```

Flyway automatically applies database migrations on startup.

The API will be available at `http://localhost:8080`.

## Testing

Run tests:

```bash
./gradlew test
```

Build the project:

```bash
./gradlew clean build
```

## Project Structure

```text
src/main/kotlin/com/sportgear/booking/
├── controller/
├── service/
├── repository/
├── model/
├── dto/
└── exception/

src/main/resources/
├── application.yml
└── migration/
```

## License

Educational backend development project.