package com.bank.core.controller;

import com.bank.core.domain.entity.Cliente;
import com.bank.core.service.ClienteService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/clientes")
public class ClienteController {
    private final ClienteService service;
    public ClienteController(ClienteService service) { this.service = service; }
    @GetMapping public List<Cliente> listar() { return service.listar(); }
    @GetMapping("/{id}") public Cliente obtener(@PathVariable Long id) { return service.obtener(id); }
    @PostMapping public ResponseEntity<Cliente> crear(@RequestBody Cliente cliente) { return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(cliente)); }
    @PutMapping("/{id}") public Cliente actualizar(@PathVariable Long id, @RequestBody Cliente cliente) { return service.actualizar(id, cliente); }
    @DeleteMapping("/{id}") public ResponseEntity<Void> eliminar(@PathVariable Long id) { service.eliminar(id); return ResponseEntity.noContent().build(); }
}
