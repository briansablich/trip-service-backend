package com.tripservice.tripservice.Entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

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

}