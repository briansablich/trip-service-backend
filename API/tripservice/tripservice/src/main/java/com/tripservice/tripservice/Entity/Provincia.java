package com.tripservice.tripservice.Entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "provincias", schema = "tripservicedb")
public class Provincia {
    @Id
    @Column(name = "IDPROVINCIA", nullable = false)
    private Short id;

    @Column(name = "NOMBRE", nullable = false, length = 30)
    private String nombre;

}