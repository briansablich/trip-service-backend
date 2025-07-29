package com.tripservice.tripservice.Entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

@Getter
@Setter
@Entity
@Table(name = "clientes", schema = "tripservicedb", indexes = {
        @Index(name = "PERSONA", columnList = "PERSONA"),
        @Index(name = "EMPRESA", columnList = "EMPRESA")
})
public class Cliente {
    @Id
    @Column(name = "IDCLIENTE", nullable = false)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "PERSONA", nullable = false)
    private Persona persona;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "EMPRESA")
    private Empresa empresa;

    @Column(name = "OBSERVACIONES", length = 150)
    private String observaciones;

    @ColumnDefault("1")
    @Column(name = "ESTADO", nullable = false)
    private Boolean estado = false;

}