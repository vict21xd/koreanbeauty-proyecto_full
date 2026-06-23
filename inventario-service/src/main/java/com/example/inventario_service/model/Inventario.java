package com.example.inventario_service.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.Date;

@Entity
@Table(name = "inventario")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Inventario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long idProducto;

    @Column(nullable = false)
    private Integer stock;

    @Column(nullable = false, length = 100)
    private String ubicacion;

    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaActualizacion;
}