package com.tripservice.tripservice.Entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import org.springframework.data.annotation.CreatedDate;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(name = "rendicionesxchofer", schema = "tripservicedb", indexes = {
        @Index(name = "CHOFER", columnList = "CHOFER")
})
public class Rendicionesxchofer extends EntidadBase {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "IDRENDICION", nullable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "CHOFER", nullable = false)
    private Chofer chofer;

//    @CreatedDate
//    @Column(name = "FECHARENDICION", nullable = false)
//    private Instant fecharendicion;

    @Column(name = "TOTALRENDIDO", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalrendido;

    @Column(name = "OBSERVACIONES", length = 150)
    private String observaciones;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "IDSISTEMA", nullable = false)
    private com.tripservice.tripservice.Entity.Sistema idsistema;

    @JsonIgnore
    @OneToMany(mappedBy = "idrendicion")
    private Set<Rendicionxviaje> rendicionxviajes = new LinkedHashSet<>();

}