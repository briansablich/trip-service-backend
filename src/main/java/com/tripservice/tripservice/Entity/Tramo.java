package com.tripservice.tripservice.Entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Un tramo del viaje: ida, vuelta o parada previa (D5, D34). Se guarda con su viaje y no
 * lleva agencia: se lee siempre desde el viaje, que sí la tiene.
 */
@Getter
@Setter
@Entity
@Table(name = "tramos", schema = "tripservicedb")
public class Tramo {

    @EmbeddedId
    private TramoId id;

    @MapsId("viaje")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "VIAJE", nullable = false)
    private Viaje viaje;

    /** Puede faltar hasta asignar el tramo. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "CHOFER")
    private Chofer chofer;

    /** El nombre de un chofer que no está en el sistema, en vez de {@link #chofer} (D39). */
    @Column(name = "CHOFERSINALTA", length = 100)
    private String choferSinAlta;

    /** Vacías: las del viaje. */
    @Column(name = "ZONAORIGEN", length = 60)
    private String zonaOrigen;

    @Column(name = "ZONADESTINO", length = 60)
    private String zonaDestino;

    /** Su parte del importe del viaje. */
    @Column(name = "IMPORTE", precision = 10, scale = 2)
    private BigDecimal importe;

    /** La parte de la comisión del viaje que le toca al chofer de este tramo. */
    @Column(name = "COMISION", precision = 10, scale = 2)
    private BigDecimal comision;

    /** El chofer de este tramo ya recibió su parte del chofer que cobró el viaje. */
    @Column(name = "PAGADO", nullable = false)
    private Boolean pagado = false;
}
