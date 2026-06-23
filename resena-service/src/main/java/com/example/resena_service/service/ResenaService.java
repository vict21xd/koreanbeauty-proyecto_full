package com.example.resena_service.service;

import com.example.resena_service.dto.ResenaDto;
import com.example.resena_service.exception.ResourceNotFoundException;
import com.example.resena_service.model.Resena;
import com.example.resena_service.repository.ResenaRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;  

import lombok.extern.slf4j.Slf4j;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ResenaService {

    private final ResenaRepository repository;
    private final WebClient webClient;

    private final String PRODUCTO_URL = "/productos";
    private final String CLIENTE_URL = "/clientes";

    public List<ResenaDto> listar() {

        log.info("INICIO listar reseñas");

        List<ResenaDto> lista = repository.findAll()
                .stream()
                .map(this::toDTO)
                .toList();

        log.info("FIN listar: {} registros", lista.size());

        return lista;
    }

    public ResenaDto buscarPorId(Long id) {

        log.info("Buscar reseña ID={}", id);

        Resena resena = repository.findById(id)
                .orElseThrow(() -> {
                    log.warn("No encontrada ID={}", id);
                    return new ResourceNotFoundException("Reseña no encontrada: " + id);
                });

        return toDTO(resena);
    }

    public ResenaDto guardar(ResenaDto dto) {

        log.info("Crear reseña cliente={} producto={}",
                dto.getClienteId(), dto.getProductoId());

        validar(dto.getPuntuacion());
        validarProducto(dto.getProductoId());
        validarCliente(dto.getClienteId());

        Resena resena = Resena.builder()
                .clienteId(dto.getClienteId())
                .productoId(dto.getProductoId())
                .puntuacion(dto.getPuntuacion())
                .comentario(dto.getComentario())
                .fecha(LocalDate.now())
                .build();

        Resena saved = repository.save(resena);

        log.info("Reseña creada ID={}", saved.getId());

        return toDTO(saved);
    }

    public ResenaDto actualizar(Long id, ResenaDto dto) {

        log.info("Actualizar reseña ID={}", id);

        Resena resena = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No encontrada"));

        validar(dto.getPuntuacion());

        resena.setPuntuacion(dto.getPuntuacion());
        resena.setComentario(dto.getComentario());

        return toDTO(repository.save(resena));
    }

    public void eliminar(Long id) {

        log.info("Eliminar reseña ID={}", id);

        Resena resena = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No encontrada"));

        repository.delete(resena);
    }

    private void validar(Integer puntuacion) {
        if (puntuacion == null || puntuacion < 1 || puntuacion > 5) {
            throw new IllegalArgumentException("Puntuación debe ser 1-5");
        }
    }

    private void validarProducto(Long id) {
        webClient.get()
                .uri(PRODUCTO_URL + "/" + id)
                .retrieve()
                .bodyToMono(String.class)
                .block();
    }

    private void validarCliente(Long id) {
        webClient.get()
                .uri(CLIENTE_URL + "/" + id)
                .retrieve()
                .bodyToMono(String.class)
                .block();
    }

    private ResenaDto toDTO(Resena r) {
        return ResenaDto.builder()
                .id(r.getId())
                .clienteId(r.getClienteId())
                .productoId(r.getProductoId())
                .puntuacion(r.getPuntuacion())
                .comentario(r.getComentario())
                .fecha(r.getFecha())
                .build();
    }
}