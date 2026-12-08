package com.tripservice.tripservice.Entity;

import jakarta.persistence.*;
import org.hibernate.annotations.TenantId;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

import java.math.BigDecimal;
import java.util.LinkedHashSet;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(name = "choferes", schema = "tripservicedb", indexes = {
        @Index(name = "PERSONA", columnList = "PERSONA"),
        @Index(name = "VEHICULO", columnList = "VEHICULO"),
        @Index(name = "DOMICILIO", columnList = "DOMICILIO")
})
public class Chofer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "IDCHOFER", nullable = false)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "PERSONA", nullable = false)
    private Persona persona;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "VEHICULO")
    private Vehiculo vehiculo;

    @ColumnDefault("0")
    @Column(name = "SALDO", nullable = false, precision = 10, scale = 2)
    private BigDecimal saldo;

    @Column(name = "OBSERVACIONES", length = 150)
    private String observaciones;

    @ColumnDefault("1")
    @Column(name = "ESTADO", nullable = false)
    private Boolean estado = false;

    /** Agencia: la completa y la filtra Hibernate con la del usuario (D1). */
    @TenantId
    @Column(name = "IDSISTEMA", nullable = false, updatable = false)
    private Short agencia;

    /** La misma agencia, para mostrarla en las respuestas. Solo lectura. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "IDSISTEMA", nullable = false, insertable = false, updatable = false)
    private com.tripservice.tripservice.Entity.Sistema idsistema;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "DOMICILIO")
    private Domicilio domicilio;

    @Column(name = "TELEFONO", length = 15)
    private String telefono;

    @Column(name = "EMAIL", length = 50)
    private String email;

    @OneToMany(mappedBy = "chofer")
    private Set<Rendicionesxchofer> rendicionesxchofers = new LinkedHashSet<>();

    @OneToOne(mappedBy = "chofer")
    private Usuario usuario;

    @OneToMany(mappedBy = "chofer")
    private Set<Viaje> viajes = new LinkedHashSet<>();

}