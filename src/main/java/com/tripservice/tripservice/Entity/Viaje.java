package com.tripservice.tripservice.Entity;

import jakarta.persistence.*;
import org.hibernate.annotations.TenantId;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(name = "viajes", schema = "tripservicedb", indexes = {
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

    /** Tramos del viaje, por orden (D34). Se guardan con el viaje y al editarlo se reemplazan. */
    @OneToMany(mappedBy = "viaje", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id.orden")
    private List<Tramo> tramos = new ArrayList<>();

    /** Una fila por cada chofer que ya rindió su parte del viaje (D36). */
    @OneToMany(mappedBy = "viaje")
    private Set<Rendicionxviaje> rendiciones = new LinkedHashSet<>();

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

    /** Quién emite la factura o quién cobró: la agencia o un chofer (D33). */
    public enum Parte {
        AGENCIA,
        CHOFER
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

    /** Factura (D33). El número es texto libre; suelen anotarse los últimos 3 dígitos. */
    @Column(name = "LLEVAFACTURA", nullable = false)
    private Boolean llevaFactura = false;

    @Column(name = "NUMEROFACTURA", length = 30)
    private String numeroFactura;

    @Column(name = "FACTURAHECHA", nullable = false)
    private Boolean facturaHecha = false;

    @Enumerated(EnumType.STRING)
    @Column(name = "EMISORFACTURA")
    private Parte emisorFactura;

    /** El chofer que emite la factura, si la emite un chofer. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "CHOFERFACTURA")
    private Chofer choferFactura;

    /** Cobro: el pagador ya pagó (D7). Independiente de "rendido", que sale de las rendiciones. */
    @Column(name = "COBRADO", nullable = false)
    private Boolean cobrado = false;

    @Column(name = "FECHACOBRO")
    private LocalDate fechaCobro;

    @Enumerated(EnumType.STRING)
    @Column(name = "COBRADOR")
    private Parte cobrador;

    /** El chofer que cobró, si cobró un chofer. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "CHOFERCOBRO")
    private Chofer choferCobro;

    @Enumerated(EnumType.STRING)
    @Column(name = "MEDIODEPAGO")
    private MedioDePago mediodepago;

}