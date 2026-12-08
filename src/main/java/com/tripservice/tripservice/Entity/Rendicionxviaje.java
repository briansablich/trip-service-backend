package com.tripservice.tripservice.Entity;

import jakarta.persistence.*;
import org.hibernate.annotations.TenantId;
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

    /** Agencia: la completa y la filtra Hibernate con la del usuario (D1). */
    @TenantId
    @Column(name = "IDSISTEMA", nullable = false, updatable = false)
    private Short agencia;

    /** La misma agencia, para mostrarla en las respuestas. Solo lectura. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "IDSISTEMA", nullable = false, insertable = false, updatable = false)
    private com.tripservice.tripservice.Entity.Sistema idsistema;

}