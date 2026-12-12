package com.tripservice.tripservice.Entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.TenantId;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Movimiento manual del saldo de un chofer (D38): saldo inicial, pago a cuenta o ajuste.
 * Positivo, la agencia le debe al chofer; negativo, el chofer le debe a la agencia. No se
 * edita ni se borra: un error se corrige con otro movimiento.
 */
@Getter
@Setter
@Entity
@Table(name = "movimientos", schema = "tripservicedb")
public class Movimiento extends EntidadBase {

    public enum Tipo {
        SALDO_INICIAL,
        PAGO_A_CUENTA,
        AJUSTE
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "IDMOVIMIENTO", nullable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "CHOFER", nullable = false)
    private Chofer chofer;

    @Enumerated(EnumType.STRING)
    @Column(name = "TIPO", nullable = false)
    private Tipo tipo;

    @Column(name = "FECHA", nullable = false)
    private LocalDate fecha;

    @Column(name = "IMPORTE", nullable = false, precision = 10, scale = 2)
    private BigDecimal importe;

    @Column(name = "MOTIVO", nullable = false, length = 200)
    private String motivo;

    /** El viaje al que se refiere un ajuste, si hay. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "VIAJE")
    private Viaje viaje;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "AUTOR", nullable = false)
    private Usuario autor;

    /** La última rendición que lo incluyó; si se anuló, vuelve a estar pendiente. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "IDRENDICION")
    private Rendicionesxchofer rendicion;

    /** Agencia: la completa y la filtra Hibernate con la del usuario (D1). */
    @TenantId
    @Column(name = "IDSISTEMA", nullable = false, updatable = false)
    private Short agencia;

    /** La misma agencia, para mostrarla en las respuestas. Solo lectura. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "IDSISTEMA", nullable = false, insertable = false, updatable = false)
    private Sistema idsistema;

    /** Pendiente: nunca se rindió o la rendición que lo incluía se anuló. */
    public boolean pendiente() {
        return rendicion == null || rendicion.getEstado() == Rendicionesxchofer.Estado.ANULADA;
    }
}
