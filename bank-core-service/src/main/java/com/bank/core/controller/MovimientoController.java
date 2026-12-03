package com.bank.core.controller;

import com.bank.core.domain.dto.MovimientoRequest;
import com.bank.core.domain.entity.Movimiento;
import com.bank.core.service.MovimientoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/movimientos")
public class MovimientoController {

    private final MovimientoService movimientoService;

    public MovimientoController(MovimientoService movimientoService) {
        this.movimientoService = movimientoService;
    }

    @PostMapping
    public ResponseEntity<Movimiento> crearMovimiento(
            @RequestHeader(value = "Idempotency-Key", required = false) String headerIdempotencyKey,
            @RequestBody MovimientoRequest request) {

        String claveIdempotencia = (headerIdempotencyKey != null && !headerIdempotencyKey.isBlank())
                ? headerIdempotencyKey
                : request.getIdempotencyKey();

        if (claveIdempotencia == null || claveIdempotencia.isBlank()) {
            throw new IllegalArgumentException("La clave de idempotencia (Idempotency-Key) es obligatoria");
        }

        Movimiento movimientoGuardado = movimientoService.registrarMovimiento(
                request.getNumeroCuenta(),
                request.getTipoMovimiento(),
                request.getValor(),
                claveIdempotencia
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(movimientoGuardado);
    }
}