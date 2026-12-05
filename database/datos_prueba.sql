-- Script de datos de prueba para Karate tests
-- Ejecutar después de BaseDatos.sql

-- Insertar una persona de prueba
INSERT INTO persona (nombre, genero, edad, identificacion, direccion, telefono)
VALUES ('Juan Pérez', 'M', 30, '1234567890', 'Calle Principal 123', '+34 666 777 888')
ON CONFLICT (identificacion) DO NOTHING;

-- Insertar cliente de prueba
INSERT INTO cliente (id, cliente_id, contrasena, estado)
SELECT p.id, 'cliente-001', 'password123', true
FROM persona p
WHERE p.identificacion = '1234567890'
  AND NOT EXISTS (SELECT 1 FROM cliente WHERE cliente_id = 'cliente-001')
ON CONFLICT (cliente_id) DO NOTHING;

-- Insertar cuenta de prueba para Karate tests
INSERT INTO cuenta (numero_cuenta, tipo_cuenta, saldo_inicial, estado, cliente_id)
VALUES ('478758', 'AHORRO', 10000.00, true, 'cliente-001')
ON CONFLICT (numero_cuenta) DO NOTHING;

-- Verificar datos insertados
SELECT 'Personas:' as tabla; SELECT COUNT(*) FROM persona;
SELECT 'Clientes:' as tabla; SELECT COUNT(*) FROM cliente;
SELECT 'Cuentas:' as tabla; SELECT COUNT(*) FROM cuenta;
SELECT 'Cuenta de prueba:' as info; 
SELECT numero_cuenta, tipo_cuenta, saldo_inicial, estado FROM cuenta WHERE numero_cuenta = '478758';
