package com.bank.core.domain.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class ClienteTest {
    @Test
    void clienteHeredaDatosDePersonaYConservaEstado() {
        Cliente cliente = new Cliente();
        cliente.setNombre("Marianela Montalvo");
        cliente.setIdentificacion("1712345678");
        cliente.setClienteId("CLI-001");
        cliente.setContrasena("1234");
        cliente.setEstado(true);

        assertEquals("Marianela Montalvo", cliente.getNombre());
        assertEquals("1712345678", cliente.getIdentificacion());
        assertEquals("CLI-001", cliente.getClienteId());
        assertTrue(cliente.getEstado());
    }
}
