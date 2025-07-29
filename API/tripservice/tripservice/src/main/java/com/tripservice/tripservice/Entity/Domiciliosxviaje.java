package com.tripservice.tripservice.Entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "domiciliosxviaje", schema = "tripservicedb", indexes = {
        @Index(name = "DOMICILIO", columnList = "DOMICILIO")
})
public class Domiciliosxviaje {
    @EmbeddedId
    private DomiciliosxviajeId id;

    @MapsId("viaje")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "VIAJE", nullable = false)
    private Viaje viaje;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "DOMICILIO", nullable = false)
    private Domicilio domicilio;

}