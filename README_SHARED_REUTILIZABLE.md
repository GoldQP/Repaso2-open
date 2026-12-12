# Shared reutilizable para futuros exámenes

Esta guía identifica qué elementos de `shared` pueden reutilizarse en otros proyectos Spring Boot con DDD, CQRS, JPA, Result, eventos, auditoría, i18n y OpenAPI.

La plantilla física se encuentra en:

```text
reusable-shared-template/
```

## Qué se puede copiar casi sin cambios

Estas piezas son transversales y normalmente no dependen del dominio del examen:

```text
shared/application/result/Result.java
shared/application/result/ApplicationError.java
shared/domain/model/aggregates/AbstractDomainAggregateRoot.java
shared/infrastructure/events/DomainEventPublisher.java
shared/infrastructure/persistence/jpa/entities/AuditableAbstractPersistenceEntity.java
shared/infrastructure/persistence/jpa/configuration/JpaAuditingConfiguration.java
shared/infrastructure/persistence/jpa/configuration/strategy/SnakeCaseWithPluralizedTablePhysicalNamingStrategy.java
shared/infrastructure/i18n/configuration/LocaleConfiguration.java
shared/infrastructure/documentation/openapi/configuration/OpenApiConfiguration.java
shared/interfaces/rest/resources/ErrorResource.java
shared/interfaces/rest/transform/ErrorResourceFromApplicationErrorAssembler.java
shared/interfaces/rest/transform/ResponseEntityAssembler.java
shared/interfaces/rest/GlobalExceptionHandler.java
```

También pueden copiarse como base:

```text
messages.properties
messages_en.properties
messages_es.properties
ValidationMessages.properties
ValidationMessages_es.properties
```

## Qué se debe cambiar siempre

### Paquete raíz

La plantilla usa:

```java
package com.example.platform.shared...;
```

Debe reemplazarse por el paquete exigido:

```text
com.example.platform
→ com.<empresa>.<contexto>.platform.u<codigo>
```

### Autor

Reemplazar:

```java
@author Your Full Name
```

por nombres y apellidos reales.

### OpenAPI

Adaptar:

- Nombre de la aplicación.
- Descripción.
- Versión.
- Contacto.
- Servidores.

### Contrato de errores

La plantilla usa:

```json
{
  "status": 409,
  "message": "Conflict."
}
```

Si el anexo exige `ProblemDetail` u otra estructura, se deben adaptar `ErrorResource`, su assembler y el handler global.

### Excepciones del bounded context

El handler genérico solo conoce errores de validación y errores inesperados. Las excepciones de cada examen deben añadirse manualmente:

```java
@ExceptionHandler(MyNotFoundException.class)
public ResponseEntity<ErrorResource> handleNotFound(...) {
    // Traducir a ApplicationError.notFound(...)
}
```

No copiar excepciones como `FuelTankUnavailableException` en un proyecto que no sea FuelTrack.

### Mensajes i18n

Mantener las claves generales y añadir mensajes específicos del nuevo dominio.

## Qué no debe copiarse automáticamente a shared

Estos elementos dependen del ejercicio:

- Agregados.
- Entidades del bounded context.
- Excepciones específicas.
- Commands y queries.
- Controllers.
- Resources de endpoints.
- Seeders.
- Value Objects que solo pertenecen a un dominio.

`FuelVolume` puede copiarse únicamente si el nuevo examen también trabaja con cantidades y unidades equivalentes.

## Cómo reutilizar la plantilla

1. Copiar `reusable-shared-template/src/main/java/com/example/platform/shared` al paquete raíz del proyecto nuevo.
2. Reemplazar globalmente `com.example.platform` por el nuevo paquete raíz.
3. Reemplazar `Your Full Name` por el autor real.
4. Copiar los bundles desde `reusable-shared-template/src/main/resources`.
5. Configurar la estrategia física en `application.properties`.
6. Adaptar OpenAPI.
7. Añadir excepciones específicas al handler global.
8. Adaptar mensajes i18n al contrato del anexo.
9. Compilar antes de comenzar el bounded context.

## Propiedades que deben añadirse

```properties
spring.jpa.hibernate.naming.physical-strategy=com.example.platform.shared.infrastructure.persistence.jpa.configuration.strategy.SnakeCaseWithPluralizedTablePhysicalNamingStrategy
spring.messages.basename=messages,ValidationMessages
spring.messages.encoding=UTF-8
spring.threads.virtual.enabled=true
```

Después de reemplazar el paquete, también debe actualizarse el nombre completamente calificado de la Physical Naming Strategy.

## Checklist de reutilización

- [ ] Paquete raíz reemplazado.
- [ ] Autor completo reemplazado.
- [ ] Physical Naming Strategy configurada.
- [ ] JPA Auditing activado.
- [ ] Contrato de errores comparado con el anexo.
- [ ] Excepciones específicas añadidas.
- [ ] Mensajes en los idiomas solicitados.
- [ ] OpenAPI adaptado.
- [ ] No se copiaron clases específicas de otro dominio.
- [ ] El proyecto compila.

