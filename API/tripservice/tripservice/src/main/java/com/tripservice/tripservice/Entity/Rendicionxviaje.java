package com.tripservice.tripservice.Entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "rendicionxviajes", schema = "tripservicedb", indexes = {
        @Index(name = "IDRENDICION", columnList = "IDRENDICION")
})
public class Rendicionxviaje {
    @Id
    @Column(name = "VIAJE", nullable = false)
    private Long id;

    @MapsId
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "VIAJE", nullable = false)
    private Viaje viajes;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "IDRENDICION")
    private Rendicionesxchofer idrendicion;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "IDSISTEMA", nullable = false)
    private com.tripservice.tripservice.Entity.Sistema idsistema;

}