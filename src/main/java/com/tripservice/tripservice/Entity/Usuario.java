package com.tripservice.tripservice.Entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * La cuenta de una persona: email único global y contraseña (D2). A qué agencias entra,
 * con qué rol y con qué ficha de chofer lo dicen sus {@link Membresia}s (D28).
 */
@Getter
@Setter
@Entity
@Table(name = "usuarios", schema = "tripservicedb", uniqueConstraints = {
        @UniqueConstraint(name = "UNIQUE_EMAIL", columnNames = {"EMAIL"})
})
public class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "IDUSUARIO", nullable = false)
    private Integer id;

    @Column(name = "EMAIL", nullable = false, length = 50)
    private String email;

    @Column(name = "CONTRASENIA", nullable = false, length = 60)
    private String contrasenia;

    /** Bloqueo de la cuenta entera. Por ahora se cambia solo a mano en la base. */
    @Column(name = "ACTIVO", nullable = false)
    private Boolean activo = true;
}
