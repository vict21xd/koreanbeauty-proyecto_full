package com.example.pago_service.controller;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;

class PagoControllerTest {

    @Test
    void controller_carga() {
        PagoController controller = new PagoController(null);
        assertNotNull(controller);
    }
}