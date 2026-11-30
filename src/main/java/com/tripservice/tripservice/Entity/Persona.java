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
@Table(name = "personas", schema = "tripservicedb")
public class Persona {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "IDPERSONA", nullable = false)
    private Integer id;

    @Column(name = "NOMBRES", nullable = false, length = 30)
    private String nombres;

    @Column(name = "APELLIDOS", length = 30)
    private String apellidos;

    @Column(name = "DNI", length = 10)
    private String dni;

    @JsonIgnore
    @OneToMany(mappedBy = "persona")
    private Set<Chofer> choferes = new LinkedHashSet<>();

    @JsonIgnore
    @OneToMany(mappedBy = "persona")
    private Set<Cliente> clientes = new LinkedHashSet<>();

}