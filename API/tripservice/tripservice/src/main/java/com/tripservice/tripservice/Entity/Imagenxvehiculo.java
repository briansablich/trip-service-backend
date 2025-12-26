package com.tripservice.tripservice.Entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Getter
@Setter
@Entity
@Table(name = "imagenxvehiculo", schema = "tripservicedb", indexes = {
        @Index(name = "VEHICULO", columnList = "VEHICULO")
})
public class Imagenxvehiculo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "IDIMAGEN", nullable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "VEHICULO", nullable = false)
    private Vehiculo vehiculo;

    @Column(name = "RUTA", nullable = false)
    private String ruta;

    @ColumnDefault("1")
    @Column(name = "ORDEN")
    private Short orden;

    @ColumnDefault("1")
    @Column(name = "ESTADO", nullable = false)
    private Boolean estado = false;

}