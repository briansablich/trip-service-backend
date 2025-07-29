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
    @Column(name = "IDUSUARIO", nullable = false)
    private Integer id;

    @Column(name = "EMAIL", nullable = false, length = 50)
    private String email;

    @Column(name = "CONTRASENIA", nullable = false, length = 60)
    private String contrasenia;

    @ColumnDefault("1")
    @Column(name = "ESADMIN", nullable = false)
    private Boolean esadmin = false;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "CHOFER")
    private Chofer chofer;

}