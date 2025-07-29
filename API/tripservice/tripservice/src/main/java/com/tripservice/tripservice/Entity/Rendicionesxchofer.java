package com.tripservice.tripservice.Entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "rendicionesxchofer", schema = "tripservicedb", indexes = {
        @Index(name = "CHOFER", columnList = "CHOFER")
})
public class Rendicionesxchofer {
    @Id
    @Column(name = "IDRENDICION", nullable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "CHOFER", nullable = false)
    private Chofer chofer;

    @ColumnDefault("CURRENT_TIMESTAMP")
    @Column(name = "FECHARENDICION", nullable = false)
    private Instant fecharendicion;

    @Column(name = "TOTALRENDIDO", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalrendido;

    @Column(name = "OBSERVACIONES", length = 150)
    private String observaciones;

}