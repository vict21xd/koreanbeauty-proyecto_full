package com.example.cliente_service.service;

import com.example.cliente_service.model.Cliente;
import com.example.cliente_service.repository.ClienteRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClienteServiceTest {

    @Mock
    private ClienteRepository repository;

    @InjectMocks
    private ClienteService service;

    @Test
    void guardar_cliente_ok() {
        Cliente cliente = new Cliente(1L, "Juan", "juan@mail.com", "12345678", "seca");

        when(repository.save(any(Cliente.class))).thenReturn(cliente);

        Cliente result = service.guardar(cliente);

        assertNotNull(result);
        assertEquals("Juan", result.getNombre());
        verify(repository, times(1)).save(cliente);
    }

    @Test
    void obtener_por_id_ok() {
        Cliente cliente = new Cliente(1L, "Juan", "juan@mail.com", "12345678", "seca");

        when(repository.findById(1L)).thenReturn(Optional.of(cliente));

        Cliente result = service.obtenerPorId(1L);

        assertEquals(1L, result.getId());
    }
}