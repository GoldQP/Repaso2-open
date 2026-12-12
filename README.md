# FuelTrack Platform

FuelTrack is a RESTful API developed for Primax to manage the fuel volume available in distribution-center tanks and register customer fuel allocations safely.

The application guarantees that a fuel allocation cannot exceed the available volume, cannot use a different measurement unit, and cannot reserve a tank that already has an active allocation. Concurrent allocations are protected with optimistic locking.

## Author

- Gonzalo
- Student code: `u202315007`

## Technology Stack

- Java 27
- Spring Boot 4.2.0
- Spring Web MVC
- Spring Data JPA
- Jakarta Validation
- MySQL
- Lombok
- Springdoc OpenAPI
- Maven Wrapper

## 1. Prerequisites

Install or configure the following tools before running the application:

- JDK 27
- MySQL Server 8 or later
- MySQL Workbench, optional but recommended
- IntelliJ IDEA or another Java IDE
- Git, optional

Verify the Java installation:

```shell
java -version
```

The project uses the Maven Wrapper, so a global Maven installation is not required.

## 2. Dependency Configuration

The dependencies are declared in `pom.xml`. The main dependencies are:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-jpa</artifactId>
</dependency>

<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-webmvc</artifactId>
</dependency>

<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-validation</artifactId>
</dependency>

<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <scope>runtime</scope>
</dependency>

<dependency>
    <groupId>org.projectlombok</groupId>
    <artifactId>lombok</artifactId>
    <optional>true</optional>
</dependency>

<dependency>
    <groupId>org.springdoc</groupId>
    <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
    <version>3.2.1</version>
</dependency>
```

In IntelliJ IDEA:

1. Open `pom.xml`.
2. Select **Load Maven Changes** when prompted.
3. Enable annotation processing under **Settings > Build, Execution, Deployment > Compiler > Annotation Processors**.
4. Select a JDK 27 SDK for the project and run configuration.

## 3. Spring Profiles

The application separates shared, development, and production configuration.

```text
src/main/resources/
├── application.properties
├── application-dev.properties
└── application-prod.properties
```

### Shared configuration

`application.properties` contains configuration shared by all environments:

- Application name
- Default `dev` profile
- MySQL driver
- JPA naming and time-zone settings
- JSON time zone
- Internationalization
- Virtual threads
- OpenAPI metadata

The default profile is:

```properties
spring.profiles.default=dev
```

### Development profile

`application-dev.properties` uses local defaults and allows every database value to be overridden with environment variables:

```properties
spring.datasource.url=jdbc:mysql://${DATABASE_URL:localhost}:${DATABASE_PORT:3306}/${DATABASE_NAME:fueltrack_supply_os}?createDatabaseIfNotExist=true&serverTimezone=America/Lima&publicKeyRetrieval=true&useSSL=false
spring.datasource.username=${DATABASE_USER:root}
spring.datasource.password=${DATABASE_PASSWORD:}

spring.jpa.show-sql=true
spring.jpa.hibernate.ddl-auto=update
server.port=${PORT:8080}
```

### Production profile

`application-prod.properties` requires database credentials from the runtime environment and validates the existing schema:

```properties
spring.datasource.url=jdbc:mysql://${DATABASE_URL}:${DATABASE_PORT:3306}/${DATABASE_NAME}?createDatabaseIfNotExist=false&serverTimezone=America/Lima&publicKeyRetrieval=true&useSSL=true
spring.datasource.username=${DATABASE_USER}
spring.datasource.password=${DATABASE_PASSWORD}

spring.jpa.show-sql=false
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.open-in-view=false
server.port=${PORT:8080}
```

Never commit a real database password to `application-dev.properties` or `application-prod.properties`.

## 4. Environment Variables

The supported environment variables are:

| Variable | Development default | Purpose |
|---|---|---|
| `DATABASE_URL` | `localhost` | MySQL server host |
| `DATABASE_PORT` | `3306` | MySQL server port |
| `DATABASE_NAME` | `fueltrack_supply_os` | Database schema |
| `DATABASE_USER` | `root` | MySQL user |
| `DATABASE_PASSWORD` | Empty | MySQL password |
| `PORT` | `8080` | HTTP server port |

### Configure variables in IntelliJ IDEA

1. Open **Run > Edit Configurations**.
2. Select `Eb7793u202315007Application`.
3. Find **Environment variables**.
4. Add the required values, for example:

```text
DATABASE_URL=127.0.0.1
DATABASE_PORT=3306
DATABASE_NAME=fueltrack_supply_os
DATABASE_USER=root
DATABASE_PASSWORD=your-local-password
PORT=8080
```

Do not include quotation marks around the values.

### Configure variables in PowerShell

```powershell
$env:DATABASE_URL="127.0.0.1"
$env:DATABASE_PORT="3306"
$env:DATABASE_NAME="fueltrack_supply_os"
$env:DATABASE_USER="root"
$env:DATABASE_PASSWORD="your-local-password"
$env:PORT="8080"
```

These variables apply to processes launched from the same PowerShell session.

### Run with the production profile

Set the active Spring profile before starting the application:

```powershell
$env:SPRING_PROFILES_ACTIVE="prod"
```

Production requires `DATABASE_URL`, `DATABASE_NAME`, `DATABASE_USER`, and `DATABASE_PASSWORD`.

## 5. MySQL Setup

The required schema is:

```text
fueltrack_supply_os
```

The development JDBC URL includes `createDatabaseIfNotExist=true`. The configured MySQL user must have permission to create schemas.

The schema can also be created manually in MySQL Workbench:

```sql
CREATE DATABASE IF NOT EXISTS fueltrack_supply_os
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;
```

After the application starts, JPA creates or updates these tables:

```text
fuel_tanks
fuel_allocations
```

The tables use plural snake-case names. Persistence entities include automatic `created_at` and `updated_at` audit columns. `fuel_tanks` also contains the optimistic-locking `version` column.

## 6. Build and Run

### Windows

```powershell
.\mvnw.cmd clean package
.\mvnw.cmd spring-boot:run
```

### Linux or macOS

```shell
./mvnw clean package
./mvnw spring-boot:run
```

The application starts at:

```text
http://localhost:8080
```

## 7. Automatic Data Seeding

When Spring Boot publishes `ApplicationReadyEvent`, the application checks whether the `fuel_tanks` table is empty. If it is empty, it inserts:

| Tank code | Location | Amount | Unit |
|---|---|---:|---|
| `FT-530001` | `LIM01` | 15000 | `L` |
| `FT-530002` | `LIM02` | 42.5 | `M3` |
| `FT-530003` | `LIM03` | 0 | `L` |
| `FT-530004` | `LIM04` | 7850.75 | `L` |

Identifiers are generated by MySQL and may differ between environments. Retrieve the real IDs through the fuel tanks endpoint.

## 8. API Documentation

With the application running, open:

- Swagger UI: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- Alternative Swagger UI path: [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)
- OpenAPI JSON: [http://localhost:8080/api-docs](http://localhost:8080/api-docs)

## 9. REST Endpoints

### Get all fuel tanks

```http
GET /api/v1/fuel-tanks
```

The endpoint has no request body and returns `200 OK` with every tank. `tankStatus` is calculated and is not persisted.

```json
[
  {
    "id": 1,
    "tankCode": "FT-530001",
    "locationCode": "LIM01",
    "availableVolume": {
      "amount": 15000,
      "unit": "L"
    },
    "activeAllocationId": null,
    "tankStatus": "AVAILABLE"
  }
]
```

### Create a fuel allocation

```http
POST /api/v1/fuel-allocations
Content-Type: application/json
```

Request:

```json
{
  "tankId": 1,
  "customerCode": "MIN583",
  "requestedVolume": {
    "amount": 3250.50,
    "unit": "L"
  },
  "requestedAt": "2026-12-01 07:00:00"
}
```

Successful response: `201 Created`.

```json
{
  "id": 1,
  "tankId": 1,
  "customerCode": "MIN583",
  "requestedVolume": {
    "amount": 3250.50,
    "unit": "L"
  },
  "requestedAt": "2026-12-01 07:00:00",
  "allocationStatus": "PENDING"
}
```

## 10. Error Responses

Errors follow this contract:

```json
{
  "status": 409,
  "message": "Fuel tank is unavailable."
}
```

| HTTP status | Situation |
|---:|---|
| `400` | Invalid data, future date, malformed JSON, or non-positive requested volume |
| `404` | Fuel tank does not exist |
| `409` | Tank unavailable, different volume unit, or concurrency conflict |
| `422` | Insufficient available fuel volume |

Failed requests do not persist allocations or modify tank volume.

## 11. Internationalization

English is the default language. English and Spanish messages are selected using `Accept-Language`:

```http
Accept-Language: en-US
```

```http
Accept-Language: es-PE
```

Message bundles:

```text
messages.properties
messages_en.properties
messages_es.properties
ValidationMessages.properties
ValidationMessages_es.properties
```

## 12. Business Rules

- Tank codes follow `FT-XXXXXX`, where each `X` is a digit.
- Customer codes contain three uppercase letters and three digits.
- Fuel tank volume can be zero but cannot be negative.
- Allocation volume must be strictly positive.
- Supported units are `L` and `M3`.
- Unit conversion is not performed.
- An allocation cannot exceed the tank's available volume.
- A tank is available only when its amount is greater than zero and `activeAllocationId` is `null`.
- New allocations always start in `PENDING` status.
- `requestedAt` cannot be in the future in the `America/Lima` time zone.
- Rejected requests are not persisted.

## 13. Transaction and Concurrency Flow

The allocation flow is executed in one transaction:

1. Find and validate the tank.
2. Create a `PENDING` allocation.
3. Persist the allocation and obtain its generated ID.
4. Register and publish `FuelAllocationCreatedEvent`.
5. Execute the synchronous event handler.
6. Revalidate tank eligibility, unit, and available volume.
7. Subtract the requested volume.
8. Assign `activeAllocationId`.
9. Flush and commit both database operations.
10. Return `201 Created` only after transaction confirmation.

The event handler does not use `@Async`, `REQUIRES_NEW`, or after-commit execution.

`FuelTankPersistenceEntity` uses `@Version`. If two valid requests attempt to allocate the same tank concurrently, only one transaction succeeds. The other request returns `409 Conflict`, and its allocation insert and tank modification are rolled back.

Event idempotency is based on `activeAllocationId`. Reprocessing the same event does not subtract volume twice.

## 14. Architecture

The project follows layered architecture, Domain-Driven Design, and CQRS:

```text
com.fueltrack.supply.platform.u202315007
├── shared
│   ├── domain
│   ├── application
│   ├── infrastructure
│   └── interfaces
└── supply
    ├── domain
    ├── application
    ├── infrastructure
    └── interfaces
```

- `domain`: aggregates, value objects, domain events, repository contracts, and business rules.
- `application`: commands, queries, services, event handlers, and data seeding.
- `infrastructure`: JPA entities, Spring Data repositories, persistence assemblers, and repository adapters.
- `interfaces`: REST controllers, resources, and transformation assemblers.

`FuelTank` and `FuelAllocation` are independent aggregates. JPA annotations remain in persistence entities and do not leak into domain aggregates.

## 15. Packaging for Submission

Before packaging:

1. Remove database passwords and secrets from configuration files.
2. Run the application and verify both endpoints.
3. Verify Swagger UI and OpenAPI JSON.
4. Stop the application.
5. Run the Maven build.
6. Exclude generated IDE and build files if required by the course instructions.

Create the final ZIP file with this exact name:

```text
eb7793u202315007.zip
```
#   R e p a s o 2 - o p e n  
 