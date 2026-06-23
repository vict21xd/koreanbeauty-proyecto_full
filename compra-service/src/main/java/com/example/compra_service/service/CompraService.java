package com.example.compra_service.service;

import com.example.compra_service.exception.BadRequestException;
import com.example.compra_service.exception.ResourceNotFoundException;
import com.example.compra_service.model.Compra;
import com.example.compra_service.model.DetalleCompra;
import com.example.compra_service.repository.CompraRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import org.springframework.web.reactive.function.client.WebClient;

import java.util.Date;
import java.util.List;

@Service
public class CompraService {

    private static final Logger logger =
            LoggerFactory.getLogger(CompraService.class);

    private final CompraRepository repo;
    private final WebClient webClient;

    @Value("${api.base-url-cliente}")
    private String baseClienteUrl;

    @Value("${api.base-url-producto}")
    private String baseProductoUrl;

    @Value("${api.cliente.exists}")
    private String clienteExistsPath;

    @Value("${api.producto.exists}")
    private String productoExistsPath;

    public CompraService(
            CompraRepository repo,
            WebClient webClient) {

        this.repo = repo;
        this.webClient = webClient;
    }

    public Compra guardar(Compra compra) {

        logger.info("Creando compra cliente={}",
                compra.getIdCliente());

        validar(compra);

        calcularTotales(compra);

        Compra guardada = repo.save(compra);

        logger.info("Compra creada ID={}",
                guardada.getId());

        return guardada;
    }

    public List<Compra> listar() {

        logger.info("Listando compras");

        return repo.findAll();
    }

    public Compra obtenerPorId(Long id) {

        logger.info("Buscando compra ID={}", id);

        return repo.findById(id)
                .orElseThrow(() -> {

                    logger.error(
                            "Compra no encontrada ID={}",
                            id);

                    return new ResourceNotFoundException(
                            "Compra no encontrada"
                    );
                });
    }

    public Compra actualizar(Long id, Compra compra) {

        logger.info("Actualizando compra ID={}", id);

        Compra existente = obtenerPorId(id);

        compra.setId(existente.getId());

        validar(compra);

        calcularTotales(compra);

        Compra actualizada = repo.save(compra);

        logger.info("Compra actualizada ID={}", id);

        return actualizada;
    }

    public void eliminar(Long id) {

        logger.info("Eliminando compra ID={}", id);

        Compra compra = obtenerPorId(id);

        repo.delete(compra);

        logger.info("Compra eliminada ID={}", id);
    }

    private void validar(Compra compra) {

        if (compra.getIdCliente() == null) {
            throw new BadRequestException(
                    "Cliente obligatorio"
            );
        }

        if (compra.getDetalles() == null ||
                compra.getDetalles().isEmpty()) {

            throw new BadRequestException(
                    "Debe incluir productos"
            );
        }

        validarCliente(compra.getIdCliente());

        for (DetalleCompra detalle :
                compra.getDetalles()) {

            if (detalle.getIdProducto() == null) {
                throw new BadRequestException(
                        "Producto obligatorio"
                );
            }

            if (detalle.getCantidad() == null ||
                    detalle.getCantidad() <= 0) {

                throw new BadRequestException(
                        "Cantidad inválida"
                );
            }

            if (detalle.getPrecioUnitario() == null ||
                    detalle.getPrecioUnitario() <= 0) {

                throw new BadRequestException(
                        "Precio inválido"
                );
            }

            validarProducto(detalle.getIdProducto());

            detalle.setCompra(compra);
        }
    }

    private void validarCliente(Long idCliente) {

        Boolean existe = webClient.get()
                .uri(String.format(
                        baseClienteUrl + clienteExistsPath,
                        idCliente))
                .retrieve()
                .bodyToMono(Boolean.class)
                .block();

        if (Boolean.FALSE.equals(existe)) {

            throw new BadRequestException(
                    "Cliente no existe"
            );
        }
    }

    private void validarProducto(Long idProducto) {

        Boolean existe = webClient.get()
                .uri(String.format(
                        baseProductoUrl + productoExistsPath,
                        idProducto))
                .retrieve()
                .bodyToMono(Boolean.class)
                .block();

        if (Boolean.FALSE.equals(existe)) {

            throw new BadRequestException(
                    "Producto no existe"
            );
        }
    }

    private void calcularTotales(Compra compra) {

        double total = 0;

        for (DetalleCompra detalle :
                compra.getDetalles()) {

            double subtotal =
                    detalle.getCantidad()
                            * detalle.getPrecioUnitario();

            detalle.setSubtotal(subtotal);

            total += subtotal;
        }

        compra.setTotal(total);

        if (compra.getFechaCompra() == null) {
            compra.setFechaCompra(new Date());
        }
    }

    public Double totalEnRango(Date inicio, Date fin) {

        return repo.findByFechaCompraBetween(
                        inicio,
                        fin)
                .stream()
                .mapToDouble(c ->
                        c.getTotal() == null
                                ? 0
                                : c.getTotal())
                .sum();
    }
}