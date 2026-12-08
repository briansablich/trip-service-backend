package com.tripservice.tripservice.Entity;

import jakarta.persistence.*;
import org.hibernate.annotations.TenantId;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

import java.util.LinkedHashSet;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(name = "vehiculos", schema = "tripservicedb", indexes = {
        @Index(name = "TIPO", columnList = "TIPO")
}, uniqueConstraints = {
        @UniqueConstraint(name = "UNIQUE_PATENTE_POR_SISTEMA", columnNames = {"IDSISTEMA", "PATENTE"})
})
public class Vehiculo {
    /** Agencia del vehículo: la completa y la filtra Hibernate con la del usuario (D1). */
    @TenantId
    @Column(name = "IDSISTEMA", nullable = false, updatable = false)
    private Short agencia;

    /** La misma agencia, para mostrarla en las respuestas. Solo lectura. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "IDSISTEMA", nullable = false, insertable = false, updatable = false)
    private com.tripservice.tripservice.Entity.Sistema idsistema;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "IDVEHICULO", nullable = false)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "TIPO", nullable = false)
    private TiposVehiculo tipo;

    @Column(name = "MODELO")
    private Integer modelo;

    @Column(name = "PATENTE", nullable = false, length = 7)
    private String patente;

    @ColumnDefault("1")
    @Column(name = "TAXI", nullable = false)
    private Boolean taxi = false;

    @ColumnDefault("1")
    @Column(name = "ESTADO", nullable = false)
    private Boolean estado = false;

    @Column(name = "NOMBREMODELO", nullable = false, length = 30)
    private String nombremodelo;

    @Column(name = "MARCA", nullable = false, length = 30)
    private String marca;

    @OneToMany(mappedBy = "vehiculo")
    private Set<Chofer> choferes = new LinkedHashSet<>();

    @OneToMany(mappedBy = "vehiculo")
    private Set<Imagenxvehiculo> imagenxvehiculos = new LinkedHashSet<>();

}