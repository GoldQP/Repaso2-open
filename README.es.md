# Plataforma FuelTrack

FuelTrack es una API REST desarrollada para Primax que administra el volumen de combustible disponible en tanques de centros de distribución y registra asignaciones de combustible para clientes.

La aplicación evita asignaciones que excedan el volumen disponible, solicitudes con una unidad diferente a la configurada en el tanque y reservas simultáneas sobre un surtidor ocupado. Las operaciones concurrentes se protegen mediante bloqueo optimista.

## Autor

- Gonzalo
- Código de estudiante: `u202315007`

## Tecnologías

- Java 27
- Spring Boot 4.2.0
- Spring Web MVC
- Spring Data JPA
- Jakarta Validation
- MySQL
- Lombok
- Springdoc OpenAPI
- Maven Wrapper

## 1. Requisitos previos

Antes de ejecutar la aplicación se necesita:

- JDK 27.
- MySQL Server 8 o posterior.
- MySQL Workbench, opcional pero recomendado.
- IntelliJ IDEA u otro IDE compatible con Java.

Verifica Java con:

```shell
java -version
```

El proyecto utiliza Maven Wrapper, por lo que no es obligatorio instalar Maven globalmente.

## 2. Configuración de dependencias

Las dependencias se encuentran en `pom.xml`. Las principales son:

- `spring-boot-starter-webmvc`: endpoints REST.
- `spring-boot-starter-data-jpa`: persistencia con JPA.
- `spring-boot-starter-validation`: validación de requests.
- `mysql-connector-j`: conexión con MySQL.
- `lombok`: generación de constructores y métodos de acceso.
- `springdoc-openapi-starter-webmvc-ui`: documentación OpenAPI y Swagger UI.

En IntelliJ IDEA:

1. Abre `pom.xml`.
2. Selecciona **Load Maven Changes**.
3. Abre **Settings > Build, Execution, Deployment > Compiler > Annotation Processors**.
4. Activa el procesamiento de anotaciones para Lombok.
5. Configura JDK 27 como SDK del proyecto y de la ejecución.

## 3. Perfiles de Spring

La configuración se divide en tres archivos:

```text
src/main/resources/
├── application.properties
├── application-dev.properties
└── application-prod.properties
```

### Configuración compartida

`application.properties` contiene:

- Nombre de la aplicación.
- Perfil `dev` predeterminado.
- Driver de MySQL.
- Configuración compartida de JPA.
- Zona horaria `America/Lima`.
- Internacionalización.
- Hilos virtuales.
- Configuración de OpenAPI.

El perfil predeterminado se activa mediante:

```properties
spring.profiles.default=dev
```

### Perfil de desarrollo

`application-dev.properties` utiliza valores locales predeterminados y variables de entorno:

```properties
spring.datasource.url=jdbc:mysql://${DATABASE_URL:localhost}:${DATABASE_PORT:3306}/${DATABASE_NAME:fueltrack_supply_os}?createDatabaseIfNotExist=true&serverTimezone=America/Lima&publicKeyRetrieval=true&useSSL=false
spring.datasource.username=${DATABASE_USER:root}
spring.datasource.password=${DATABASE_PASSWORD:}

spring.jpa.show-sql=true
spring.jpa.hibernate.ddl-auto=update
server.port=${PORT:8080}
```

### Perfil de producción

`application-prod.properties` exige credenciales mediante variables de entorno y valida el esquema existente:

```properties
spring.datasource.url=jdbc:mysql://${DATABASE_URL}:${DATABASE_PORT:3306}/${DATABASE_NAME}?createDatabaseIfNotExist=false&serverTimezone=America/Lima&publicKeyRetrieval=true&useSSL=true
spring.datasource.username=${DATABASE_USER}
spring.datasource.password=${DATABASE_PASSWORD}

spring.jpa.show-sql=false
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.open-in-view=false
server.port=${PORT:8080}
```

Nunca guardes una contraseña real en los archivos `.properties`.

## 4. Variables de entorno

| Variable | Valor predeterminado en desarrollo | Propósito |
|---|---|---|
| `DATABASE_URL` | `localhost` | Host de MySQL |
| `DATABASE_PORT` | `3306` | Puerto de MySQL |
| `DATABASE_NAME` | `fueltrack_supply_os` | Esquema de la aplicación |
| `DATABASE_USER` | `root` | Usuario de MySQL |
| `DATABASE_PASSWORD` | Vacío | Contraseña de MySQL |
| `PORT` | `8080` | Puerto HTTP |

### Configuración en IntelliJ IDEA

1. Abre **Run > Edit Configurations**.
2. Selecciona `Eb7793u202315007Application`.
3. Busca **Environment variables**.
4. Agrega:

```text
DATABASE_URL=127.0.0.1
DATABASE_PORT=3306
DATABASE_NAME=fueltrack_supply_os
DATABASE_USER=root
DATABASE_PASSWORD=tu-contraseña-local
PORT=8080
```

No incluyas comillas alrededor de los valores.

### Configuración en PowerShell

```powershell
$env:DATABASE_URL="127.0.0.1"
$env:DATABASE_PORT="3306"
$env:DATABASE_NAME="fueltrack_supply_os"
$env:DATABASE_USER="root"
$env:DATABASE_PASSWORD="tu-contraseña-local"
$env:PORT="8080"
```

Estas variables se aplican a los procesos iniciados desde la misma sesión de PowerShell.

### Ejecución con el perfil de producción

```powershell
$env:SPRING_PROFILES_ACTIVE="prod"
```

Producción requiere las variables `DATABASE_URL`, `DATABASE_NAME`, `DATABASE_USER` y `DATABASE_PASSWORD`.

## 5. Configuración de MySQL

El esquema requerido es:

```text
fueltrack_supply_os
```

En desarrollo, la URL JDBC incluye `createDatabaseIfNotExist=true`. El usuario configurado debe tener permiso para crear esquemas.

También se puede crear manualmente en MySQL Workbench:

```sql
CREATE DATABASE IF NOT EXISTS fueltrack_supply_os
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;
```

Al iniciar la aplicación, JPA crea o actualiza:

```text
fuel_tanks
fuel_allocations
```

Las tablas usan nombres plurales en snake case. Las entidades de persistencia contienen `created_at` y `updated_at`; `fuel_tanks` también contiene `version` para bloqueo optimista.

## 6. Compilación y ejecución

### Windows

```powershell
.\mvnw.cmd clean package
.\mvnw.cmd spring-boot:run
```

### Linux o macOS

```shell
./mvnw clean package
./mvnw spring-boot:run
```

La aplicación estará disponible en:

```text
http://localhost:8080
```

## 7. Carga automática de datos

Cuando Spring Boot publica `ApplicationReadyEvent`, la aplicación verifica si `fuel_tanks` está vacía. En ese caso inserta:

| Código | Ubicación | Cantidad | Unidad |
|---|---|---:|---|
| `FT-530001` | `LIM01` | 15000 | `L` |
| `FT-530002` | `LIM02` | 42.5 | `M3` |
| `FT-530003` | `LIM03` | 0 | `L` |
| `FT-530004` | `LIM04` | 7850.75 | `L` |

Los identificadores son generados por MySQL. Los IDs reales deben consultarse mediante el endpoint de tanques.

## 8. Swagger y OpenAPI

Con la aplicación en ejecución:

- Swagger UI: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- Ruta alternativa: [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)
- OpenAPI JSON: [http://localhost:8080/api-docs](http://localhost:8080/api-docs)

## 9. Endpoints REST

### Consultar tanques

```http
GET /api/v1/fuel-tanks
```

No recibe request body. Retorna `200 OK` con todos los tanques, `activeAllocationId` y el `tankStatus` calculado.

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

### Registrar asignación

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

Respuesta `201 Created`:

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

## 10. Respuestas de error

Los errores tienen este contrato:

```json
{
  "status": 409,
  "message": "Fuel tank is unavailable."
}
```

| Estado | Situación |
|---:|---|
| `400` | Datos inválidos, fecha futura, JSON mal formado o volumen no positivo |
| `404` | Tanque inexistente |
| `409` | Tanque ocupado, unidad diferente o conflicto concurrente |
| `422` | Volumen disponible insuficiente |

Los requests rechazados no persisten asignaciones ni modifican el tanque.

## 11. Internacionalización

Inglés es el idioma predeterminado. Los mensajes se seleccionan mediante `Accept-Language`:

```http
Accept-Language: en-US
```

```http
Accept-Language: es-PE
```

Los bundles son:

```text
messages.properties
messages_en.properties
messages_es.properties
ValidationMessages.properties
ValidationMessages_es.properties
```

## 12. Reglas de negocio

- `tankCode` sigue el formato `FT-XXXXXX`.
- `customerCode` contiene tres letras mayúsculas y tres dígitos.
- El volumen de un tanque puede ser cero, pero no negativo.
- El volumen solicitado debe ser positivo.
- Las unidades permitidas son `L` y `M3`.
- No se realizan conversiones entre unidades.
- Una asignación no puede superar el volumen disponible.
- Un tanque está disponible si tiene volumen mayor que cero y `activeAllocationId` es `null`.
- Una asignación nueva comienza en `PENDING`.
- `requestedAt` no puede estar en el futuro en la zona `America/Lima`.
- Los requests rechazados no se persisten.

## 13. Transacción y concurrencia

El registro de una asignación ocurre dentro de una única transacción:

1. Buscar y validar el tanque.
2. Crear una asignación `PENDING`.
3. Guardar la asignación y obtener su ID.
4. Registrar y publicar `FuelAllocationCreatedEvent`.
5. Ejecutar el handler síncrono.
6. Revalidar disponibilidad, unidad y volumen.
7. Restar el volumen solicitado.
8. Asignar `activeAllocationId`.
9. Confirmar ambas operaciones.
10. Retornar `201 Created` después de confirmar la transacción.

El handler no usa `@Async`, `REQUIRES_NEW` ni procesamiento posterior al commit.

`FuelTankPersistenceEntity` utiliza `@Version`. Ante dos requests concurrentes válidos, solo uno confirma la transacción. El otro retorna `409` y revierte tanto la asignación como la modificación del tanque.

La idempotencia del evento se controla mediante `activeAllocationId`. Reprocesar el mismo evento no descuenta volumen dos veces.

## 14. Arquitectura

El proyecto aplica arquitectura por capas, DDD y CQRS:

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

- `domain`: agregados, Value Objects, eventos, repositorios de dominio y reglas.
- `application`: commands, queries, servicios, handlers y seeding.
- `infrastructure`: entidades JPA, repositorios Spring Data, assemblers y adapters.
- `interfaces`: controllers, resources y transformaciones REST.

`FuelTank` y `FuelAllocation` son agregados independientes. Las anotaciones JPA permanecen fuera del dominio.

## 15. Empaquetado para entrega

Antes de generar el ZIP:

1. Elimina contraseñas y secretos de los archivos de configuración.
2. Ejecuta y verifica ambos endpoints.
3. Verifica Swagger UI y OpenAPI.
4. Detén la aplicación.
5. Ejecuta la compilación Maven.
6. Excluye archivos generados del IDE y de compilación si las instrucciones lo requieren.

El archivo final debe llamarse:

```text
eb7793u202315007.zip
```
