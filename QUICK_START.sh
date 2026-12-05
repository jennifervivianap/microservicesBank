#!/bin/bash
# Script de referencia rápida para ejecutar tests Karate DSL

echo "════════════════════════════════════════════════════════════════"
echo "    BANCO MICROSERVICIOS - KARATE DSL TEST EXECUTION GUIDE     "
echo "════════════════════════════════════════════════════════════════"
echo ""

# Colores
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
CYAN='\033[0;36m'
NC='\033[0m' # No Color

echo -e "${CYAN}PASO 1: Compilar proyecto Maven${NC}"
echo "┌────────────────────────────────────────────────────────────┐"
echo "│ cd bank-core-service                                       │"
echo "│ mvn clean test-compile                                     │"
echo "└────────────────────────────────────────────────────────────┘"
echo ""

echo -e "${CYAN}PASO 2: Configurar Base de Datos PostgreSQL${NC}"
echo "┌────────────────────────────────────────────────────────────┐"
echo "│ createdb -U postgres bankdb                                │"
echo "│ psql -U postgres -d bankdb -f database/BaseDatos.sql       │"
echo "│ psql -U postgres -d bankdb -f database/datos_prueba.sql    │"
echo "└────────────────────────────────────────────────────────────┘"
echo ""

echo -e "${CYAN}PASO 3: Ejecutar aplicación Spring Boot${NC}"
echo "┌────────────────────────────────────────────────────────────┐"
echo "│ cd bank-core-service                                       │"
echo "│ mvn spring-boot:run                                        │"
echo "│ (Esperar hasta: 'Tomcat started on port(s): 8080')         │"
echo "└────────────────────────────────────────────────────────────┘"
echo ""

echo -e "${CYAN}PASO 4: Ejecutar Tests Karate DSL (en otra terminal)${NC}"
echo "┌────────────────────────────────────────────────────────────┐"
echo "│ cd karate-tests                                            │"
echo "│ mvn clean test                                             │"
echo "└────────────────────────────────────────────────────────────┘"
echo ""

echo -e "${YELLOW}VALIDACIONES MANUALES (curl)${NC}"
echo ""

echo -e "${GREEN}Test 1: Sin Idempotency-Key (debe fallar 400)${NC}"
echo "curl -X POST http://localhost:8080/api/movimientos \\"
echo "  -H 'Content-Type: application/json' \\"
echo "  -d '{\"numeroCuenta\": \"478758\", \"tipoMovimiento\": \"DEPOSITO\", \"valor\": 100}'"
echo ""

echo -e "${GREEN}Test 2: Con Idempotency-Key (debe exitoso 201)${NC}"
echo "curl -X POST http://localhost:8080/api/movimientos \\"
echo "  -H 'Content-Type: application/json' \\"
echo "  -H 'Idempotency-Key: idem-001' \\"
echo "  -d '{\"numeroCuenta\": \"478758\", \"tipoMovimiento\": \"DEPOSITO\", \"valor\": 100}'"
echo ""

echo -e "${GREEN}Test 3: Retiro sin saldo (debe fallar 400)${NC}"
echo "curl -X POST http://localhost:8080/api/movimientos \\"
echo "  -H 'Content-Type: application/json' \\"
echo "  -H 'Idempotency-Key: idem-nosaldo' \\"
echo "  -d '{\"numeroCuenta\": \"478758\", \"tipoMovimiento\": \"RETIRO\", \"valor\": 999999}'"
echo ""

echo "════════════════════════════════════════════════════════════════"
echo -e "${GREEN}✅ Todos los archivos están listos para ejecutar${NC}"
echo "════════════════════════════════════════════════════════════════"
echo ""
