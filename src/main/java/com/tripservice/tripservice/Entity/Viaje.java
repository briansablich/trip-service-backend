package com.tripservice.tripservice.Entity;

import jakarta.persistence.*;
import org.hibernate.annotations.TenantId;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.LinkedHashSet;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(name = "viajes", schema = "tripservicedb", indexes = {
        @Index(name = "CHOFER", columnList = "CHOFER"),
        @Index(name = "CLIENTE", columnList = "CLIENTE")
})
public class Viaje extends EntidadBase {

    /** Agencia: la completa y la filtra Hibernate con la del usuario (D1). */
    @TenantId
    @Column(name = "IDSISTEMA", nullable = false, updatable = false)
    private Short agencia;

    /** La misma agencia, para mostrarla en las respuestas. Solo lectura. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "IDSISTEMA", nullable = false, insertable = false, updatable = false)
    private com.tripservice.tripservice.Entity.Sistema idsistema;

    /**
     * Direcciones del viaje: la de orden 1 es el origen, la de orden más alto el destino y las
     * del medio, paradas (D32). Se guardan con el viaje y al editarlo se reemplazan.
     */
    @OneToMany(mappedBy = "viaje", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Domiciliosxviaje> domiciliosxviajes = new LinkedHashSet<>();

    @OneToOne(mappedBy = "viajes")
    private Rendicionxviaje rendicionxviaje;

    public enum EstadoViaje {
        ASIGNADO,
        FINALIZADO,
        CANCELADO,
        CANCELADO_CON_COSTO,
        SIN_ASIGNAR
    }

    /** D32. */
    public enum TipoViaje {
        RESERVA,
        DE_MOMENTO
    }

    /** D32. */
    public enum MedioDePago {
        EFECTIVO,
        TRANSFERENCIA,
        TARJETA,
        CUENTA_CORRIENTE
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "IDVIAJE", nullable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "CHOFER")
    private Chofer chofer;

    /** El pasajero. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "CLIENTE")
    private Cliente cliente;

    /** Quien paga: una empresa o un cliente, nunca los dos (D32). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "EMPRESAPAGADORA")
    private Empresa empresaPagadora;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "CLIENTEPAGADOR")
    private Cliente clientePagador;

    @Enumerated(EnumType.STRING)
    @Column(name = "TIPOVIAJE")
    private TipoViaje tipoviaje;

    /** Puede faltar hasta completar el viaje (alta rápida, D32). */
    @Column(name = "IMPORTE", precision = 10, scale = 2)
    private BigDecimal importe;

    @Column(name = "COMISION", precision = 10, scale = 2)
    private BigDecimal comision;

    @Enumerated(EnumType.STRING)
    @Column(name = "ESTADO", nullable = false, columnDefinition = "ENUM('ASIGNADO', 'FINALIZADO', 'CANCELADO', 'CANCELADO_CON_COSTO', 'SIN_ASIGNAR') DEFAULT 'SIN_ASIGNAR'")
    private EstadoViaje estado;

    /** Día y horas en horario de Argentina, sin huso (D31). */
    @Column(name = "FECHA", nullable = false)
    private LocalDate fecha;

    @Column(name = "HORABUSQUEDA", nullable = false)
    private LocalTime horaBusqueda;

    @Column(name = "HORALLEGADA")
    private LocalTime horaLlegada;

    /** Zona o barrio, de referencia; la dirección concreta va en los domicilios del viaje. */
    @Column(name = "ZONAORIGEN", length = 60)
    private String zonaOrigen;

    @Column(name = "ZONADESTINO", length = 60)
    private String zonaDestino;

    @Column(name = "OBSERVACIONES", length = 500)
    private String observaciones;

//    @CreatedDate
//    @Column(name = "FECHAHORACREACION", nullable = false)
//    private Instant fechahoracreacion;
//
//    @LastModifiedDate
//    @Column(name = "FECHAULTIMAMODIFICACION", nullable = false)
//    private Instant fechaultimamodificacion;

    @ColumnDefault("0")
    @Column(name = "PAGADO", nullable = false)
    private Boolean pagado = false;

    /** Puede faltar (alta rápida); se rehace en la Fase 3, paso 3b. */
    @Column(name = "FACTURA")
    private Integer factura;

    @Enumerated(EnumType.STRING)
    @Column(name = "MEDIODEPAGO")
    private MedioDePago mediodepago;

}