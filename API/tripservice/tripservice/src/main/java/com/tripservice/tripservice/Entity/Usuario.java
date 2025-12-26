package com.tripservice.tripservice.Entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

@Getter
@Setter
@Entity
@Table(name = "usuarios", schema = "tripservicedb", uniqueConstraints = {
        @UniqueConstraint(name = "EMAIL", columnNames = {"EMAIL"}),
        @UniqueConstraint(name = "CHOFER", columnNames = {"CHOFER"})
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

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "CHOFER")
    private Chofer chofer;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ROL", nullable = false)
    private com.tripservice.tripservice.Entity.Rol rol;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "IDSISTEMA", nullable = false)
    private com.tripservice.tripservice.Entity.Sistema idsistema;

}