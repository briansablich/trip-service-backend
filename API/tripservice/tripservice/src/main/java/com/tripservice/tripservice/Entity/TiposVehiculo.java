package com.tripservice.tripservice.Entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.LinkedHashSet;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(name = "tipos_vehiculos", schema = "tripservicedb")
public class TiposVehiculo {
    @Id
    @Column(name = "IDTIPO", nullable = false)
    private Short id;

    @Column(name = "TIPO", nullable = false, length = 20)
    private String tipo;

    @Column(name = "CANT_ASIENTOS")
    private Short cantAsientos;

    @OneToMany(mappedBy = "tipo")
    private Set<Vehiculo> vehiculos = new LinkedHashSet<>();

}