package com.tripservice.tripservice.Entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

import java.util.LinkedHashSet;
import java.util.Set;

@Getter
@Setter
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Entity
@Table(name = "vehiculos", schema = "tripservicedb", indexes = {
        @Index(name = "TIPO", columnList = "TIPO")
}, uniqueConstraints = {
        @UniqueConstraint(name = "PATENTE", columnNames = {"PATENTE"})
})
public class Vehiculo {
    @Id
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

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "IDSISTEMA", nullable = false)
    private com.tripservice.tripservice.Entity.Sistema idsistema;

    @JsonIgnore
    @OneToMany(mappedBy = "vehiculo")
    private Set<Chofer> choferes = new LinkedHashSet<>();

    @JsonIgnore
    @OneToMany(mappedBy = "vehiculo")
    private Set<Imagenxvehiculo> imagenxvehiculos = new LinkedHashSet<>();

}