package com.bank.core.service;

import com.bank.core.domain.entity.Cliente;
import com.bank.core.domain.entity.Cuenta;
import com.bank.core.repository.ClienteRepository;
import com.bank.core.repository.CuentaRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class CuentaService {
    private final CuentaRepository repository;
    private final ClienteRepository clienteRepository;
    public CuentaService(CuentaRepository repository, ClienteRepository clienteRepository) { this.repository = repository; this.clienteRepository = clienteRepository; }
    public List<Cuenta> listar() { return repository.findAll(); }
    public Cuenta obtener(Long id) { return repository.findById(id).orElseThrow(() -> new IllegalArgumentException("Cuenta no encontrada: " + id)); }
    public Cuenta crear(Cuenta cuenta) {
        if (cuenta.getSaldoInicial() == null || cuenta.getSaldoInicial().compareTo(BigDecimal.ZERO) < 0) throw new IllegalArgumentException("El saldo inicial no puede ser negativo");
        validarCliente(cuenta.getClienteId()); cuenta.setId(null); return repository.save(cuenta);
    }
    public Cuenta actualizar(Long id, Cuenta datos) {
        Cuenta actual = obtener(id); validarCliente(datos.getClienteId());
        actual.setNumeroCuenta(datos.getNumeroCuenta()); actual.setTipoCuenta(datos.getTipoCuenta()); actual.setSaldoInicial(datos.getSaldoInicial()); actual.setEstado(datos.getEstado()); actual.setClienteId(datos.getClienteId());
        return repository.save(actual);
    }
    public void eliminar(Long id) { repository.delete(obtener(id)); }
    private Cliente validarCliente(String clienteId) { return clienteRepository.findByClienteId(clienteId).orElseThrow(() -> new IllegalArgumentException("Cliente no encontrado: " + clienteId)); }
}
