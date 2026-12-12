# Plantilla `shared` reutilizable

Esta carpeta contiene un módulo `shared` genérico para proyectos académicos desarrollados con Java, Spring Boot, Spring Data JPA, DDD, CQRS, eventos de dominio, auditoría, Result, i18n y OpenAPI.

El objetivo es copiar esta estructura en un proyecto nuevo y pedirle a una IA que la adapte al nuevo enunciado sin volver a crear toda la infraestructura transversal.

## Instrucción principal para la IA

Cuando recibas esta plantilla junto con un nuevo enunciado:

1. Lee primero todo el enunciado y sus anexos.
2. Identifica el paquete raíz obligatorio, nombre del proyecto, idiomas, contrato de errores y restricciones técnicas.
3. No copies literalmente los placeholders.
4. Adapta la plantilla sin introducir clases del dominio anterior.
5. Pregunta por datos que no puedan inferirse, como nombres y apellidos del autor.
6. Conserva la separación entre dominio, aplicación, infraestructura e interfaces.
7. Compila el proyecto después de adaptar `shared`.

## Estructura incluida

```text
reusable-shared-template/
└── src/main/
    ├── java/com/example/platform/shared/
    │   ├── application/result/
    │   │   ├── ApplicationError.java
    │   │   └── Result.java
    │   ├── domain/model/aggregates/
    │   │   └── AbstractDomainAggregateRoot.java
    │   ├── infrastructure/
    │   │   ├── documentation/openapi/configuration/
    │   │   │   └── OpenApiConfiguration.java
    │   │   ├── events/
    │   │   │   └── DomainEventPublisher.java
    │   │   ├── i18n/configuration/
    │   │   │   └── LocaleConfiguration.java
    │   │   └── persistence/jpa/
    │   │       ├── configuration/
    │   │       │   ├── JpaAuditingConfiguration.java
    │   │       │   └── strategy/
    │   │       │       └── SnakeCaseWithPluralizedTablePhysicalNamingStrategy.java
    │   │       └── entities/
    │   │           └── AuditableAbstractPersistenceEntity.java
    │   └── interfaces/rest/
    │       ├── GlobalExceptionHandler.java
    │       ├── resources/
    │       │   └── ErrorResource.java
    │       └── transform/
    │           ├── ErrorResourceFromApplicationErrorAssembler.java
    │           └── ResponseEntityAssembler.java
    └── resources/
        ├── messages.properties
        ├── messages_en.properties
        ├── messages_es.properties
        ├── ValidationMessages.properties
        └── ValidationMessages_es.properties
```

## Qué hace cada archivo

### `Result.java`

Representa una operación que puede terminar con éxito o error:

```java
Result.success(value);
Result.failure(error);
```

Puede reutilizarse cuando el nuevo enunciado solicita el patrón Result o manejo explícito de errores en application.

### `ApplicationError.java`

Representa errores de application sin depender de HTTP. Incluye factories para:

- Validación.
- Recurso inexistente.
- Conflicto.
- Regla de negocio.
- Error inesperado.

La IA debe adaptar los códigos si el nuevo contrato exige nombres específicos.

### `AbstractDomainAggregateRoot.java`

Permite registrar eventos dentro de un agregado y luego publicarlos desde application.

Debe conservarse si se utilizan eventos de dominio. No contiene JPA.

### `DomainEventPublisher.java`

Publica eventos registrados en un agregado usando Spring.

La publicación es síncrona mientras los handlers no utilicen `@Async`.

La IA debe revisar si el nuevo enunciado exige:

- Evento síncrono.
- Evento asíncrono.
- Misma transacción.
- Ejecución posterior al commit.

No asumir que todos los ejercicios usan el mismo comportamiento.

### `AuditableAbstractPersistenceEntity.java`

Añade:

```text
createdAt
updatedAt
```

No contiene `id`, porque cada entidad de persistencia debe declarar su identificador.

### `JpaAuditingConfiguration.java`

Activa `@CreatedDate` y `@LastModifiedDate` mediante `@EnableJpaAuditing`.

### `SnakeCaseWithPluralizedTablePhysicalNamingStrategy.java`

Convierte nombres de tablas a snake case y plural:

```text
FuelTank → fuel_tanks
FuelAllocation → fuel_allocations
Category → categories
```

Las columnas se convierten a snake case mediante la estrategia base de Hibernate.

Debe registrarse en `application.properties` con el paquete raíz ya adaptado.

### `LocaleConfiguration.java`

Lee `Accept-Language` y soporta inicialmente:

```text
en-US
es-PE
en
es
```

El idioma predeterminado es inglés. La IA debe cambiar la lista si el nuevo enunciado exige otros idiomas.

### `OpenApiConfiguration.java`

Configura información general de OpenAPI:

- Nombre de la aplicación.
- Descripción.
- Versión.
- Autor/contacto.
- Servidor local.

La IA debe reemplazar el autor y cualquier servidor específico.

### `ErrorResource.java`

La plantilla utiliza este contrato:

```json
{
  "status": 409,
  "message": "Conflict."
}
```

Debe compararse siempre contra el anexo. Si el examen exige `ProblemDetail`, `code`, `details`, `timestamp` u otra estructura, este record debe cambiar.

### `ErrorResourceFromApplicationErrorAssembler.java`

Convierte códigos de `ApplicationError` en códigos HTTP:

| Código | HTTP |
|---|---:|
| `VALIDATION_ERROR` | 400 |
| Sufijo `_NOT_FOUND` | 404 |
| Sufijo `_CONFLICT` | 409 |
| `BUSINESS_RULE_VIOLATION` | 422 |
| Otros | 500 |

La IA debe adaptar esta tabla al orden de errores del nuevo enunciado.

### `ResponseEntityAssembler.java`

Convierte un `Result<T, ApplicationError>` en:

- Resource exitoso con el status indicado por el controller.
- Error HTTP mediante el assembler de errores.

### `GlobalExceptionHandler.java`

Incluye únicamente manejo genérico para:

- Bean Validation.
- JSON mal formado.
- Argumentos inválidos.
- Errores inesperados.

No contiene excepciones específicas de un bounded context. La IA debe añadirlas según el nuevo dominio.

### Bundles de mensajes

Incluyen mensajes generales en inglés y español. La IA debe agregar claves específicas para el nuevo dominio y conservar inglés como idioma predeterminado si así lo exige el enunciado.

## Reemplazos obligatorios

### 1. Paquete raíz

Reemplazar en todos los `.java`:

```text
com.example.platform
```

por el paquete raíz solicitado. Ejemplo:

```text
com.fueltrack.supply.platform.u202315007
```

También se deben mover físicamente las carpetas para que coincidan con el nuevo package.

### 2. Autor

Reemplazar:

```text
Your Full Name
```

por nombres y apellidos completos.

### 3. Physical Naming Strategy

Actualizar `application.properties`:

```properties
spring.jpa.hibernate.naming.physical-strategy=<paquete-raiz>.shared.infrastructure.persistence.jpa.configuration.strategy.SnakeCaseWithPluralizedTablePhysicalNamingStrategy
```

### 4. OpenAPI

Agregar o adaptar:

```properties
spring.application.name=Nombre de la aplicación
documentation.application.description=Descripción
documentation.application.version=1.0.0
```

### 5. Idiomas

Confirmar:

- Idioma predeterminado.
- Idiomas soportados.
- Valores de `Accept-Language`.
- Nombres de bundles.

### 6. Contrato de errores

Comparar `ErrorResource` con el anexo antes de desarrollar controllers.

### 7. Excepciones específicas

Añadir handlers para excepciones como:

```text
EntityNotFoundException
EntityUnavailableException
InsufficientAmountException
ConcurrentOperationException
```

Los nombres dependen del nuevo dominio.

## Dependencias requeridas

La plantilla necesita normalmente:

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
    <groupId>org.projectlombok</groupId>
    <artifactId>lombok</artifactId>
    <optional>true</optional>
</dependency>

<dependency>
    <groupId>org.springdoc</groupId>
    <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
</dependency>
```

También se necesita el driver de la base de datos indicada por el examen.

## Propiedades mínimas

```properties
spring.jpa.hibernate.naming.physical-strategy=<paquete-raiz>.shared.infrastructure.persistence.jpa.configuration.strategy.SnakeCaseWithPluralizedTablePhysicalNamingStrategy

spring.messages.basename=messages,ValidationMessages
spring.messages.encoding=UTF-8

documentation.application.description=Application description
documentation.application.version=1.0.0
```

## Lo que no incluye la plantilla

No incluye intencionalmente:

- Agregados específicos.
- Entidades JPA del bounded context.
- Commands o queries.
- Repositorios del dominio.
- Repositorios Spring Data del dominio.
- Adapters.
- Resources de endpoints.
- Controllers.
- Seeders.
- Excepciones específicas.
- Value Objects específicos como `FuelVolume`.

Estos elementos deben diseñarse desde el nuevo enunciado.

## Procedimiento para copiarla

1. Crear el proyecto Spring Boot nuevo.
2. Configurar las dependencias.
3. Copiar `src/main/java/com/example/platform/shared`.
4. Moverlo al paquete raíz requerido.
5. Reemplazar `com.example.platform` en todos los archivos.
6. Reemplazar `Your Full Name`.
7. Copiar los bundles de `src/main/resources`.
8. Registrar la Physical Naming Strategy.
9. Adaptar OpenAPI, idiomas y errores.
10. Añadir handlers específicos del dominio.
11. Compilar.
12. Recién después desarrollar el bounded context.

## Prompt para entregar a una IA

```text
Esta carpeta contiene una plantilla shared reutilizable.

Analiza el nuevo enunciado y adapta la plantilla de forma segura:

1. Reemplaza com.example.platform por el paquete raíz exigido.
2. Reemplaza Your Full Name por mis nombres y apellidos.
3. Conserva Result, auditoría, publicación de eventos, i18n y OpenAPI solo si son compatibles con el enunciado.
4. Compara ErrorResource y los códigos HTTP con el anexo; no asumas que el contrato es igual.
5. Añade al GlobalExceptionHandler únicamente las excepciones del nuevo bounded context.
6. Configura la Physical Naming Strategy con el nuevo package.
7. Adapta idiomas, mensajes, datos de OpenAPI y dependencias.
8. No copies agregados, endpoints, seeders ni reglas de otro examen.
9. Muéstrame primero un resumen de los cambios requeridos.
10. No desarrolles el bounded context hasta que shared compile correctamente.
```

## Checklist final para la IA

- [ ] Package y carpetas coinciden.
- [ ] Autor completo actualizado.
- [ ] Dependencias disponibles.
- [ ] Annotation processing de Lombok activo.
- [ ] Auditoría habilitada.
- [ ] Naming Strategy registrada.
- [ ] Error contract coincide con el anexo.
- [ ] Códigos HTTP coinciden con el enunciado.
- [ ] Handlers específicos añadidos.
- [ ] Idiomas y bundles adaptados.
- [ ] OpenAPI adaptado.
- [ ] No existen imports de un proyecto anterior.
- [ ] Shared compila antes de continuar.

