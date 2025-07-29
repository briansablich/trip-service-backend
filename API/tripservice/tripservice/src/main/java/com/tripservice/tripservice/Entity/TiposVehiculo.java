package com.tripservice.tripservice.Entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.LinkedHashSet;
import java.util.Set;

@Getter
@Setter
@Entity
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Table(name = "tipos_vehiculos", schema = "tripservicedb")
public class TiposVehiculo {
    @Id
    @Column(name = "IDTIPO", nullable = false)
    private Short id;

    @Column(name = "TIPO", nullable = false, length = 20)
    private String tipo;

    @Column(name = "CANT_ASIENTOS")
    private Short cantAsientos;

    @JsonIgnore
    @OneToMany(mappedBy = "tipo")
    private Set<Vehiculo> vehiculos = new LinkedHashSet<>();

}