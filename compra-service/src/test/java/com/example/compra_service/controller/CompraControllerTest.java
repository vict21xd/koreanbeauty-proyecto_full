package com.example.compra_service.controller;

import com.example.compra_service.dto.CompraDTO;
import com.example.compra_service.service.CompraService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.Date;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CompraController.class)
class CompraControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CompraService service;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldCreateCompra() throws Exception {

        CompraDTO dto = new CompraDTO();
        dto.setIdCliente(1L);
        dto.setFechaCompra(new Date());
        dto.setDetalles(Collections.emptyList());

        Mockito.when(service.guardar(Mockito.any()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        mockMvc.perform(post("/compras")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated());
    }

    @Test
    void shouldListCompras() throws Exception {

        Mockito.when(service.listar())
                .thenReturn(Collections.emptyList());

        mockMvc.perform(get("/compras"))
                .andExpect(status().isOk());
    }

    @Test
    void shouldGetCompraById() throws Exception {

        Mockito.when(service.obtenerPorId(1L))
                .thenThrow(new RuntimeException()); // simple para test base

        mockMvc.perform(get("/compras/1"))
                .andExpect(status().isInternalServerError());
    }
}