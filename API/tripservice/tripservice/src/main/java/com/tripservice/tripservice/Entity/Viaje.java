package com.tripservice.tripservice.Entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "viajes", schema = "tripservicedb", indexes = {
        @Index(name = "CHOFER", columnList = "CHOFER"),
        @Index(name = "CLIENTE", columnList = "CLIENTE")
})
public class Viaje {

    public enum EstadoViaje {
        ASIGNADO,
        FINALIZADO,
        CANCELADO,
        SIN_ASIGNAR
    }

    @Id
    @Column(name = "IDVIAJE", nullable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "CHOFER")
    private Chofer chofer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "CLIENTE")
    private Cliente cliente;

    @Column(name = "TIPOVIAJE", length = 15)
    private String tipoviaje;

    @Column(name = "IMPORTE", nullable = false, precision = 10, scale = 2)
    private BigDecimal importe;

    @ColumnDefault("0")
    @Column(name = "COMISION", nullable = false, precision = 10, scale = 2)
    private BigDecimal comision;

    @Enumerated(EnumType.STRING)
    @Column(name = "ESTADO", nullable = false, columnDefinition = "ENUM('ASIGNADO', 'FINALIZADO', 'CANCELADO', 'SIN_ASIGNAR') DEFAULT 'SIN_ASIGNAR'")
    private EstadoViaje estado;

    @ColumnDefault("CURRENT_TIMESTAMP")
    @Column(name = "FECHAHORAVIAJE", nullable = false)
    private Instant fechahoraviaje;

    @ColumnDefault("CURRENT_TIMESTAMP")
    @Column(name = "FECHAHORAPEDIDOVIAJE", nullable = false)
    private Instant fechahorapedidoviaje;

    @ColumnDefault("0")
    @Column(name = "PAGADO", nullable = false)
    private Boolean pagado = false;

    @ColumnDefault("0")
    @Column(name = "FACTURA", nullable = false)
    private Integer factura;

    @Column(name = "MEDIODEPAGO", nullable = false, length = 25)
    private String mediodepago;

}