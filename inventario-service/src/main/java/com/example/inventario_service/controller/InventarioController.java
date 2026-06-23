package com.example.inventario_service.controller;

import java.util.List;

import jakarta.validation.Valid;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

import io.swagger.v3.oas.annotations.Operation;

import com.example.inventario_service.dto.InventarioDTO;
import com.example.inventario_service.model.Inventario;
import com.example.inventario_service.service.InventarioService;

@RestController
@RequestMapping("/inventarios")
public class InventarioController {

    private static final Logger logger =
            LoggerFactory.getLogger(InventarioController.class);

    private final InventarioService service;

    public InventarioController(InventarioService service) {
        this.service = service;
    }

    @Operation(summary = "Crear inventario")
    @PostMapping
    public ResponseEntity<InventarioDTO> crear(
            @Valid @RequestBody InventarioDTO dto) {

        logger.info("POST /inventarios");

        Inventario saved = service.guardar(dto.toModel());

        logger.info("Inventario creado ID={}", saved.getId());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(InventarioDTO.fromModel(saved));
    }

    @Operation(summary = "Listar inventarios")
    @GetMapping
    public ResponseEntity<List<EntityModel<InventarioDTO>>> listar() {

        logger.info("GET /inventarios");

        List<EntityModel<InventarioDTO>> lista = service.listar()
                .stream()
                .map(i -> EntityModel.of(
                        InventarioDTO.fromModel(i),
                        linkTo(methodOn(InventarioController.class)
                                .obtener(i.getId())).withSelfRel()
                ))
                .toList();

        logger.info("Total inventarios: {}", lista.size());

        return ResponseEntity.ok(lista);
    }

    @Operation(summary = "Obtener inventario por ID")
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<InventarioDTO>> obtener(
            @PathVariable Long id) {

        logger.info("GET /inventarios/{}", id);

        InventarioDTO dto =
                InventarioDTO.fromModel(service.obtenerPorId(id));

        EntityModel<InventarioDTO> model = EntityModel.of(dto);

        model.add(linkTo(methodOn(InventarioController.class)
                .obtener(id)).withSelfRel());

        model.add(linkTo(methodOn(InventarioController.class)
                .listar()).withRel("all"));

        model.add(linkTo(methodOn(InventarioController.class)
                .actualizar(id, dto)).withRel("update"));

        model.add(linkTo(methodOn(InventarioController.class)
                .eliminar(id)).withRel("delete"));

        return ResponseEntity.ok(model);
    }

    @Operation(summary = "Actualizar inventario")
    @PutMapping("/{id}")
    public ResponseEntity<InventarioDTO> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody InventarioDTO dto) {

        logger.info("PUT /inventarios/{}", id);

        return ResponseEntity.ok(
                InventarioDTO.fromModel(
                        service.actualizar(id, dto.toModel())
                )
        );
    }

    @Operation(summary = "Eliminar inventario")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {

        logger.info("DELETE /inventarios/{}", id);

        service.eliminar(id);

        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Consultar stock total por producto")
    @GetMapping("/producto/{id}/stock")
    public ResponseEntity<Integer> stock(@PathVariable Long id) {

        logger.info("GET /inventarios/producto/{}/stock", id);

        int total = service.listarPorProducto(id)
                .stream()
                .mapToInt(i -> i.getStock() == null ? 0 : i.getStock())
                .sum();

        return ResponseEntity.ok(total);
    }
}