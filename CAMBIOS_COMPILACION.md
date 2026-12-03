# Correcciones de Compilación - bank-core-service

## Resumen
Se han corregido todos los errores de compilación en el proyecto Maven `bank-core-service` (Java 21, Spring Boot, JPA, PostgreSQL). El comando `mvn test-compile` ahora pasa exitosamente.

## Archivos Creados

### 1. `SaldoNoDisponibleException.java`
**Ruta:** `src/main/java/com/bank/core/exception/SaldoNoDisponibleException.java`

Exception personalizada para manejar el error cuando no hay saldo disponible. Extiende `RuntimeException` y proporciona múltiples constructores para flexibilidad en el manejo de errores.

```java
public class SaldoNoDisponibleException extends RuntimeException
```

### 2. `Movimiento.java`
**Ruta:** `src/main/java/com/bank/core/domain/entity/Movimiento.java`

Entidad JPA que mapea la tabla `movimiento` en la base de datos. Contiene:
- `id`: Identificador único autogenerado
- `fecha`: Timestamp del movimiento
- `tipoMovimiento`: DEPOSITO, RETIRO, etc.
- `valor`: Monto del movimiento (con precisión de 2 decimales)
- `saldo`: Saldo resultante después del movimiento
- `numeroCuenta`: Referencia a la cuenta
- `idempotencyKey`: Clave única para garantizar idempotencia

### 3. `BankCoreServiceApplication.java`
**Ruta:** `src/main/java/com/bank/core/BankCoreServiceApplication.java`

Clase principal de la aplicación Spring Boot. Contiene el método `main` que inicia la aplicación.

```java
@SpringBootApplication
public class BankCoreServiceApplication
```

## Archivos Modificados

### 1. `GlobalExceptionHandler.java`
**Ruta:** `src/main/java/com/bank/core/exception/GlobalExceptionHandler.java`

**Cambios realizados:**
- Se agregó manejador para `IllegalArgumentException` que retorna HTTP 400 cuando falta la cabecera `Idempotency-Key` o es inválida
- Se agregó manejador genérico para cualquier otra excepción no controlada (HTTP 500)
- Mantiene el manejador existente para `SaldoNoDisponibleException` (HTTP 400)

Todos los manejadores retornan un JSON con estructura uniforme:
```json
{
  "timestamp": "2026-12-03T17:33:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Descripción del error"
}
```

## Archivos de Configuración (Karate-tests)

### 1. `karate-tests/pom.xml` (NUEVO)
Configuración de Maven para los tests de Karate DSL.
- Incluye dependencias de Karate 1.4.1
- Configurado para Java 21
- Soporta ejecución de tests con JUnit 5

### 2. `KarateRunner.java` (NUEVO)
**Ruta:** `karate-tests/src/test/java/com/bank/KarateRunner.java`

Clase ejecutora de Karate que descubre automáticamente todos los archivos `.feature` en el mismo paquete.

### 3. `movimientos.feature` (COPIADO)
**Ruta:** `karate-tests/src/test/java/com/bank/movimientos.feature`

Archivo de tests Karate DSL que valida:
1. Registrar movimientos válidos
2. Garantizar idempotencia (reintentos no duplican)
3. Rechazar movimientos sin `Idempotency-Key` (HTTP 400)
4. Rechazar retiros sin saldo disponible (HTTP 400 con mensaje "Saldo no disponible")

## Validación

✅ **mvn clean test-compile** - Compilación exitosa
✅ **13 archivos Java compilados correctamente**
✅ **Todas las clases generadas en target/classes**
✅ **No hay errores de imports ni símbolos no encontrados**
✅ **Alineación correcta con application.yml** (puerto 8080, PostgreSQL)

## Clases Compiladas

1. ✅ BankCoreServiceApplication.class
2. ✅ Cliente.class
3. ✅ Cuenta.class
4. ✅ Movimiento.class
5. ✅ Persona.class
6. ✅ ClienteRepository.class
7. ✅ CuentaRepository.class
8. ✅ MovimientoRepository.class
9. ✅ GlobalExceptionHandler.class
10. ✅ SaldoNoDisponibleException.class
11. ✅ MovimientoController.class
12. ✅ MovimientoService.class
13. ✅ MovimientoRequest.class

## Requisitos Pendientes para Ejecutar movimientos.feature

Para ejecutar los tests de Karate DSL (`movimientos.feature`), necesita:

1. **Base de datos PostgreSQL activa** en localhost:5432
   - Base de datos: `bankdb`
   - Usuario: `postgres`
   - Contraseña: (según configuración en `application.yml`)

2. **Datos de prueba iniciales:**
   - Crear una cuenta con número `478758`
   - Asignar un saldo inicial (ej: 10000.00)

3. **Ejecutar la aplicación Spring Boot:**
   ```bash
   mvn spring-boot:run
   # o
   java -jar target/bank-core-service-0.0.1-SNAPSHOT.jar
   ```

4. **Ejecutar los tests de Karate:**
   ```bash
   cd karate-tests
   mvn test
   ```

## Estructura de Cabeceras HTTP

**Cabecera obligatoria:** `Idempotency-Key`
- Si falta: HTTP 400 - "La clave de idempotencia (Idempotency-Key) es obligatoria"
- Si está en blanco: HTTP 400 - "La clave de idempotencia (Idempotency-Key) es obligatoria"
- Si es válida: La operación se procesa y se retorna HTTP 201 (Created)

## Notas Importantes

- El proyecto usa **Jakarta EE** (jakarta.persistence) no javax (compatible con Spring Boot 3.x)
- Java 21 con características modernas (record syntax disponible si se necesita en futuro)
- La idempotencia se gestiona mediante `idempotencyKey` único en la tabla `movimiento`
- Los movimientos de retiro se tratan como negativos internamente
- El saldo no puede ser negativo (se valida antes de guardar)
