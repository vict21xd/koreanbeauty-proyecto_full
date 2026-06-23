package com.example.cliente_service.service;

import com.example.cliente_service.exception.ClienteNotFoundException;
import com.example.cliente_service.model.Cliente;
import com.example.cliente_service.repository.ClienteRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ClienteService {

    private static final Logger logger =
            LoggerFactory.getLogger(ClienteService.class);

    private final ClienteRepository clienteRepository;

    public ClienteService(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    public Cliente guardar(Cliente cliente) {

        logger.info("Creando cliente: {}", cliente.getNombre());

        validar(cliente);

        Cliente saved = clienteRepository.save(cliente);

        logger.info("Cliente creado ID={}", saved.getId());

        return saved;
    }

    public List<Cliente> listar() {

        logger.info("Listando clientes");

        return clienteRepository.findAll();
    }

    public Cliente obtenerPorId(Long id) {

        logger.info("Buscando cliente ID={}", id);

        return clienteRepository.findById(id)
                .orElseThrow(() -> {
                    logger.error("Cliente no encontrado ID={}", id);
                    return new ClienteNotFoundException(id);
                });
    }

    public Cliente actualizar(Long id, Cliente cliente) {

        logger.info("Actualizando cliente ID={}", id);

        Cliente existente = obtenerPorId(id);

        cliente.setId(existente.getId());

        validar(cliente);

        Cliente actualizado = clienteRepository.save(cliente);

        logger.info("Cliente actualizado ID={}", actualizado.getId());

        return actualizado;
    }

    public void eliminar(Long id) {

        logger.info("Eliminando cliente ID={}", id);

        Cliente cliente = obtenerPorId(id);

        clienteRepository.delete(cliente);

        logger.info("Cliente eliminado ID={}", id);
    }

    public List<Cliente> listarPorTipoPiel(String tipoPiel) {

        logger.info("Buscando clientes por tipo de piel={}", tipoPiel);

        return clienteRepository.findByTipoPiel(tipoPiel);
    }

    public boolean existePorId(Long id) {

        logger.info("Verificando existencia cliente ID={}", id);

        return clienteRepository.existsById(id);
    }

    private void validar(Cliente cliente) {

        if (cliente.getNombre() == null || cliente.getNombre().isBlank()) {
            throw new IllegalArgumentException("Nombre obligatorio");
        }

        if (cliente.getCorreo() == null ||
                !cliente.getCorreo().matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            throw new IllegalArgumentException("Correo inválido");
        }

        if (cliente.getTelefono() == null ||
                !cliente.getTelefono().matches("^[0-9]{8,15}$")) {
            throw new IllegalArgumentException("Teléfono inválido");
        }

        if (cliente.getTipoPiel() == null ||
                cliente.getTipoPiel().isBlank()) {
            throw new IllegalArgumentException("Tipo de piel obligatorio");
        }
    }
}