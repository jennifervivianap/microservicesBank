package com.bank.core.repository;

import com.bank.core.domain.entity.Movimiento;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface MovimientoRepository extends JpaRepository<Movimiento, Long> {
    Optional<Movimiento> findByIdempotencyKey(String idempotencyKey);
}