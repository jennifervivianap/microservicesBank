# Guía de Ejecución de Tests Karate DSL

## 1. Prerequisitos

### Instalación de PostgreSQL (si no está instalado)
```bash
# Windows: Descargar desde https://www.postgresql.org/download/windows/
# Docker:
docker run -d \
  --name postgres-bank \
  -e POSTGRES_DB=bankdb \
  -e POSTGRES_USER=postgres \
  -e POSTGRES_PASSWORD=tu_password \
  -p 5432:5432 \
  postgres:latest
```

### Java 21 (ya instalado)
Verificar: `java -version`

### Maven (ya disponible en C:\Tools\apache-maven-3.9.9)

## 2. Configuración de Base de Datos

### Crear la base de datos y tablas

```bash
# Conectarse a PostgreSQL
psql -U postgres -h localhost

# Dentro de psql:
CREATE DATABASE bankdb;
\c bankdb

# Ejecutar el script de creación de tablas
\i database/BaseDatos.sql

# Ejecutar el script de datos de prueba
\i database/datos_prueba.sql

# Verificar datos
SELECT * FROM cuenta WHERE numero_cuenta = '478758';
```

## 3. Compilar el Proyecto

```bash
cd C:\devMicroservices\microservicesBank\bank-core-service

# Compilación completa
mvn clean compile

# Compilación con tests (sin ejecutar)
mvn clean test-compile
```

## 4. Ejecutar la Aplicación Spring Boot

**Opción A: Desde IDE (VS Code, IntelliJ)**
```bash
# Terminal integrado en VS Code
cd bank-core-service
mvn spring-boot:run
```

**Opción B: Compilar JAR y ejecutar**
```bash
mvn clean package -DskipTests
java -jar target/bank-core-service-0.0.1-SNAPSHOT.jar
```

La aplicación estará disponible en: `http://localhost:8080`

## 5. Ejecutar Tests de Karate

En otra terminal:

```bash
cd C:\devMicroservices\microservicesBank\karate-tests

# Compilar tests
mvn clean test-compile

# Ejecutar tests
mvn test

# Ejecutar un feature específico
mvn test -Dtest=KarateRunner
```

## 6. Validar Tests Manuales (curl)

### Test 1: Registrar movimiento válido sin Idempotency-Key (debe fallar con 400)
```bash
curl -X POST http://localhost:8080/api/movimientos \
  -H "Content-Type: application/json" \
  -d '{
    "numeroCuenta": "478758",
    "tipoMovimiento": "DEPOSITO",
    "valor": 100.00
  }'
# Respuesta esperada: 400 Bad Request - "La clave de idempotencia es obligatoria"
```

### Test 2: Registrar movimiento válido CON Idempotency-Key (debe exitoso con 201)
```bash
curl -X POST http://localhost:8080/api/movimientos \
  -H "Content-Type: application/json" \
  -H "Idempotency-Key: idem-test-001" \
  -d '{
    "numeroCuenta": "478758",
    "tipoMovimiento": "DEPOSITO",
    "valor": 100.00
  }'
# Respuesta esperada: 201 Created
```

### Test 3: Reintentar con la MISMA Idempotency-Key (debe retornar el mismo movimiento)
```bash
curl -X POST http://localhost:8080/api/movimientos \
  -H "Content-Type: application/json" \
  -H "Idempotency-Key: idem-test-001" \
  -d '{
    "numeroCuenta": "478758",
    "tipoMovimiento": "DEPOSITO",
    "valor": 100.00
  }'
# Respuesta esperada: 201 Created (mismo saldo que antes)
```

### Test 4: Intentar retiro sin saldo disponible (debe fallar con 400)
```bash
curl -X POST http://localhost:8080/api/movimientos \
  -H "Content-Type: application/json" \
  -H "Idempotency-Key: idem-sin-saldo-001" \
  -d '{
    "numeroCuenta": "478758",
    "tipoMovimiento": "RETIRO",
    "valor": 999999.00
  }'
# Respuesta esperada: 400 Bad Request - "Saldo no disponible"
```

## 7. Verificar Logs

La aplicación muestra logs SQL y de Spring Boot. Buscar:
- `Compiling 13 source files` - Compilación exitosa
- `Tomcat started on port(s): 8080` - Servidor listo
- `Hibernate:` - Consultas SQL

## 8. Limpiar y Resetear

### Limpiar datos de prueba
```bash
# Desde psql:
DELETE FROM movimientos;
DELETE FROM cuenta WHERE numero_cuenta = '478758';
DELETE FROM cliente WHERE cliente_id = 'cliente-001';
DELETE FROM persona WHERE identificacion = '1234567890';
```

### Reconstruir todo
```bash
# Eliminar base de datos
DROP DATABASE IF EXISTS bankdb;

# Crear nueva y cargar datos
psql -U postgres -f database/BaseDatos.sql
psql -U postgres -d bankdb -f database/datos_prueba.sql
```

## 9. Troubleshooting

### Error: "Cannot connect to database"
```
Verificar:
- PostgreSQL está corriendo: netstat -an | find "5432"
- Credenciales correctas en application.yml
- Base de datos existe: psql -U postgres -l | grep bankdb
```

### Error: "Cannot find symbol SaldoNoDisponibleException"
```
Solución: 
- Ejecutar: mvn clean compile
- Verificar que SaldoNoDisponibleException.java existe en src/main/java/com/bank/core/exception/
```

### Error: Karate tests no encuentran features
```
Verificar estructura:
karate-tests/src/test/java/com/bank/
  ├── KarateRunner.java
  └── movimientos.feature
```

### Error: 400 "Idempotency-Key is mandatory" sin intentar leer el header
```
Verificar MovimientoController.java línea de validación:
if (claveIdempotencia == null || claveIdempotencia.isBlank())
```

## 10. Archivos Importantes

- **Configuración:** `bank-core-service/src/main/resources/application.yml`
- **Clases:** `bank-core-service/src/main/java/com/bank/core/**`
- **Tests Karate:** `karate-tests/src/test/java/com/bank/movimientos.feature`
- **BD Script:** `database/BaseDatos.sql` y `database/datos_prueba.sql`

## 11. Resultado Esperado

```
BUILD SUCCESS

Tests run: 3, Failures: 0, Skipped: 0, Errors: 0

✓ Escenario 1: Registrar movimiento válido y reintentar con idempotencia
✓ Escenario 2: Rechazar movimiento sin Idempotency-Key
✓ Escenario 3: Rechazar retiro sin saldo disponible
```
