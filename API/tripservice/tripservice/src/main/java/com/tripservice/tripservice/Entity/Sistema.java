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
@Table(name = "sistema", schema = "tripservicedb")
public class Sistema {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "IDSISTEMA", nullable = false)
    private Short id;

    @Column(name = "NOMBRE", nullable = false, length = 50)
    private String nombre;

    @ColumnDefault("1")
    @Column(name = "ESTADO", nullable = false)
    private Boolean estado = false;

    @JsonIgnore
    @OneToMany(mappedBy = "idsistema")
    private Set<Chofer> choferes = new LinkedHashSet<>();

    @JsonIgnore
    @OneToMany(mappedBy = "idsistema")
    private Set<Cliente> clientes = new LinkedHashSet<>();

    @JsonIgnore
    @OneToMany(mappedBy = "idsistema")
    private Set<Domicilio> domicilios = new LinkedHashSet<>();

    @JsonIgnore
    @OneToMany(mappedBy = "idsistema")
    private Set<Empresa> empresas = new LinkedHashSet<>();

    @JsonIgnore
    @OneToMany(mappedBy = "idsistema")
    private Set<Rendicionesxchofer> rendicionesxchofers = new LinkedHashSet<>();

    @JsonIgnore
    @OneToMany(mappedBy = "idsistema")
    private Set<Rendicionxviaje> rendicionxviajes = new LinkedHashSet<>();

    @JsonIgnore
    @OneToMany(mappedBy = "idsistema")
    private Set<Usuario> usuarios = new LinkedHashSet<>();

    @JsonIgnore
    @OneToMany(mappedBy = "idsistema")
    private Set<Vehiculo> vehiculos = new LinkedHashSet<>();

    @JsonIgnore
    @OneToMany(mappedBy = "idsistema")
    private Set<Viaje> viajes = new LinkedHashSet<>();

}