package com.tripservice.tripservice.Entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

/**
 * Una cuenta en una agencia: con qué rol entra y, si maneja, cuál es su ficha de chofer
 * (D2, D15, D28). El rol y la ficha son independientes: un ADMIN o el dueño pueden tener
 * ficha. Una membresía dada de baja ({@code activa = false}) no permite entrar a la agencia.
 * <p>
 * No lleva {@code @TenantId}: el login y el cambio de agencia leen las membresías de otras
 * agencias de la misma cuenta. Donde se listan las de una agencia, se filtra a mano.
 */
@Getter
@Setter
@Entity
@Table(name = "membresias", schema = "tripservicedb")
public class Membresia {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "IDMEMBRESIA", nullable = false)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "USUARIO", nullable = false, updatable = false)
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "IDSISTEMA", nullable = false, updatable = false)
    private Sistema agencia;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ROL", nullable = false)
    private Rol rol;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "CHOFER")
    private Chofer chofer;

    @Column(name = "ACTIVA", nullable = false)
    private Boolean activa = true;

    @Column(name = "FECHAHORACREACION", nullable = false, updatable = false)
    private Instant creacion;
}
