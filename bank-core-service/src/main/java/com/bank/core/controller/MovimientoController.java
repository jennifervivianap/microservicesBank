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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import java.util.List;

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

    @GetMapping
    public List<Movimiento> listar() { return movimientoService.listar(); }

    @GetMapping("/{id}")
    public Movimiento obtener(@PathVariable Long id) { return movimientoService.obtener(id); }

    @PutMapping("/{id}")
    public Movimiento actualizar(@PathVariable Long id, @RequestBody MovimientoRequest request) {
        return movimientoService.actualizar(id, request.getTipoMovimiento(), request.getValor());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        movimientoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
