package com.tripservice.tripservice.Entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.TenantId;

import java.util.LinkedHashSet;
import java.util.Set;

/** Nombre y DNI de un chofer o cliente. Cada agencia tiene sus propias personas (D3, D30). */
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

    /** Único dentro de la agencia (D30). Puede faltar. */
    @Column(name = "DNI", length = 10)
    private String dni;

    /** Agencia: la completa y la filtra Hibernate con la del usuario (D1). */
    @TenantId
    @Column(name = "IDSISTEMA", nullable = false, updatable = false)
    private Short agencia;

    /** La misma agencia, para mostrarla en las respuestas. Solo lectura. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "IDSISTEMA", nullable = false, insertable = false, updatable = false)
    private Sistema idsistema;

    @JsonIgnore
    @OneToMany(mappedBy = "persona")
    private Set<Chofer> choferes = new LinkedHashSet<>();

    @JsonIgnore
    @OneToMany(mappedBy = "persona")
    private Set<Cliente> clientes = new LinkedHashSet<>();

}
