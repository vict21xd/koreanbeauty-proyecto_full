package com.example.producto_service.controller;

import com.example.producto_service.model.Producto;
import com.example.producto_service.service.ProductoService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductoController.class)
class ProductoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductoService service;

    @Test
    void listarProductos_ok() throws Exception {

        Mockito.when(service.listar())
                .thenReturn(List.of());

        mockMvc.perform(get("/productos"))
                .andExpect(status().isOk());
    }

    @Test
    void obtenerPorId_ok() throws Exception {

        Producto p = Producto.builder()
                .id(1L)
                .nombre("Serum")
                .descripcion("Test")
                .precio(10000.0)
                .stock(10)
                .categoria("Skincare")
                .build();

        Mockito.when(service.obtenerPorId(1L))
                .thenReturn(p);

        mockMvc.perform(get("/productos/1"))
                .andExpect(status().isOk());
    }

    @Test
    void crearProducto_ok() throws Exception {

        Producto p = Producto.builder()
                .id(1L)
                .nombre("Serum")
                .descripcion("Test")
                .precio(10000.0)
                .stock(10)
                .categoria("Skincare")
                .build();

        Mockito.when(service.guardar(Mockito.any()))
                .thenReturn(p);

        mockMvc.perform(post("/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                            "nombre":"Serum",
                            "descripcion":"Test",
                            "precio":10000,
                            "stock":10,
                            "categoria":"Skincare"
                        }
                        """))
                .andExpect(status().isCreated());
    }

    @Test
    void eliminar_ok() throws Exception {

        Mockito.doNothing().when(service).eliminar(1L);

        mockMvc.perform(delete("/productos/1"))
                .andExpect(status().isNoContent());
    }
}