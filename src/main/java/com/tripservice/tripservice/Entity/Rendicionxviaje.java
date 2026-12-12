package com.tripservice.tripservice.Entity;

import jakarta.persistence.*;
import org.hibernate.annotations.TenantId;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/** La parte de un chofer en un viaje, ya rendida (D36). */
@Getter
@Setter
@Entity
@Table(name = "rendicionxviajes", schema = "tripservicedb", indexes = {
        @Index(name = "IDRENDICION", columnList = "IDRENDICION")
})
public class Rendicionxviaje {
    @EmbeddedId
    private RendicionxviajeId id;

    @MapsId("viaje")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "VIAJE", nullable = false)
    private Viaje viaje;

    @MapsId("chofer")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "CHOFER", nullable = false)
    private Chofer chofer;

    @MapsId("rendicion")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "IDRENDICION", nullable = false)
    private Rendicionesxchofer idrendicion;

    /** TRUE mientras la rendición esté vigente; NULL si se anuló (D38). */
    @Column(name = "VIGENTE")
    private Boolean vigente = true;

    public boolean esVigente() {
        return Boolean.TRUE.equals(vigente);
    }

    /** Lo que el viaje le sumó o restó al saldo del chofer; vacío en las anteriores a V10. */
    @Column(name = "IMPORTE", precision = 10, scale = 2)
    private BigDecimal importe;

    /** Agencia: la completa y la filtra Hibernate con la del usuario (D1). */
    @TenantId
    @Column(name = "IDSISTEMA", nullable = false, updatable = false)
    private Short agencia;

    /** La misma agencia, para mostrarla en las respuestas. Solo lectura. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "IDSISTEMA", nullable = false, insertable = false, updatable = false)
    private com.tripservice.tripservice.Entity.Sistema idsistema;

}
