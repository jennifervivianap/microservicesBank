package com.bank.core.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.bank.core.domain.entity.Cliente;
import com.bank.core.domain.entity.Cuenta;
import com.bank.core.exception.SaldoNoDisponibleException;
import com.bank.core.repository.ClienteRepository;
import com.bank.core.repository.CuentaRepository;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class MovimientoServiceIntegrationTest {
    @Autowired private MovimientoService movimientos;
    @Autowired private ClienteRepository clientes;
    @Autowired private CuentaRepository cuentas;

    @BeforeEach
    void prepararDatos() {
        cuentas.deleteAll(); clientes.deleteAll();
        Cliente cliente = new Cliente();
        cliente.setNombre("Jose Lema"); cliente.setGenero("M"); cliente.setEdad(30); cliente.setIdentificacion("0102030405");
        cliente.setDireccion("Otavalo"); cliente.setTelefono("0999999999"); cliente.setClienteId("CLI-TEST"); cliente.setContrasena("1234"); cliente.setEstado(true);
        clientes.save(cliente);
        Cuenta cuenta = new Cuenta();
        cuenta.setNumeroCuenta("478758"); cuenta.setTipoCuenta("Ahorro"); cuenta.setSaldoInicial(new BigDecimal("100.00")); cuenta.setEstado(true); cuenta.setClienteId("CLI-TEST");
        cuentas.save(cuenta);
    }

    @Test
    void registraMovimientoActualizaSaldoYRechazaSobregiro() {
        movimientos.registrarMovimiento("478758", "Retiro", new BigDecimal("40.00"), "idem-1");
        assertEquals(0, cuentas.findByNumeroCuenta("478758").orElseThrow().getSaldoInicial().compareTo(new BigDecimal("60.00")));
        assertThrows(SaldoNoDisponibleException.class, () -> movimientos.registrarMovimiento("478758", "Retiro", new BigDecimal("61.00"), "idem-2"));
    }
}
