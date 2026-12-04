package com.bank.core.controller;

import com.bank.core.domain.dto.MovimientoRequest;
import com.bank.core.domain.entity.Movimiento;
import com.bank.core.exception.GlobalExceptionHandler;
import com.bank.core.exception.SaldoNoDisponibleException;
import com.bank.core.service.MovimientoService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.http.MediaType.APPLICATION_JSON;

@ExtendWith(MockitoExtension.class)
class MovimientoControllerTest {

    private MockMvc mockMvc;

    @Mock
    private MovimientoService movimientoService;

    private ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new MovimientoController(movimientoService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void testCrearMovimientoExitoso() throws Exception {
        Movimiento movimientoMock = new Movimiento();
        movimientoMock.setId(1L);
        movimientoMock.setNumeroCuenta("478758");
        movimientoMock.setTipoMovimiento("DEPOSITO");
        movimientoMock.setValor(BigDecimal.valueOf(100.00));
        movimientoMock.setSaldo(BigDecimal.valueOf(1100.00));
        movimientoMock.setIdempotencyKey("idem-test-001");

        MovimientoRequest request = new MovimientoRequest();
        request.setNumeroCuenta("478758");
        request.setTipoMovimiento("DEPOSITO");
        request.setValor(BigDecimal.valueOf(100.00));

        when(movimientoService.registrarMovimiento(eq("478758"), eq("DEPOSITO"), 
                eq(BigDecimal.valueOf(100.00)), anyString()))
                .thenReturn(movimientoMock);

        mockMvc.perform(post("/api/movimientos")
                .header("Idempotency-Key", "idem-test-001")
                .contentType(APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.numeroCuenta").value("478758"))
                .andExpect(jsonPath("$.saldo").value(1100.00))
                .andExpect(jsonPath("$.idempotencyKey").value("idem-test-001"));
    }

    @Test
    void testCrearMovimientoSinIdempotencyKeyFalla() throws Exception {
        MovimientoRequest request = new MovimientoRequest();
        request.setNumeroCuenta("478758");
        request.setTipoMovimiento("RETIRO");
        request.setValor(BigDecimal.valueOf(50.00));

        mockMvc.perform(post("/api/movimientos")
                .contentType(APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void testCrearMovimientoSaldoNoDisponible() throws Exception {
        MovimientoRequest request = new MovimientoRequest();
        request.setNumeroCuenta("478758");
        request.setTipoMovimiento("RETIRO");
        request.setValor(BigDecimal.valueOf(999999.00));

        when(movimientoService.registrarMovimiento(eq("478758"), eq("RETIRO"), 
                eq(BigDecimal.valueOf(999999.00)), anyString()))
                .thenThrow(new SaldoNoDisponibleException("Saldo no disponible"));

        mockMvc.perform(post("/api/movimientos")
                .header("Idempotency-Key", "idem-sin-saldo-001")
                .contentType(APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Saldo no disponible"));
    }
}
