package com.tripservice.tripservice.Entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

@Getter
@Setter
@Entity
@Table(name = "choferxsistema", schema = "tripservicedb", indexes = {
        @Index(name = "IDSISTEMA", columnList = "IDSISTEMA")
})
public class Choferxsistema {
    @EmbeddedId
    private ChoferxsistemaId id;

    @MapsId("chofer")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "CHOFER", nullable = false)
    private Chofer chofer;

    @MapsId("idsistema")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "IDSISTEMA", nullable = false)
    private Sistema idsistema;

    @ColumnDefault("1")
    @Column(name = "ESTADO", nullable = false)
    private Boolean estado = false;

}