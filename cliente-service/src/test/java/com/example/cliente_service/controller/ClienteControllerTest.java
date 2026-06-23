package com.example.cliente_service.controller;

import com.example.cliente_service.service.ClienteService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ClienteController.class)
class ClienteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ClienteService service;

    @Test
    void listar_clientes_ok() throws Exception {

        when(service.listar()).thenReturn(java.util.List.of());

        mockMvc.perform(get("/clientes"))
                .andExpect(status().isOk());
    }

    @Test
    void obtener_cliente_por_id_ok() throws Exception {

        when(service.obtenerPorId(1L))
                .thenReturn(new com.example.cliente_service.model.Cliente(
                        1L, "Juan", "juan@mail.com", "12345678", "seca"
                ));

        mockMvc.perform(get("/clientes/1"))
                .andExpect(status().isOk());
    }
}