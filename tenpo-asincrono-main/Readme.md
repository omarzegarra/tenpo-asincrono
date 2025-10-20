# Proyecto Asíncrono con Spring WebFlux

Este proyecto es un ejemplo de API REST asíncrona usando **Spring WebFlux**, con integración de **Redis reactivo**, **PostgreSQL con R2DBC** y documentación **Swagger UI**.

---

## Requisitos

- Java 21
- Maven 3.9+
- PostgreSQL (local o Docker)
- Redis (local o Docker)
- Docker para levantar la app y servicios

---

## Dependencias principales

- Spring Boot 3.1.5
- Spring WebFlux
- Spring Data R2DBC (PostgreSQL)
- Spring Data Redis Reactive
- SpringDoc OpenAPI WebFlux UI
- Lombok

---

## Configuración de la base de datos (local)

1. Crear la base de datos y usuario:

```sql
CREATE DATABASE tenpo;
CREATE USER demo WITH ENCRYPTED PASSWORD 'demo';
GRANT ALL PRIVILEGES ON DATABASE tenpo TO demo;

```

2. Crear la tabla de historial:
```sql
CREATE TABLE call_history (
    id SERIAL PRIMARY KEY,
    timestamp TIMESTAMP NOT NULL,
    endpoint VARCHAR(255),
    parameters TEXT,
    response TEXT,
    error BOOLEAN
);

``` 
 
## Ejecutar la aplicacion
```docker-compose
docker compose up -d
```
## Swagger
```document-services
http://localhost:8080/webjars/swagger-ui/index.html
```