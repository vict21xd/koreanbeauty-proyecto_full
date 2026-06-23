package com.example.inventario_service.service;

import java.util.Date;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.example.inventario_service.model.Inventario;
import com.example.inventario_service.repository.InventarioRepository;

@Service
public class InventarioService {

    private static final Logger logger =
            LoggerFactory.getLogger(InventarioService.class);

    private final InventarioRepository repository;

    public InventarioService(InventarioRepository repository) {
        this.repository = repository;
    }

    public Inventario guardar(Inventario inventario) {

        logger.info("INICIO guardar inventario");

        validar(inventario);

        inventario.setFechaActualizacion(new Date());

        Inventario guardado = repository.save(inventario);

        logger.info("Inventario creado ID={}", guardado.getId());

        return guardado;
    }

    public List<Inventario> listar() {

        logger.info("Listando inventarios");

        List<Inventario> lista = repository.findAll();

        logger.info("Total inventarios encontrados: {}", lista.size());

        return lista;
    }

    public Inventario obtenerPorId(Long id) {

        logger.info("Buscando inventario ID={}", id);

        Inventario inventario = repository.findById(id)
                .orElseThrow(() -> {
                    logger.error("Inventario no encontrado ID={}", id);

                    return new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Inventario no encontrado"
                    );
                });

        logger.info("Inventario encontrado ID={}", id);

        return inventario;
    }

    public Inventario actualizar(Long id, Inventario inventario) {

        logger.info("Actualizando inventario ID={}", id);

        Inventario existente = obtenerPorId(id);

        validar(inventario);

        existente.setIdProducto(inventario.getIdProducto());
        existente.setStock(inventario.getStock());
        existente.setUbicacion(inventario.getUbicacion());
        existente.setFechaActualizacion(new Date());

        Inventario actualizado = repository.save(existente);

        logger.info("Inventario actualizado ID={}", id);

        return actualizado;
    }

    public void eliminar(Long id) {

        logger.info("Eliminando inventario ID={}", id);

        Inventario existente = obtenerPorId(id);

        repository.delete(existente);

        logger.info("Inventario eliminado ID={}", id);
    }

    public List<Inventario> listarPorProducto(Long idProducto) {

        logger.info("Buscando inventario por producto ID={}", idProducto);

        List<Inventario> lista = repository.findByIdProducto(idProducto);

        logger.info("Registros encontrados: {}", lista.size());

        return lista;
    }

    private void validar(Inventario inventario) {

        if (inventario.getIdProducto() == null) {

            logger.error("idProducto es obligatorio");

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "idProducto es obligatorio"
            );
        }

        if (inventario.getStock() == null) {

            logger.error("stock es obligatorio");

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "stock es obligatorio"
            );
        }

        if (inventario.getStock() < 0) {

            logger.error("stock negativo");

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "stock no puede ser negativo"
            );
        }

        if (inventario.getUbicacion() == null ||
                inventario.getUbicacion().isBlank()) {

            logger.error("ubicacion obligatoria");

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "ubicacion es obligatoria"
            );
        }
    }
}