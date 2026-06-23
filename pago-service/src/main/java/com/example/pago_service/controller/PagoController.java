package com.example.pago_service.controller;

import com.example.pago_service.dto.PagoDTO;
import com.example.pago_service.model.Pago;
import com.example.pago_service.service.PagoService;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.CollectionModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@Slf4j
@RestController
@RequestMapping("/pagos")
public class PagoController {

    private final PagoService service;

    public PagoController(PagoService service) {
        this.service = service;
    }

        @Operation(summary = "Crear pago")
        @PostMapping
        public ResponseEntity<PagoDTO> crear(@Valid @RequestBody PagoDTO dto) {

        log.info("POST /pagos - Creando pago idCompra={}", dto.getIdCompra());

        Pago pago = service.guardar(dto.toModel());

        PagoDTO response = PagoDTO.fromModel(pago);

        log.info("Pago creado correctamente id={}", pago.getId());

        return ResponseEntity.ok(response);
        }

        @Operation(summary = "Listar todos los pagos")
        @GetMapping
        public ResponseEntity<CollectionModel<EntityModel<PagoDTO>>> listar() {

                log.info("GET /pagos - Listando pagos");

                List<EntityModel<PagoDTO>> pagos = service.listar()
                        .stream()
                        .map(p -> {

                        PagoDTO dto = PagoDTO.fromModel(p);

                        return EntityModel.of(dto,
                                linkTo(methodOn(PagoController.class)
                                        .obtener(p.getId())).withSelfRel()
                        );
                        })
                        .toList();

                log.info("Total pagos encontrados: {}", pagos.size());

                return ResponseEntity.ok(CollectionModel.of(pagos));
        }


        @Operation(summary = "Obtener pago por ID")
        @GetMapping("/{id}")
        public ResponseEntity<EntityModel<PagoDTO>> obtener(@PathVariable Long id) {

                log.info("GET /pagos/{} - Buscando pago", id);

                Pago pago = service.obtenerPorId(id);
                PagoDTO dto = PagoDTO.fromModel(pago);

                EntityModel<PagoDTO> model = EntityModel.of(dto);

                model.add(linkTo(methodOn(PagoController.class)
                        .listar()).withRel("all"));

                model.add(linkTo(methodOn(PagoController.class)
                        .actualizar(id, dto)).withRel("update"));

                model.add(linkTo(methodOn(PagoController.class)
                        .eliminar(id)).withRel("delete"));

                log.info("Pago encontrado id={}", id);

                return ResponseEntity.ok(model);
        }

        @Operation(summary = "Actualizar pago")
        @PutMapping("/{id}")
                public ResponseEntity<PagoDTO> actualizar(
                        @PathVariable Long id,
                        @Valid @RequestBody PagoDTO dto) {

                        log.info("PUT /pagos/{} - Actualizando pago", id);

                        PagoDTO actualizado =
                                PagoDTO.fromModel(service.actualizar(id, dto.toModel()));

                        log.info("Pago actualizado id={}", id);

                        return ResponseEntity.ok(actualizado);
                }
        @Operation(summary = "Eliminar pago")
        @DeleteMapping("/{id}")
        public ResponseEntity<Void> eliminar(@PathVariable Long id) {

                log.warn("DELETE /pagos/{} - Eliminando pago", id);

                service.eliminar(id);

                log.info("Pago eliminado id={}", id);

                return ResponseEntity.noContent().build();
        }
            
        @Operation(summary = "Buscar pagos por estado")
        @GetMapping("/estado/{estado}")
        public ResponseEntity<List<PagoDTO>> buscar(@PathVariable String estado) {

                log.info("GET /pagos/estado/{} - Buscando pagos por estado", estado);

                List<PagoDTO> lista = service.buscarPorEstado(estado)
                        .stream()
                        .map(PagoDTO::fromModel)
                        .toList();

                log.info("Pagos encontrados con estado {}: {}", estado, lista.size());

                return ResponseEntity.ok(lista);
        }
        }