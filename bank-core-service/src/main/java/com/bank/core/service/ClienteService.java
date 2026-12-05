package com.bank.core.service;

import com.bank.core.domain.entity.Cliente;
import com.bank.core.repository.ClienteRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ClienteService {
    private final ClienteRepository repository;
    public ClienteService(ClienteRepository repository) { this.repository = repository; }
    public List<Cliente> listar() { return repository.findAll(); }
    public Cliente obtener(Long id) { return repository.findById(id).orElseThrow(() -> new IllegalArgumentException("Cliente no encontrado: " + id)); }
    public Cliente crear(Cliente cliente) { cliente.setId(null); return repository.save(cliente); }
    public Cliente actualizar(Long id, Cliente datos) {
        Cliente actual = obtener(id);
        actual.setNombre(datos.getNombre()); actual.setGenero(datos.getGenero()); actual.setEdad(datos.getEdad());
        actual.setIdentificacion(datos.getIdentificacion()); actual.setDireccion(datos.getDireccion()); actual.setTelefono(datos.getTelefono());
        actual.setClienteId(datos.getClienteId()); actual.setContrasena(datos.getContrasena()); actual.setEstado(datos.getEstado());
        return repository.save(actual);
    }
    public void eliminar(Long id) { repository.delete(obtener(id)); }
}
