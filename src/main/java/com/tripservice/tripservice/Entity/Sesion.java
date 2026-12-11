package com.tripservice.tripservice.Entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

/**
 * Un token de renovación emitido (D25). Se guarda su hash SHA-256, nunca el token.
 * Una sesión vale hasta {@code vencimiento} mientras no esté anulada, y es de una
 * membresía: la agencia con la que se entró (D28).
 */
@Getter
@Setter
@Entity
@Table(name = "sesiones", schema = "tripservicedb")
public class Sesion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "IDSESION", nullable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "USUARIO", nullable = false)
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "MEMBRESIA", nullable = false)
    private Membresia membresia;

    @Column(name = "HASHTOKEN", nullable = false, length = 64)
    private String hashToken;

    @Column(name = "FECHAHORACREACION", nullable = false)
    private Instant creacion;

    @Column(name = "FECHAHORAVENCIMIENTO", nullable = false)
    private Instant vencimiento;

    @Column(name = "FECHAHORAANULACION")
    private Instant anulacion;

    public boolean estaAnulada() {
        return anulacion != null;
    }
}
