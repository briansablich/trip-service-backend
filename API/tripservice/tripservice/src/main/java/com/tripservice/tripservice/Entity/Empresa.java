package com.tripservice.tripservice.Entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

@Getter
@Setter
@Entity
@Table(name = "empresas", schema = "tripservicedb", indexes = {
        @Index(name = "DOMICILIO", columnList = "DOMICILIO")
})
public class Empresa {
    @Id
    @Column(name = "IDEMPRESA", nullable = false)
    private Integer id;

    @Column(name = "NOMBRE", nullable = false, length = 50)
    private String nombre;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "DOMICILIO", nullable = false)
    private Domicilio domicilio;

    @Column(name = "CUIT", nullable = false, length = 20)
    private String cuit;

    @Column(name = "EMAIL", nullable = false, length = 50)
    private String email;

    @Column(name = "OBSERVACIONES", length = 150)
    private String observaciones;

    @ColumnDefault("1")
    @Column(name = "ESTADO", nullable = false)
    private Boolean estado = false;

}