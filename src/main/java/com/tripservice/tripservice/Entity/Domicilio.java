package com.tripservice.tripservice.Entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import org.hibernate.annotations.TenantId;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.LinkedHashSet;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(name = "domicilios", schema = "tripservicedb", indexes = {
        @Index(name = "PROVINCIA", columnList = "PROVINCIA")
})
public class Domicilio {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "IDDOMICILIO", nullable = false)
    private Long id;

    @Column(name = "DIRECCION", nullable = false, length = 60)
    private String direccion;

    @Column(name = "LOCALIDAD", nullable = false, length = 60)
    private String localidad;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "PROVINCIA", nullable = false)
    private Provincia provincia;

    @Column(name = "UBICACION")
    private String ubicacion;

    @Column(name="LATITUD", precision = 10, scale = 8)
    private BigDecimal latitud;

    @Column(name="LONGITUD", precision = 11, scale = 8)
    private BigDecimal longitud;

    @Column(name = "OBSERVACIONES", length = 100)
    private String observaciones;

    /** Agencia: la completa y la filtra Hibernate con la del usuario (D1). */
    @TenantId
    @Column(name = "IDSISTEMA", nullable = false, updatable = false)
    private Short agencia;

    /** La misma agencia, para mostrarla en las respuestas. Solo lectura. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "IDSISTEMA", nullable = false, insertable = false, updatable = false)
    private com.tripservice.tripservice.Entity.Sistema idsistema;

    @JsonIgnore
    @OneToMany(mappedBy = "domicilio")
    private Set<Domiciliosxviaje> domiciliosxviajes = new LinkedHashSet<>();

    @JsonIgnore
    @OneToMany(mappedBy = "domicilio")
    private Set<Empresa> empresas = new LinkedHashSet<>();

    @JsonIgnore
    @OneToMany(mappedBy = "domicilio")
    private Set<Cliente> clientes = new LinkedHashSet<>();

    @JsonIgnore
    @OneToMany(mappedBy = "domicilio")
    private Set<Chofer> choferes = new LinkedHashSet<>();

}