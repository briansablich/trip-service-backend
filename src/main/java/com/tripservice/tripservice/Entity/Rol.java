package com.tripservice.tripservice.Entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
@Entity
@Table(name = "rol", schema = "tripservicedb")
public class Rol {
    @Id
    @Column(name = "IDROL", nullable = false)
    private Short id;

    @Column(name = "NOMBRE", nullable = false, length = 50)
    private String nombre;

}