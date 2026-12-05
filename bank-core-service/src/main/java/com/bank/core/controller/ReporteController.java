package com.bank.core.controller;

import com.bank.core.domain.entity.Cliente;
import com.bank.core.domain.entity.Cuenta;
import com.bank.core.domain.entity.Movimiento;
import com.bank.core.repository.ClienteRepository;
import com.bank.core.repository.CuentaRepository;
import com.bank.core.repository.MovimientoRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reportes")
public class ReporteController {
    private final ClienteRepository clientes;
    private final CuentaRepository cuentas;
    private final MovimientoRepository movimientos;
    public ReporteController(ClienteRepository clientes, CuentaRepository cuentas, MovimientoRepository movimientos) {
        this.clientes = clientes; this.cuentas = cuentas; this.movimientos = movimientos;
    }

    @GetMapping
    public Map<String, Object> estadoCuenta(@RequestParam String clienteId, @RequestParam String fecha) {
        String[] rango = fecha.split(",");
        if (rango.length != 2) throw new IllegalArgumentException("fecha debe tener formato yyyy-MM-dd,yyyy-MM-dd");
        LocalDate desde = LocalDate.parse(rango[0].trim());
        LocalDate hasta = LocalDate.parse(rango[1].trim());
        if (hasta.isBefore(desde)) throw new IllegalArgumentException("La fecha final no puede ser anterior a la inicial");
        Cliente cliente = clientes.findByClienteId(clienteId).orElseThrow(() -> new IllegalArgumentException("Cliente no encontrado: " + clienteId));
        LocalDateTime inicio = desde.atStartOfDay();
        LocalDateTime fin = hasta.atTime(LocalTime.MAX);
        List<Map<String, Object>> detalleCuentas = cuentas.findByClienteId(clienteId).stream().map(cuenta -> Map.<String, Object>of(
                "numeroCuenta", cuenta.getNumeroCuenta(), "tipoCuenta", cuenta.getTipoCuenta(), "saldoDisponible", cuenta.getSaldoInicial(), "estado", cuenta.getEstado(),
                "movimientos", movimientos.findByNumeroCuentaAndFechaBetweenOrderByFechaAsc(cuenta.getNumeroCuenta(), inicio, fin)
        )).collect(Collectors.toList());
        return Map.of("clienteId", cliente.getClienteId(), "cliente", cliente.getNombre(), "fechaDesde", desde, "fechaHasta", hasta, "cuentas", detalleCuentas);
    }
}
