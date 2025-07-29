package com.tripservice.tripservice.Entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "domicilios", schema = "tripservicedb", indexes = {
        @Index(name = "PROVINCIA", columnList = "PROVINCIA")
})
public class Domicilio {
    @Id
    @Column(name = "IDDOMICILIO", nullable = false)
    private Long id;

    @Column(name = "DIRECCION", nullable = false, length = 60)
    private String direccion;

    @Column(name = "LOCALIDAD", nullable = false, length = 60)
    private String localidad;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "PROVINCIA", nullable = false)
    private Provincia provincia;

    @Column(name = "UBICACION")
    private String ubicacion;

    @Column(name = "OBSERVACIONES", length = 100)
    private String observaciones;

}