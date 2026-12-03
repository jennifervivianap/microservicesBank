package com.bank.core.service;

import com.bank.core.domain.entity.Cuenta;
import com.bank.core.domain.entity.Movimiento;
import com.bank.core.exception.SaldoNoDisponibleException;
import com.bank.core.repository.CuentaRepository;
import com.bank.core.repository.MovimientoRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MovimientoService {

    private final CuentaRepository cuentaRepository;
    private final MovimientoRepository movimientoRepository;

    public MovimientoService(CuentaRepository cuentaRepository, MovimientoRepository movimientoRepository) {
        this.cuentaRepository = cuentaRepository;
        this.movimientoRepository = movimientoRepository;
    }

    @Transactional
    public Movimiento registrarMovimiento(String numeroCuenta, String tipoMovimiento, BigDecimal valor, String idempotencyKey) {
        // 1. Verificar si esta operación ya fue procesada antes (idempotencia)
        Optional<Movimiento> existente = movimientoRepository.findByIdempotencyKey(idempotencyKey);
        if (existente.isPresent()) {
            return existente.get();
        }

        // 2. Buscar la cuenta
        Cuenta cuenta = cuentaRepository.findByNumeroCuenta(numeroCuenta)
                .orElseThrow(() -> new IllegalArgumentException("Cuenta no encontrada: " + numeroCuenta));

        BigDecimal saldoActual = cuenta.getSaldoInicial();
        BigDecimal montoOperacion = valor;

        // Si el tipo indica retiro/debito y el valor viene positivo, lo convertimos a negativo para restar
        String tipoNormalizado = tipoMovimiento == null ? "" : tipoMovimiento.trim().toUpperCase();
        if ((tipoNormalizado.contains("RETIRO") || tipoNormalizado.contains("DEBITO") || tipoNormalizado.contains("DÉBITO"))
                && montoOperacion.compareTo(BigDecimal.ZERO) > 0) {
            montoOperacion = montoOperacion.negate();
        }

        BigDecimal nuevoSaldo = saldoActual.add(montoOperacion);

        // 3. Validar saldo disponible
        if (nuevoSaldo.compareTo(BigDecimal.ZERO) < 0) {
            throw new SaldoNoDisponibleException();
        }

        // 4. Actualizar saldo de la cuenta y registrar el movimiento
        cuenta.setSaldoInicial(nuevoSaldo);
        cuentaRepository.save(cuenta);

        Movimiento movimiento = new Movimiento();
        movimiento.setFecha(LocalDateTime.now());
        movimiento.setTipoMovimiento(tipoMovimiento);
        movimiento.setValor(montoOperacion);
        movimiento.setSaldo(nuevoSaldo);
        movimiento.setIdempotencyKey(idempotencyKey);
        movimiento.setNumeroCuenta(numeroCuenta);

        return movimientoRepository.save(movimiento);
    }
}