package com.example.pago_service.service;

import com.example.pago_service.model.Pago;
import com.example.pago_service.repository.PagoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PagoServiceTest {

    @Mock
    private PagoRepository repo;

    @InjectMocks
    private PagoService service;

    @Test
    void guardar_ok() {

        Pago pago = Pago.builder()
                .idCompra(1L)
                .monto(10000.0)
                .metodoPago("TARJETA")
                .estado("PAGADO")
                .build();

        when(repo.save(any(Pago.class))).thenAnswer(i -> i.getArgument(0));

        Pago result = service.guardar(pago);

        assertNotNull(result);
        assertEquals(1L, result.getIdCompra());
    }

    @Test
    void guardar_montoInvalido() {

        Pago pago = Pago.builder()
                .idCompra(1L)
                .monto(0.0)
                .metodoPago("TARJETA")
                .estado("PAGADO")
                .build();

        assertThrows(ResponseStatusException.class,
                () -> service.guardar(pago));
    }

    @Test
    void obtener_noExiste() {

        when(repo.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class,
                () -> service.obtenerPorId(1L));
    }
}