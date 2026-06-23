package com.example.compra_service.controller;

import com.example.compra_service.dto.CompraDTO;
import com.example.compra_service.model.Compra;
import com.example.compra_service.service.CompraService;

import io.swagger.v3.oas.annotations.Operation;

import jakarta.validation.Valid;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.CollectionModel;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@RestController
@RequestMapping("/compras")
public class CompraController {

    private static final Logger logger =
            LoggerFactory.getLogger(CompraController.class);

    private final CompraService service;

    public CompraController(CompraService service) {
        this.service = service;
    }

    @Operation(summary = "Crear compra")
    @PostMapping
    public ResponseEntity<CompraDTO> crear(
            @Valid @RequestBody CompraDTO dto) {

        logger.info("POST /compras");

        Compra compra = service.guardar(dto.toModel());

        logger.info("Compra creada ID={}", compra.getId());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(CompraDTO.fromModel(compra));
    }

    @Operation(summary = "Listar compras")
    @GetMapping
    public ResponseEntity<CollectionModel<EntityModel<CompraDTO>>> listar() {

        logger.info("GET /compras");

        List<EntityModel<CompraDTO>> compras = service.listar()
                .stream()
                .map(c -> EntityModel.of(
                        CompraDTO.fromModel(c),
                        linkTo(methodOn(CompraController.class)
                                .obtener(c.getId()))
                                .withSelfRel()
                ))
                .toList();

        logger.info("Compras encontradas: {}", compras.size());

        return ResponseEntity.ok(
                CollectionModel.of(
                        compras,
                        linkTo(methodOn(CompraController.class).listar())
                                .withSelfRel()
                )
        );
    }

    @Operation(summary = "Obtener compra por ID")
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<CompraDTO>> obtener(
            @PathVariable Long id) {

        logger.info("GET /compras/{}", id);

        Compra compra = service.obtenerPorId(id);

        EntityModel<CompraDTO> model =
                EntityModel.of(CompraDTO.fromModel(compra));

        model.add(
                linkTo(methodOn(CompraController.class)
                        .obtener(id))
                        .withSelfRel()
        );

        model.add(
                linkTo(methodOn(CompraController.class)
                        .listar())
                        .withRel("all")
        );

        model.add(
                linkTo(methodOn(CompraController.class)
                        .actualizar(id, CompraDTO.fromModel(compra)))
                        .withRel("update")
        );

        model.add(
                linkTo(methodOn(CompraController.class)
                        .eliminar(id))
                        .withRel("delete")
        );

        return ResponseEntity.ok(model);
    }

    @Operation(summary = "Actualizar compra")
    @PutMapping("/{id}")
    public ResponseEntity<CompraDTO> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody CompraDTO dto) {

        logger.info("PUT /compras/{}", id);

        Compra actualizada =
                service.actualizar(id, dto.toModel());

        logger.info("Compra actualizada ID={}", id);

        return ResponseEntity.ok(
                CompraDTO.fromModel(actualizada)
        );
    }

    @Operation(summary = "Eliminar compra")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
            @PathVariable Long id) {

        logger.info("DELETE /compras/{}", id);

        service.eliminar(id);

        logger.info("Compra eliminada ID={}", id);

        return ResponseEntity.noContent().build();
    }
}