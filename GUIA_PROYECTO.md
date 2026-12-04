# 📖 GUÍA COMPLETA - microservicesBank

## 🏗️ ESTRUCTURA DEL PROYECTO

```
microservicesBank/
├── bank-core-service/          (Java 21, Spring Boot, PostgreSQL)
│   └── src/main/java/com/bank/core/
│       ├── exception/          (SaldoNoDisponibleException)
│       ├── controller/         (MovimientoController → /api/movimientos)
│       ├── service/            (MovimientoService)
│       ├── entity/             (Movimiento JPA)
│       └── repository/         (MovimientoRepository)
├── karate-tests/               (Karate DSL tests)
│   ├── src/test/java/com/bank/
│   │   ├── KarateRunner.java   ✅ CONFIGURADO
│   │   └── movimientos.feature (3 scenarios)
│   ├── src/test/java/karate-config.js ✅ CONFIGURADO
│   └── pom.xml                 ✅ CONFIGURADO
├── database/
│   └── BaseDatos.sql           (Tabla: movimientos singular)
└── .gitignore                  ✅ Ignora target/
```

---

## ✅ CONFIGURACIÓN VERIFICADA

| Elemento | Estado | Ubicación |
|----------|--------|-----------|
| **Puerto** | 8080 ✅ | application.yml |
| **BD** | PostgreSQL bankdb ✅ | application.yml |
| **Tabla** | `movimientos` (singular) ✅ | BaseDatos.sql |
| **Idempotency-Key** | Requerido (400 si falta) ✅ | GlobalExceptionHandler.java |
| **Saldo disponible** | Validado (400 si insuficiente) ✅ | SaldoNoDisponibleException |
| **Karate Runner** | Auto-detecta features ✅ | KarateRunner.java |
| **JSON reports** | target/cucumber-json-reports/ ✅ | pom.xml |
| **HTML reports** | target/karate-reports/ ✅ | pom.xml |
| **.gitignore** | Ignora target/ ✅ | .gitignore |

---

## 🚀 INICIO RÁPIDO (3 Terminales)

### Terminal 1: Iniciar BD y servidor
```powershell
# Verificar tabla movimientos (singular) en BD
psql -U postgres -d bankdb -c "SELECT COUNT(*) FROM movimientos;"

# Iniciar servidor
cd C:\devMicroservices\microservicesBank\bank-core-service
mvn spring-boot:run
# Esperado: "Listening on port 8080"
```

### Terminal 2: Ejecutar tests (esperar 5s)
```powershell
cd C:\devMicroservices\microservicesBank\karate-tests
mvn clean test
# Esperado: Tests run: 3, Failures: 0, Errors: 0, BUILD SUCCESS
# Datos insertados en tabla bankdb.movimientos
```

### Terminal 3: Abrir reporte HTML (cuando Terminal 2 termine)
```powershell
# Reporte nativo de Karate
start "file:///C:/devMicroservices/microservicesBank/karate-tests/target/karate-reports/karate-summary.html"
```

---

## 📋 CAMBIOS RECIENTES

### 1. KarateRunner.java
- ✅ Detecta específicamente `com/bank/movimientos.feature`
- ✅ `.outputCucumberJson(true)` → JSON en `target/cucumber-json-reports/`
- ✅ `.outputHtmlReport(true)` → HTML nativo en `target/karate-reports/`

### 2. karate-config.js
- ✅ Logs pretty request/response en consola
- ✅ URL base: `http://localhost:8080`

### 3. pom.xml
- ✅ `<testResources>` incluye `src/test/resources` (donde viven los .feature)
- ✅ Maven-surefire ejecuta `KarateRunner.java`
- ✅ Reporte HTML generado nativamente por Karate

### 4. .gitignore
- ✅ Agregado: `target/` (ignora todas las carpetas target/)

---

## 📂 FEATURES Y RECURSOS

| Elemento | Ubicación | Estado |
|----------|-----------|--------|
| **Feature** | `src/test/resources/com/bank/movimientos.feature` | ✅ 3 scenarios |
| **BD Table** | `bankdb.movimientos` (singular) | ✅ Datos insertados por tests |
| **Runner** | `src/test/java/com/bank/KarateRunner.java` | ✅ Ejecuta feature |

---

## 📊 REPORTES Y COMANDOS

### Verificar con mvn test

```powershell
# Opción 1: Completa con reporte HTML
mvn clean test

# Opción 2: Solo tests (sin limpiar)
mvn test -Dtest=KarateRunner

# Opción 3: Tests con logs detallados
mvn test -Dtest=KarateRunner -X

# Opción 4: Generar solo HTML (sin re-ejecutar)
mvn verify
```

### Ubicación de reportes
- **JSON:** `target/cucumber-json-reports/com.bank.KarateRunner.json`
- **HTML:** `target/karate-reports/karate-summary.html` ← **ABRIR AQUÍ**

### Verificación manual
```powershell
# Listar reportes HTML
Get-ChildItem C:\devMicroservices\microservicesBank\karate-tests\target\karate-reports\

# Listar JSON
Get-ChildItem C:\devMicroservices\microservicesBank\karate-tests\target\cucumber-json-reports\
```

---

## 🔧 BASE DE DATOS

### Verificar conexión
```powershell
# Listar bases de datos
psql -U postgres -c "\l"

# Listar tablas en bankdb
psql -U postgres -d bankdb -c "\dt"

# Ver registros
psql -U postgres -d bankdb -c "SELECT * FROM movimientos LIMIT 5;"

# Limpiar datos (opcional)
psql -U postgres -d bankdb -c "TRUNCATE TABLE movimientos CASCADE;"
```

**Esperado:**
- Base de datos: `bankdb` ✅
- Tabla: `movimientos` (singular, no duplicada) ✅
- Columnas: id, numero_cuenta, tipo_movimiento, valor, saldo, idempotency_key, fecha_creacion

---

## 🚨 TROUBLESHOOTING

| Problema | Solución |
|----------|----------|
| Connection refused on 8080 | Verificar: `curl http://localhost:8080/actuator/health` |
| No such table: movimientos | Ejecutar `psql -d bankdb -c "\dt"` |
| Cannot find symbol | Ejecutar `mvn test-compile` y revisar output |
| Idempotency-Key rejected | Revisar GlobalExceptionHandler.java |
| SaldoNoDisponibleException not found | Verificar: `com/bank/core/exception/` |
| index.html no existe | Ejecutar `mvn verify` después de `mvn test` |
| Tests se ejecutan dos veces | Eliminar duplicado: `features/movimientos.feature` |

---

## ✅ CHECKLIST FINAL

- [ ] PostgreSQL corriendo
- [ ] `bankdb.movimientos` tabla existe
- [ ] `bank-core-service` compilado (`mvn test-compile`)
- [ ] `bank-core-service` corriendo en puerto 8080
- [ ] `karate-tests` compilado
- [ ] `mvn test` ejecutado exitosamente (3/3 scenarios pass)
- [ ] Reporte HTML generado en `target/karate-reports/index.html`
- [ ] `.gitignore` ignora `target/`

---

## 📌 NOTAS

- **Idempotency-Key es obligatoria** en headers de POST a `/api/movimientos`
- **Tabla única en DB:** `movimientos` (no `movimiento`)
- **URL base:** `http://localhost:8080`
- **Reportes:** Se generan automáticamente en fase `verify`
- **Features:** Detectados automáticamente desde `src/test/java/com/bank/`
