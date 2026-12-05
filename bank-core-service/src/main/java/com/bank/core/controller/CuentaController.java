package com.bank.core.controller;

import com.bank.core.domain.entity.Cuenta;
import com.bank.core.service.CuentaService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cuentas")
public class CuentaController {
    private final CuentaService service;
    public CuentaController(CuentaService service) { this.service = service; }
    @GetMapping public List<Cuenta> listar() { return service.listar(); }
    @GetMapping("/{id}") public Cuenta obtener(@PathVariable Long id) { return service.obtener(id); }
    @PostMapping public ResponseEntity<Cuenta> crear(@RequestBody Cuenta cuenta) { return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(cuenta)); }
    @PutMapping("/{id}") public Cuenta actualizar(@PathVariable Long id, @RequestBody Cuenta cuenta) { return service.actualizar(id, cuenta); }
    @DeleteMapping("/{id}") public ResponseEntity<Void> eliminar(@PathVariable Long id) { service.eliminar(id); return ResponseEntity.noContent().build(); }
}
