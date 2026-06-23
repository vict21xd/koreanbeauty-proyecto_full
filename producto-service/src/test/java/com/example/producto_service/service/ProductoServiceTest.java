package com.example.producto_service.service;

import com.example.producto_service.model.Producto;
import com.example.producto_service.repository.ProductoRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class ProductoServiceTest {

    @Mock
    private ProductoRepository repository;

    @InjectMocks
    private ProductoService service;

    @Test
    void guardar_ok() {

        Producto p = Producto.builder()
                .nombre("Serum")
                .descripcion("Test")
                .precio(10000.0)
                .stock(10)
                .categoria("Skincare")
                .build();

        Mockito.when(repository.save(Mockito.any()))
                .thenReturn(p);

        Producto result = service.guardar(p);

        Assertions.assertEquals("Serum", result.getNombre());
    }

    @Test
    void listar_ok() {

        Mockito.when(repository.findAll())
                .thenReturn(List.of());

        List<Producto> result = service.listar();

        Assertions.assertEquals(0, result.size());
    }

    @Test
    void obtenerPorId_ok() {

        Producto p = new Producto(1L, "Serum", "Test", 10000.0, 10, "Skincare");

        Mockito.when(repository.findById(1L))
                .thenReturn(Optional.of(p));

        Producto result = service.obtenerPorId(1L);

        Assertions.assertEquals(1L, result.getId());
    }

    @Test
    void obtenerPorId_notFound() {

        Mockito.when(repository.findById(1L))
                .thenReturn(Optional.empty());

        Assertions.assertThrows(ResponseStatusException.class,
                () -> service.obtenerPorId(1L));
    }

    @Test
    void eliminar_ok() {

        Producto p = new Producto(1L, "Serum", "Test", 10000.0, 10, "Skincare");

        Mockito.when(repository.findById(1L))
                .thenReturn(Optional.of(p));

        Mockito.doNothing().when(repository).delete(p);

        service.eliminar(1L);

        Mockito.verify(repository).delete(p);
    }
}