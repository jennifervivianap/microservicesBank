package com.bank.core.service;

import com.bank.core.domain.entity.Cuenta;
import com.bank.core.domain.entity.Movimiento;
import com.bank.core.exception.SaldoNoDisponibleException;
import com.bank.core.repository.CuentaRepository;
import com.bank.core.repository.MovimientoRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.List;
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

    public List<Movimiento> listar() { return movimientoRepository.findAll(); }

    public Movimiento obtener(Long id) {
        return movimientoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Movimiento no encontrado: " + id));
    }

    @Transactional
    public Movimiento actualizar(Long id, String tipoMovimiento, BigDecimal valor) {
        Movimiento anterior = obtener(id);
        Cuenta cuenta = cuentaRepository.findByNumeroCuenta(anterior.getNumeroCuenta())
                .orElseThrow(() -> new IllegalArgumentException("Cuenta no encontrada: " + anterior.getNumeroCuenta()));
        BigDecimal saldoRevertido = cuenta.getSaldoInicial().subtract(anterior.getValor());
        BigDecimal nuevoValor = normalizarValor(tipoMovimiento, valor);
        BigDecimal nuevoSaldo = saldoRevertido.add(nuevoValor);
        if (nuevoSaldo.compareTo(BigDecimal.ZERO) < 0) throw new SaldoNoDisponibleException();
        cuenta.setSaldoInicial(nuevoSaldo);
        anterior.setTipoMovimiento(tipoMovimiento);
        anterior.setValor(nuevoValor);
        anterior.setSaldo(nuevoSaldo);
        cuentaRepository.save(cuenta);
        return movimientoRepository.save(anterior);
    }

    @Transactional
    public void eliminar(Long id) {
        Movimiento movimiento = obtener(id);
        Cuenta cuenta = cuentaRepository.findByNumeroCuenta(movimiento.getNumeroCuenta())
                .orElseThrow(() -> new IllegalArgumentException("Cuenta no encontrada: " + movimiento.getNumeroCuenta()));
        cuenta.setSaldoInicial(cuenta.getSaldoInicial().subtract(movimiento.getValor()));
        cuentaRepository.save(cuenta);
        movimientoRepository.delete(movimiento);
    }

    private BigDecimal normalizarValor(String tipoMovimiento, BigDecimal valor) {
        if (valor == null || valor.compareTo(BigDecimal.ZERO) == 0) throw new IllegalArgumentException("El valor del movimiento debe ser diferente de cero");
        String tipo = tipoMovimiento == null ? "" : tipoMovimiento.trim().toUpperCase();
        return (tipo.contains("RETIRO") || tipo.contains("DEBITO") || tipo.contains("DÉBITO")) && valor.compareTo(BigDecimal.ZERO) > 0 ? valor.negate() : valor;
    }
}
