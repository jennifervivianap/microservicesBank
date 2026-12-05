package com.bank.core.repository;

import com.bank.core.domain.entity.Movimiento;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.time.LocalDateTime;
import java.util.List;

public interface MovimientoRepository extends JpaRepository<Movimiento, Long> {
    Optional<Movimiento> findByIdempotencyKey(String idempotencyKey);
    List<Movimiento> findByNumeroCuentaAndFechaBetweenOrderByFechaAsc(String numeroCuenta, LocalDateTime desde, LocalDateTime hasta);
}
