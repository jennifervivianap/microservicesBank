# Microservices Bank - ejercicio técnico

Dos aplicaciones Spring Boot 3 / Java 21 con PostgreSQL y JPA: `bank-customer-service` administra Persona/Cliente y `bank-core-service` administra Cuenta/Movimiento. RabbitMQ transporta los eventos de ciclo de vida de clientes de manera asíncrona.

## Ejecución

```powershell
docker compose up --build -d
```

Las APIs quedan disponibles en `http://localhost:8080/api` (cuentas, movimientos y reportes) y `http://localhost:8081/api` (clientes). RabbitMQ se comunica únicamente dentro de la red Docker. El script de creación de tablas está en `database/BaseDatos.sql` y la colección de verificación está en `postman/Bank-API.postman_collection.json`.

## Endpoints

- Clientes (`8081`): `GET, POST /api/clientes`, `GET, PUT, DELETE /api/clientes/{id}`
- Cuentas (`8080`): `GET, POST /api/cuentas`, `GET, PUT, DELETE /api/cuentas/{id}`
- Movimientos (`8080`): `GET, POST /api/movimientos`, `GET, PUT, DELETE /api/movimientos/{id}`
- Reporte (`8080`): `GET /api/reportes?clienteId={clienteId}&fecha=yyyy-MM-dd,yyyy-MM-dd`

El `POST /api/movimientos` recibe `Idempotency-Key`, actualiza el saldo disponible dentro de una transacción y devuelve `400` con el mensaje `Saldo no disponible` cuando corresponde.

## Pruebas

Ejecutar desde `bank-core-service`:

```powershell
mvn test
```

Incluye pruebas del controlador de movimientos, una prueba unitaria de la entidad Cliente y una prueba de integración de movimientos con H2.

## Detener el entorno

```powershell
docker compose down
```
