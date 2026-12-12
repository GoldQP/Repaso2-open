# Guía de repaso para desarrollar una API con Spring Boot, DDD y MySQL

Esta guía sirve como contexto para una IA o como repaso personal al resolver ejercicios similares a FuelTrack. No describe solamente una solución específica: explica cómo leer el enunciado, organizar el trabajo y adaptar la solución cuando cambien los agregados, reglas o endpoints.

## 1. Primero: analizar el enunciado

Antes de escribir código, extraer y ordenar la información.

### Identificar el contexto principal

Anotar:

- Nombre de la aplicación.
- Bounded context solicitado.
- Paquete raíz obligatorio.
- Nombre obligatorio del proyecto.
- Java y Spring Boot requeridos.
- Base de datos y nombre del esquema.

Ejemplo:

```text
Aplicación: FuelTrack
Bounded context: supply
Paquete: com.fueltrack.supply.platform.u<codigo>
Base de datos: MySQL
Esquema: fueltrack_supply_os
```

### Identificar los agregados

Por cada agregado, crear una lista con:

- Atributos.
- Tipo de cada atributo.
- Campos obligatorios y opcionales.
- Formatos y restricciones.
- Estado inicial.
- Métodos de negocio.
- Eventos que produce.

Ejemplo:

```text
FuelTank
- id
- tankCode
- locationCode
- availableVolume
- activeAllocationId

FuelAllocation
- id
- tankId
- customerCode
- requestedVolume
- allocationStatus
- requestedAt
```

### Contar los endpoints

No inventar operaciones adicionales. Si el enunciado solicita dos endpoints, implementar únicamente esos dos.

Ejemplo:

```text
1. POST /api/v1/fuel-allocations
2. GET  /api/v1/fuel-tanks
```

Para cada endpoint, registrar:

| Dato | Pregunta |
|---|---|
| Método | ¿GET, POST, PUT, PATCH o DELETE? |
| URL | ¿Cuál es la ruta exacta? |
| Request | ¿Tiene body, path variables o query parameters? |
| Response | ¿Objeto, arreglo o respuesta vacía? |
| Éxito | ¿Qué código HTTP retorna? |
| Errores | ¿Qué códigos y mensajes exige? |

### Extraer reglas de negocio

Separar las reglas del dominio de los detalles técnicos.

Reglas de dominio:

- Formatos de códigos.
- Estados permitidos.
- Cálculos de disponibilidad.
- Comparaciones de cantidades.
- Operaciones válidas e inválidas.

Reglas técnicas:

- Uso de JPA.
- Auditoría.
- Optimistic locking.
- OpenAPI.
- i18n.
- Formato JSON.
- Variables de entorno.

## 2. Confirmar el contrato JSON

Si existe un anexo con ejemplos, se debe considerar parte del contrato.

Comprobar exactamente:

- Nombres de propiedades.
- Objetos anidados.
- Tipos numéricos o cadenas.
- Formato de fechas.
- Inclusión de valores `null`.
- Forma de los errores.

Ejemplo de request con Value Object anidado:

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

Ejemplo de error simple:

```json
{
  "status": 409,
  "message": "Fuel tank is unavailable."
}
```

No utilizar `ProblemDetail` si el anexo exige únicamente `status` y `message`.

## 3. Orden recomendado de implementación

Trabajar en este orden:

```text
1. Estructura del proyecto
2. Domain
3. Application
4. Infrastructure
5. Interfaces
6. Shared
7. Configuración y environments
8. Compilación
9. Base de datos
10. Pruebas manuales
11. Documentación
12. Empaquetado
```

Este orden evita comenzar por controllers sin haber definido las reglas del negocio.

## 4. Estructura por bounded context

Una estructura típica es:

```text
src/main/java/<paquete-raiz>/
├── shared/
│   ├── domain/
│   ├── application/
│   ├── infrastructure/
│   └── interfaces/
└── <bounded-context>/
    ├── domain/
    ├── application/
    ├── infrastructure/
    └── interfaces/
```

Ejemplo dentro del bounded context:

```text
supply/
├── domain/
│   ├── exceptions/
│   ├── model/
│   │   ├── aggregates/
│   │   ├── enums/
│   │   └── events/
│   └── repositories/
├── application/
│   ├── commands/
│   ├── queries/
│   ├── commandservices/
│   ├── queryservices/
│   └── internal/
├── infrastructure/
│   └── persistence/jpa/
│       ├── entities/
│       ├── repositories/
│       ├── assemblers/
│       └── adapters/
└── interfaces/
    └── rest/
        ├── resources/
        ├── transform/
        └── controllers
```

## 5. Domain

El dominio contiene las reglas puras del negocio.

Debe contener:

- Agregados.
- Value Objects.
- Enums.
- Eventos de dominio.
- Interfaces de repositorios.
- Excepciones del negocio.

No debe contener:

- `@Entity`.
- `JpaRepository`.
- Controllers.
- DTOs REST.
- Tablas o columnas.

### Value Objects

Usar `record` cuando el valor sea inmutable.

Un Value Object debe:

- Validar sus invariantes en el constructor.
- Ser inmutable.
- Compararse por valor.
- Retornar una instancia nueva al operar.

Para `BigDecimal`, recordar que `1.0` y `1.00` no son iguales con `BigDecimal.equals()`. Se puede normalizar con `stripTrailingZeros()` para que un `record` tenga `equals()` y `hashCode()` consistentes.

### Agregados

Los cambios de estado deben realizarse mediante métodos de negocio:

```java
fuelTank.allocate(allocationId, requestedVolume);
```

Evitar setters públicos en el dominio.

Si existe un estado calculado, no persistirlo:

```java
public TankStatus calculateStatus() {
    return hasVolume && activeAllocationId == null
        ? TankStatus.AVAILABLE
        : TankStatus.UNAVAILABLE;
}
```

### Repositorios de dominio

Son interfaces independientes de Spring Data:

```java
public interface FuelTankRepository {
    Optional<FuelTank> findById(Long id);
    List<FuelTank> findAll();
    FuelTank save(FuelTank tank);
}
```

## 6. Application

Application orquesta casos de uso, pero no contiene detalles de MySQL o HTTP.

### CQRS

Separar commands y queries:

```text
POST → Command → CommandService
GET  → Query   → QueryService
```

Ejemplo:

```java
public record CreateFuelAllocationCommand(...) {
}

public record GetAllFuelTanksQuery() {
}
```

### Transacciones

Colocar `@Transactional` en el servicio que coordina toda la operación.

Flujo recomendado:

```text
1. Buscar agregado relacionado.
2. Validar reglas antes de escribir.
3. Crear el nuevo agregado.
4. Guardarlo y obtener el ID.
5. Registrar evento.
6. Publicar evento síncrono.
7. Actualizar el otro agregado.
8. Confirmar la misma transacción.
9. Responder después del commit.
```

Si algo falla después de comenzar las escrituras, la excepción debe propagarse para provocar rollback.

### Eventos síncronos

Usar `@EventListener` cuando el enunciado exige ejecución síncrona.

No usar:

```java
@Async
@TransactionalEventListener
@Transactional(propagation = REQUIRES_NEW)
```

### Idempotencia

Antes de procesar el evento, verificar si ya fue aplicado:

```java
if (Objects.equals(activeAllocationId, event.allocationId())) {
    return;
}
```

## 7. Infrastructure

Infrastructure implementa persistencia y detalles técnicos.

### Entidades JPA

Las entidades deben contener:

- `@Entity`.
- `@Table`.
- `@Id`.
- `@GeneratedValue`.
- `@Column`.
- Auditoría.
- `@Version` cuando se exige bloqueo optimista.

No reutilizar el agregado como entidad JPA si el enunciado exige separar Domain Concepts de Persistence Concepts.

### Repositorios Spring Data

```java
public interface FuelTankPersistenceRepository
        extends JpaRepository<FuelTankPersistenceEntity, Long> {
}
```

### Assemblers de persistencia

Transforman:

```text
Dominio → Entidad JPA
Entidad JPA → Dominio
```

No deben sobrescribir:

- ID administrado por JPA.
- Versión original.
- Auditoría.

### Repository adapters

Implementan los repositorios del dominio usando los repositorios Spring Data.

Para actualizar una entidad versionada:

1. Obtener la entidad administrada.
2. Actualizar esa misma instancia.
3. No crear una nueva entidad con una versión posterior.
4. Ejecutar `saveAndFlush()` cuando se necesita detectar el conflicto antes de terminar el caso de uso.

### Optimistic locking

En la entidad:

```java
@Version
private Long version;
```

Ante dos requests concurrentes:

- Uno actualiza el registro y aumenta la versión.
- El otro no encuentra la versión esperada.
- Se produce un conflicto.
- La transacción perdedora debe hacer rollback.
- La API retorna `409`.

## 8. Interfaces REST

Interfaces contiene:

- Controllers.
- Request resources.
- Response resources.
- Assemblers de transformación.

El controller debe limitarse a:

```text
1. Recibir el resource.
2. Transformarlo a command o query.
3. Ejecutar el servicio.
4. Transformar el resultado.
5. Retornar el HTTP status.
```

No colocar reglas de negocio en controllers.

### Resources

Usar `record` para requests y responses inmutables.

No exponer:

- `createdAt`.
- `updatedAt`.
- `version`.
- Entidades JPA.

### Validaciones HTTP

Usar Jakarta Validation para estructura básica:

```java
@NotNull
@Positive
Long tankId;

@NotBlank
@Pattern(regexp = "^[A-Z]{3}\\d{3}$")
String customerCode;
```

Las invariantes también deben existir en el dominio para que no dependan exclusivamente del controller.

## 9. Shared

Shared contiene elementos reutilizables:

- Value Objects comunes.
- `Result` y `ApplicationError`.
- Auditoría.
- Publicación de eventos.
- i18n.
- OpenAPI.
- Manejo global de errores.
- Physical Naming Strategy.

No colocar en `shared` elementos que solo pertenecen a un bounded context.

## 10. Dependencias y configuración

Comprobar en `pom.xml`:

- Versión correcta de Java.
- Versión correcta de Spring Boot.
- Web MVC.
- Data JPA.
- Validation.
- Driver MySQL.
- Lombok.
- Springdoc OpenAPI.

Después de cambiar `pom.xml`, recargar Maven.

En IntelliJ, activar annotation processing para Lombok.

## 11. Environments y conexión MySQL

Usar perfiles:

```text
application.properties
application-dev.properties
application-prod.properties
```

Mantener valores compartidos en `application.properties` y credenciales en variables de entorno.

Variables recomendadas:

```text
DATABASE_URL
DATABASE_PORT
DATABASE_NAME
DATABASE_USER
DATABASE_PASSWORD
PORT
```

En IntelliJ:

```text
Run → Edit Configurations → Environment variables
```

Nunca escribir una contraseña real en el repositorio.

Para desarrollo:

```properties
spring.jpa.hibernate.ddl-auto=update
```

Para producción:

```properties
spring.jpa.hibernate.ddl-auto=validate
```

## 12. Auditoría y seeding

### Auditoría

Usar:

```java
@CreatedDate
private LocalDateTime createdAt;

@LastModifiedDate
private LocalDateTime updatedAt;
```

y activar:

```java
@EnableJpaAuditing
```

### Seeder

Si el enunciado exige `ApplicationReadyEvent`:

```java
@EventListener(ApplicationReadyEvent.class)
@Transactional
public void seed() {
    if (repository.count() > 0) {
        return;
    }

    // Insertar datos iniciales.
}
```

No asumir que los IDs generados serán siempre los mismos.

## 13. Fechas e internacionalización

Para fechas:

- Usar el patrón exacto solicitado.
- Configurar la zona horaria indicada.
- Validar que no sean futuras cuando corresponda.

Ejemplo:

```java
@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
LocalDateTime requestedAt;
```

Para i18n:

```text
messages.properties
messages_en.properties
messages_es.properties
ValidationMessages.properties
ValidationMessages_es.properties
```

Probar al menos:

```http
Accept-Language: en-US
Accept-Language: es-PE
```

## 14. OpenAPI y Swagger

Documentar:

- Descripción general.
- Cada endpoint.
- Operación.
- Request.
- Respuesta exitosa.
- Posibles errores.

Rutas frecuentes:

```text
http://localhost:8080/swagger-ui.html
http://localhost:8080/swagger-ui/index.html
http://localhost:8080/api-docs
```

## 15. Matriz mínima de pruebas manuales

Si existen dos endpoints, no basta con probarlos una sola vez.

### GET

- Retorna `200`.
- Retorna arreglo.
- Incluye datos sembrados.
- Incluye campos nulos solicitados.
- Calcula correctamente los estados.
- No expone auditoría ni versión.

### POST exitoso

- Retorna `201`.
- Persiste una asignación `PENDING`.
- Descuenta el volumen.
- Asigna `activeAllocationId`.
- Incrementa la versión del tanque.

### Errores

- Body inválido → `400`.
- Fecha futura → `400`.
- Volumen cero o negativo → `400`.
- Tanque inexistente → `404`.
- Tanque ocupado → `409`.
- Unidad diferente → `409`.
- Volumen insuficiente → `422`.
- Request concurrente perdedor → `409`.

Después de cada error, comprobar en MySQL que no hubo cambios persistentes.

### i18n

- Error en inglés por defecto.
- Error en inglés con `en-US`.
- Error en español con `es-PE`.

## 16. Checklist antes de entregar

- [ ] El proyecto compila.
- [ ] La aplicación inicia.
- [ ] El esquema y las tablas se crean correctamente.
- [ ] El seeder no duplica datos.
- [ ] Solo existen los endpoints solicitados.
- [ ] Los contratos JSON coinciden con el anexo.
- [ ] Los errores tienen la forma exacta solicitada.
- [ ] La transacción revierte todas las escrituras ante fallos.
- [ ] La concurrencia retorna `409` al request perdedor.
- [ ] Swagger funciona.
- [ ] i18n funciona.
- [ ] No hay contraseñas reales en el proyecto.
- [ ] README cumple el idioma solicitado.
- [ ] JavaDoc incluye nombres y apellidos del autor.
- [ ] El ZIP tiene el nombre exacto solicitado.

## 17. Prompt recomendado para otra IA

Copiar esta guía y añadir el nuevo enunciado junto con este mensaje:

```text
Ayúdame a resolver este ejercicio utilizando la guía adjunta como metodología.

Primero analiza el enunciado y entrégame:
1. Los agregados, Value Objects, enums y eventos.
2. La lista exacta de endpoints.
3. Los contratos JSON de requests y responses.
4. Las reglas de negocio y el orden de validación.
5. Los códigos HTTP requeridos.
6. Las restricciones técnicas.
7. Una estructura de paquetes propuesta.

No escribas todo el código todavía. Después implementaremos por bloques completos en este orden:
domain, application, infrastructure, interfaces, shared, configuración y pruebas.

Antes de pasar al siguiente bloque, revisa el bloque actual contra el enunciado.
No inventes endpoints ni campos que no estén solicitados.
Si existe un anexo, úsalo como contrato exacto.
```
