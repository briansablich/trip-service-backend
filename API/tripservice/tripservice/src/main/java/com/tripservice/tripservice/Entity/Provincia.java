package com.tripservice.tripservice.Entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.LinkedHashSet;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(name = "provincias", schema = "tripservicedb")
public class Provincia {
    @Id
    @Column(name = "IDPROVINCIA", nullable = false)
    private Short id;

    @Column(name = "NOMBRE", nullable = false, length = 30)
    private String nombre;

    @JsonIgnore
    @OneToMany(mappedBy = "provincia")
    private Set<Domicilio> domicilios = new LinkedHashSet<>();

}