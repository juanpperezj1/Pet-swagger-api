# JAVA DEVELOPER

Proyecto práctico para entrevista técnica de **Java Senior Developer / Middleware Engineer** orientado al sector bancario. La solución implementa un caso práctico con **Java 17**, **Spring Boot**, **Gradle**, API REST, consumo externo, resiliencia, observabilidad, pruebas y documentación.

---

## 1. Objetivo

Construir una solución backend profesional que exponga operaciones REST para consultar y crear información de mascotas, integrando una API externa y simulando capacidades reales de middleware bancario.

El proyecto demuestra:

- Diseño de microservicios.
- Integración con APIs externas.
- Manejo global de errores.
- Resiliencia con Resilience4j.
- Observabilidad con logs, métricas y trazabilidad.
- Auditoría operacional.
- Pruebas unitarias e integración.
- OpenAPI / Swagger.
- Principios SOLID y separación de responsabilidades.

---

## 2. Arquitectura

```text
Client
  ↓
pet-query-service
  ↓
pet-command-service
  ↓
External Petstore API
  ↓
audit-observability-service
```

Estructura:

```text
java-senior-banking-middleware/
│
├── pet-query-service/
├── pet-command-service/
└── audit-observability-service/
```

---

## 3. Microservicios

### pet-query-service

Servicio público de consulta.

Responsabilidades:

- Exponer `GET /api/pet/{petId}`.
- Validar parámetros.
- Consumir `pet-command-service`.
- Propagar `X-Request-Id` y `X-Transaction-Id`.
- Manejar errores.
- Aplicar resiliencia.
- Exponer Swagger y Actuator.

Puerto:

```text
8080
```

---

### pet-command-service

Servicio principal de negocio e integración.

Responsabilidades:

- Exponer `GET /internal/pets/{petId}`.
- Exponer `POST /api/pet`.
- Consumir Swagger Petstore.
- Generar transacciones.
- Aplicar validaciones.
- Aplicar resiliencia.
- Enviar auditoría automática.
- Exponer Swagger y Actuator.

Puerto:

```text
8081
```

---

### audit-observability-service

Servicio dedicado a auditoría y observabilidad.

Responsabilidades:

- Recibir eventos de auditoría.
- Registrar trazabilidad.
- Registrar operación, método, URI, status y tiempo de respuesta.
- Exponer health checks y métricas.

Puerto:

```text
8082
```

---

## 4. Tecnologías

```text
Java 17
Spring Boot 3.x
Gradle Groovy
Spring Web
Spring Validation
Spring Actuator
Springdoc OpenAPI
Resilience4j
Micrometer
JUnit 5
Mockito
MockMvc
WireMock
Lombok
```

---

## 5. Endpoints

### pet-query-service

#### GET `/api/pet/{petId}`

```http
GET http://localhost:8080/api/pet/1
```

Response:

```json
{
  "id": 1,
  "name": "doggie",
  "status": "available"
}
```

---

### pet-command-service

#### GET `/internal/pets/{petId}`

```http
GET http://localhost:8081/internal/pets/1
```

#### POST `/api/pet`

```http
POST http://localhost:8081/api/pet
Content-Type: application/json
```

Request:

```json
{
  "id": 10000023,
  "status": "available",
  "name": "testingPet1"
}
```

Response:

```json
{
  "transactionId": "8d9fa497-42b0-4eb7-a3db-13b7b0c8a3c2",
  "dateCreated": "2026-07-01T18:10:25Z",
  "status": "available",
  "name": "testingPet1"
}
```

---

### audit-observability-service

#### POST `/internal/audit`

Recibe eventos de auditoría enviados automáticamente por `pet-command-service`.

```http
POST http://localhost:8082/internal/audit
```

---

## 6. OpenAPI / Swagger

```text
pet-query-service:
http://localhost:8080/swagger-ui.html

pet-command-service:
http://localhost:8081/swagger-ui.html

audit-observability-service:
http://localhost:8082/swagger-ui.html
```

La documentación incluye:

- Summary y description.
- Códigos HTTP.
- Ejemplos de request.
- Ejemplos de response.
- DTOs documentados.

---

## 7. Manejo de errores

Formato estándar:

```json
{
  "code": "PET_NOT_FOUND",
  "message": "Pet not found with id: 999999999",
  "path": "/api/pet/999999999",
  "status": 404,
  "timestamp": "2026-07-01T18:00:00Z",
  "details": []
}
```

Errores soportados:

```text
VALIDATION_ERROR
BUSINESS_ERROR
PET_NOT_FOUND
EXTERNAL_API_ERROR
INTERNAL_SERVER_ERROR
```

Criterios:

- Los errores de negocio no abren Circuit Breaker.
- Los errores técnicos sí cuentan como fallos.
- No se exponen stacktraces al cliente.

---

## 8. Resiliencia

Implementada con **Resilience4j** en:

```text
pet-query-service → pet-command-service
pet-command-service → Petstore API
```

Patrones:

```text
Retry
Circuit Breaker
Fallback
Timeout configuration
```

Endpoint interno de estado:

```text
GET /internal/resilience/status
```

Validaciones realizadas:

- Retry observable en logs.
- Circuit Breaker pasa de `CLOSED` a `OPEN`.
- Circuit Breaker pasa de `OPEN` a `HALF_OPEN`.
- Circuit Breaker regresa a `CLOSED` cuando el servicio se recupera.
- `404 PET_NOT_FOUND` no abre circuito.
- Falla técnica sí abre circuito.

---

## 9. Observabilidad

La solución usa trazabilidad distribuida mediante headers:

```text
X-Request-Id
X-Transaction-Id
```

Los IDs se generan si no existen y se propagan entre microservicios.

Logs enriquecidos:

```text
2026-07-01 21:17:44.032 INFO [requestId] [transactionId] TraceFilter - Request completed. method=GET, uri=/api/pet/1, status=200, elapsedTimeMs=267
```

Datos observables:

```text
requestId
transactionId
method
uri
status
elapsedTimeMs
serviceName
operation
timestamp
```

---

## 10. Auditoría

La auditoría se implementó como un concern transversal en el `TraceFilter` de `pet-command-service`.

Datos auditados:

```text
requestId
transactionId
serviceName
operation
method
uri
statusCode
elapsedTimeMs
timestamp
```

Ejemplo:

```text
Audit event received. requestId=..., transactionId=..., service=pet-command-service, operation=GET_PET_BY_ID, method=GET, uri=/internal/pets/1, statusCode=200, elapsedTimeMs=867
```

Decisión de diseño:

La auditoría no se ejecuta desde la lógica de negocio. Se maneja como un cross-cutting concern para mantener los servicios limpios.

---

## 11. Actuator y métricas

Endpoints expuestos:

```text
/actuator/health
/actuator/info
/actuator/metrics
/actuator/circuitbreakers
/actuator/circuitbreakerevents
/actuator/retries
/actuator/retryevents
```

---

## 12. Pruebas

### pet-command-service

Incluye:

```text
Unit tests
Controller tests
Client tests con WireMock
Integration tests
```

Cobertura:

- `PetCommandService`.
- `POST /api/pet`.
- `GET /internal/pets/{petId}`.
- Validaciones 400.
- Errores 404.
- Consumo externo simulado con WireMock.
- Flujo Controller → Service → Client → WireMock.

Ejecución:

```bash
cd pet-command-service
gradlew.bat clean test
```

---

### pet-query-service

Incluye:

```text
Unit tests
Controller tests
Integration tests con WireMock
```

Cobertura:

- `PetQueryService`.
- `GET /api/pet/{petId}`.
- Validaciones 400.
- Errores 404.
- Simulación de `pet-command-service` con WireMock.

Ejecución:

```bash
cd pet-query-service
gradlew.bat clean test
```

---

## 13. Ejecución local

Levantar servicios en orden:

```bash
cd audit-observability-service
gradlew.bat bootRun
```

```bash
cd pet-command-service
gradlew.bat bootRun
```

```bash
cd pet-query-service
gradlew.bat bootRun
```

---

## 14. Validación manual

Health checks:

```text
http://localhost:8080/api/health
http://localhost:8081/api/health
http://localhost:8082/api/health
```

GET público:

```http
GET http://localhost:8080/api/pet/1
```

POST:

```http
POST http://localhost:8081/api/pet
```

Body:

```json
{
  "id": 10000023,
  "status": "available",
  "name": "testingPet1"
}
```

Error 404:

```http
GET http://localhost:8080/api/pet/999999999
```

Validación 400:

```http
GET http://localhost:8080/api/pet/-1
```

---

## 15. Decisiones técnicas

### Separación Query / Command

Se separó la API pública de consulta de la lógica de negocio e integración.

### RestClient

Se usó `RestClient` como cliente HTTP síncrono moderno de Spring.

### DTOs

No se expone el modelo externo de Petstore directamente al cliente.

### GlobalExceptionHandler

Cada microservicio maneja errores de forma consistente.

### Resilience4j

Se agregaron Retry, Circuit Breaker y Fallback para tolerancia a fallos.

### Auditoría transversal

La auditoría se maneja en filtros, no en servicios de negocio.

### WireMock

Se usa WireMock para pruebas confiables sin depender de internet.

---

## 16. Principios aplicados

```text
Single Responsibility Principle
Dependency Inversion Principle
Separation of Concerns
Adapter Pattern
DTO Pattern
Cross-Cutting Concerns
Fail-fast validation
Defensive integration
```

---

## 17. Mejoras futuras

```text
Convertir a Gradle Multi-Module.
Agregar Docker Compose.
Agregar PostgreSQL.
Agregar Kafka para auditoría asíncrona.
Agregar OpenTelemetry.
Agregar Prometheus y Grafana.
Agregar Spring Cloud Contract.
Agregar JaCoCo.
Agregar GitHub Actions.
Agregar OAuth2/JWT.
Agregar API Gateway.
Agregar rate limiting.
```

---

## 18. Explicación para entrevista

Esta solución parte de un caso práctico simple, pero fue diseñada como middleware bancario real.

Puntos clave:

```text
Separación por microservicios.
Integraciones externas encapsuladas.
DTOs desacoplados.
Errores estandarizados.
Resiliencia observable.
requestId y transactionId distribuidos.
Auditoría sin contaminar negocio.
Pruebas unitarias e integración con WireMock.
OpenAPI profesional.
```

---

## 19. Estado del proyecto

```text
Fase 1  - Arquitectura                   COMPLETA
Fase 2  - Estructura                     COMPLETA
Fase 3  - Base Spring Boot               COMPLETA
Fase 4  - GET /api/pet/{petId}           COMPLETA
Fase 5  - POST /api/pet                  COMPLETA
Fase 6  - Errores y validaciones         COMPLETA
Fase 7  - Resiliencia                    COMPLETA
Fase 7.1- Verificación Resilience4j      COMPLETA
Fase 8  - OpenAPI / Swagger              COMPLETA
Fase 9  - Observabilidad y auditoría     COMPLETA
Fase 10 - Pruebas                        COMPLETA
```

---

## 20. Autor

Proyecto desarrollado como preparación para entrevista técnica de **Java Developer** en contexto bancario.

JUAN PABLO PEREZ JUAREZ